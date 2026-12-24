package com.example.enterprise

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.CrossProfileApps
import android.content.pm.LauncherApps
import android.os.Build
import android.os.UserHandle
import android.os.UserManager
import android.provider.Settings
import com.example.domain.model.ProfileStatusInfo

/**
 * Encapsulates all supported Android Enterprise Work Profile APIs.
 * Uses DevicePolicyManager, UserManager, CrossProfileApps, and LauncherApps honestly—
 * never simulates provisioning or silently modifies profiles.
 */
class WorkProfileManager(private val context: Context) {

    private val dpm: DevicePolicyManager? = context.getSystemService(DevicePolicyManager::class.java)
    private val userManager: UserManager? = context.getSystemService(UserManager::class.java)
    private val crossProfileApps: CrossProfileApps? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        context.getSystemService(CrossProfileApps::class.java)
    } else {
        null
    }
    private val launcherApps: LauncherApps? = context.getSystemService(LauncherApps::class.java)

    val adminComponent: ComponentName
        get() = BusinessDeviceAdminReceiver.getComponentName(context)

    fun readProfileStatus(): ProfileStatusInfo {
        val packageName = context.packageName
        val isProfileOwner = safeBool { dpm?.isProfileOwnerApp(packageName) == true }
        val isDeviceOwner = safeBool { dpm?.isDeviceOwnerApp(packageName) == true }
        val isManagedProfile = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            safeBool { userManager?.isManagedProfile == true }
        } else {
            isProfileOwner
        }

        val provisioningAllowed = safeBool {
            dpm?.isProvisioningAllowed(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE) == true
        }

        val userProfiles: List<UserHandle> = try {
            userManager?.userProfiles.orEmpty()
        } catch (_: Exception) {
            emptyList()
        }

        val targetProfiles: List<UserHandle> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                crossProfileApps?.targetUserProfiles.orEmpty()
            } catch (_: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }

        val crossProfileAppCount = countWorkProfileLaunchableApps(targetProfiles)

        val statusLabel = when {
            isProfileOwner -> "Work Profile Active (Managed)"
            isDeviceOwner -> "Device Owner Active"
            isManagedProfile -> "Inside Managed Profile"
            userProfiles.size > 1 -> "Secondary Profile Detected"
            provisioningAllowed -> "Ready for Work Profile Setup"
            else -> "Managed Provisioning Unavailable"
        }

        val detailMessage = when {
            isProfileOwner -> "This app is the authorized Profile Owner for your isolated Android Work Profile. You can remove the profile anytime with confirmation."
            isManagedProfile -> "You are currently running inside an isolated Android Work Profile managed by your device's policy controller."
            userProfiles.size > 1 -> "Android reports ${userProfiles.size} active user profiles on this device. An existing Work Profile or Samsung Secure Folder may already be configured."
            provisioningAllowed -> "Your device supports official Android Enterprise Work Profile creation. Setup requires explicit system consent and creates one isolated Work Profile."
            else -> "Android reported that managed profile provisioning is not currently allowed. This commonly happens if a Work Profile already exists, the device is already managed, or the OS profile limit is reached."
        }

        return ProfileStatusInfo(
            workProfileProvisioningAllowed = provisioningAllowed,
            isAppProfileOwner = isProfileOwner,
            isAppDeviceOwner = isDeviceOwner,
            isRunningInsideManagedProfile = isManagedProfile,
            activeUserProfileCount = userProfiles.size.coerceAtLeast(1),
            crossProfileTargetAvailable = targetProfiles.isNotEmpty(),
            crossProfileAppCount = crossProfileAppCount,
            managedProfileStatusLabel = statusLabel,
            statusDetailMessage = detailMessage,
            androidVersionLabel = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            apiLevel = Build.VERSION.SDK_INT,
            securityPatchLevel = Build.VERSION.SECURITY_PATCH.ifBlank { "Unavailable" },
            supportsDpcApi31Plus = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
            canLaunchCrossProfile = targetProfiles.isNotEmpty(),
            canRemoveManagedProfileDirectly = isProfileOwner
        )
    }

    /**
     * Constructs the official Android Enterprise Intent to start user-consented Work Profile creation.
     */
    fun createProvisioningIntent(): Intent {
        return Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE).apply {
            putExtra(
                DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
                adminComponent
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                putExtra(DevicePolicyManager.EXTRA_PROVISIONING_SKIP_ENCRYPTION, false)
            }
        }
    }

    fun canResolveProvisioningIntent(): Boolean {
        val intent = createProvisioningIntent()
        return try {
            intent.resolveActivity(context.packageManager) != null
        } catch (_: Exception) {
            false
        }
    }

    fun getSecondaryProfiles(): List<UserHandle> {
        val result = linkedSetOf<UserHandle>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                result.addAll(crossProfileApps?.targetUserProfiles.orEmpty())
            } catch (_: Exception) {
                // Ignore restricted query
            }
        }
        try {
            val myHandle = android.os.Process.myUserHandle()
            val all = userManager?.userProfiles.orEmpty()
            for (handle in all) {
                if (handle != myHandle) result.add(handle)
            }
        } catch (_: Exception) {
            // Ignore restricted query
        }
        return result.toList()
    }

    fun isAppInstalledInWorkProfile(packageName: String): Boolean {
        for (handle in getSecondaryProfiles()) {
            val found = try {
                launcherApps?.getActivityList(packageName, handle)?.isNotEmpty() == true
            } catch (_: Exception) {
                false
            }
            if (found) return true
        }
        return false
    }

    /**
     * Attempts to launch a specific app inside a target Work Profile via LauncherApps or open
     * this app's Work Profile counterpart via CrossProfileApps.
     */
    fun launchAppInWorkProfile(packageName: String): Result<String> {
        val targetProfiles = getSecondaryProfiles()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && packageName == context.packageName) {
            val target = targetProfiles.firstOrNull()
            if (target != null) {
                return try {
                    val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
                    val component = launchIntent?.component
                    if (component != null) {
                        crossProfileApps?.startMainActivity(component, target)
                        Result.success("Switched to Work Profile workspace.")
                    } else {
                        Result.failure(IllegalStateException("Launcher component unavailable."))
                    }
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }

        for (userHandle in targetProfiles) {
            val activities = try {
                launcherApps?.getActivityList(packageName, userHandle).orEmpty()
            } catch (_: Exception) {
                emptyList()
            }
            val first = activities.firstOrNull()
            if (first != null) {
                return try {
                    launcherApps?.startMainActivity(first.componentName, userHandle, null, null)
                    Result.success("Opened ${first.label} inside Work Profile.")
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }

        val reason = if (targetProfiles.isEmpty()) {
            "No Work Profile is active on this device yet. Set up Work Profile first, or open your main app copy."
        } else {
            "This app is not installed inside your Work Profile yet. Open the Work tab Play Store to install it there, or open your main app copy."
        }
        return Result.failure(IllegalStateException(reason))
    }

    /**
     * Removes the managed profile using the official DevicePolicyManager.wipeData(0) API.
     * ONLY succeeds when this app is the active Profile Owner—never fakes removal.
     */
    fun removeManagedProfileIfOwner(): Result<String> {
        val manager = dpm ?: return Result.failure(
            IllegalStateException("DevicePolicyManager unavailable on this device.")
        )
        if (!safeBool { manager.isProfileOwnerApp(context.packageName) }) {
            return Result.failure(
                IllegalStateException("Multi Business Cloner is not the active Profile Owner. Remove existing Work Profiles from Android Settings → Passwords & accounts.")
            )
        }
        return try {
            manager.wipeData(0)
            Result.success("Work Profile removal requested via Android Enterprise API.")
        } catch (e: SecurityException) {
            Result.failure(e)
        }
    }

    fun openAccountsOrWorkSettings(): Boolean {
        val candidates = listOf(
            Intent(Settings.ACTION_SYNC_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                if (intent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(intent)
                    return true
                }
            } catch (_: Exception) {
                // Try next fallback
            }
        }
        return false
    }

    fun openSecuritySettings(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            openAccountsOrWorkSettings()
        }
    }

    fun openNotificationSettings(): Boolean {
        return try {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            } else {
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = android.net.Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun countWorkProfileLaunchableApps(targetProfiles: List<UserHandle>): Int {
        var count = 0
        for (handle in targetProfiles) {
            count += try {
                launcherApps?.getActivityList(null, handle)?.size ?: 0
            } catch (_: Exception) {
                0
            }
        }
        return count
    }

    private fun safeBool(block: () -> Boolean): Boolean {
        return try {
            block()
        } catch (_: Exception) {
            false
        }
    }
}
