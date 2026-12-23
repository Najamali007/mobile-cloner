package com.example.notifications

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.os.UserManager
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat
import com.example.data.local.AppDatabase
import com.example.data.local.AppNotificationEntity
import com.example.data.local.AppPreferencesRepository
import com.example.data.notifications.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Official Android NotificationListenerService.
 * Runs in the background managed by the Android OS—even when the app UI is completely closed
 * or swiped away from Recents—strictly after explicit user opt-in in Notification Access settings.
 *
 * All notifications remain 100% local in Room (no server uploads, no analytics).
 */
class BusinessNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onListenerConnected() {
        super.onListenerConnected()
        // Sync any currently active notifications cleanly when connected
        try {
            activeNotifications?.forEach { sbn ->
                persistNotificationAsync(sbn, isInitialSync = true)
            }
        } catch (_: Exception) {
            // Safe guard across OEM Android builds
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        persistNotificationAsync(sbn, isInitialSync = false)
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun persistNotificationAsync(sbn: StatusBarNotification, isInitialSync: Boolean) {
        val pkg = sbn.packageName ?: return
        // Ignore our own app notifications to prevent infinite repost loops
        if (pkg == packageName) return
        // Skip noisy ongoing system foreground indicators & group summaries
        if (sbn.isOngoing) return
        val notification = sbn.notification ?: return
        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        val extras = notification.extras ?: return
        val rawTitle = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val rawText = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT))
            ?.toString()?.trim().orEmpty()

        if (rawTitle.isEmpty() && rawText.isEmpty()) return

        val isWork = isFromOtherProfile(sbn)
        val appLabel = resolveAppLabel(pkg)
        val key = "${sbn.key}|${sbn.postTime}"

        serviceScope.launch {
            try {
                val prefs = AppPreferencesRepository(applicationContext).preferencesFlow.first()
                if (!prefs.captureAllAppNotifications) return@launch

                val dao = AppDatabase.getInstance(applicationContext).appNotificationDao()
                val storedContent = if (prefs.storeNotificationPreviews) rawText else "Preview hidden for privacy"
                dao.insert(
                    AppNotificationEntity(
                        notificationKey = key,
                        packageName = pkg,
                        appName = appLabel,
                        title = rawTitle.ifBlank { appLabel },
                        content = storedContent,
                        timestamp = sbn.postTime.takeIf { it > 0L } ?: System.currentTimeMillis(),
                        isWorkProfile = isWork,
                        isRead = isInitialSync
                    )
                )
                dao.trimToLatest(200)

                // Forward a subtle local alert if enabled and not an initial sync
                if (!isInitialSync && prefs.forwardAlertsWhenClosed && !isQuietHoursNow(prefs.quietHoursEnabled)) {
                    NotificationHelper.postForwardedAlert(
                        context = applicationContext,
                        sourceAppName = appLabel,
                        title = rawTitle.ifBlank { appLabel },
                        body = storedContent,
                        isWorkProfile = isWork,
                        notificationId = (pkg.hashCode() and 0x7FFF) + 3000
                    )
                }
            } catch (_: Exception) {
                // Keep listener resilient against transient DB errors
            }
        }
    }

    private fun resolveAppLabel(pkg: String): String {
        return try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getApplicationInfo(pkg, 0)
            }
            packageManager.getApplicationLabel(info).toString().ifBlank { pkg }
        } catch (_: Exception) {
            pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }.ifBlank { pkg }
        }
    }

    private fun isFromOtherProfile(sbn: StatusBarNotification): Boolean {
        return try {
            val userHandle = sbn.user
            val myHandle = Process.myUserHandle()
            if (userHandle != myHandle) {
                val um = getSystemService(UserManager::class.java)
                val profiles = um?.userProfiles.orEmpty()
                profiles.contains(userHandle)
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun isQuietHoursNow(quietHoursEnabled: Boolean): Boolean {
        if (!quietHoursEnabled) return false
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        // Standard night window 22:00 – 07:00
        return hour >= 22 || hour < 7
    }

    companion object {
        fun isNotificationAccessEnabled(context: Context): Boolean {
            return try {
                NotificationManagerCompat.getEnabledListenerPackages(context)
                    .contains(context.packageName)
            } catch (_: Exception) {
                false
            }
        }

        fun requestRebindIfEnabled(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isNotificationAccessEnabled(context)) {
                try {
                    requestRebind(
                        ComponentName(context.applicationContext, BusinessNotificationListenerService::class.java)
                    )
                } catch (_: Exception) {
                    // Safe fallback
                }
            }
        }

        fun openNotificationListenerSettings(context: Context): Boolean {
            return try {
                val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                true
            } catch (_: Exception) {
                try {
                    val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(fallback)
                    true
                } catch (_: Exception) {
                    false
                }
            }
        }

        fun openBatteryOptimizationSettings(context: Context): Boolean {
            return try {
                val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                true
            } catch (_: Exception) {
                openNotificationListenerSettings(context)
            }
        }
    }
}
