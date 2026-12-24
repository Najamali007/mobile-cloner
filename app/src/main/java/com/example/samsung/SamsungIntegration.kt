package com.example.samsung

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import com.example.domain.model.SamsungEnvironmentInfo

/**
 * Isolated Samsung Galaxy integration helper.
 * Read-only detection and safe Settings navigation ONLY.
 * Explicitly does NOT claim programmatic control over Samsung Secure Folder or Knox containers.
 */
object SamsungEnvironmentDetector {

    const val PKG_SECURE_FOLDER = "com.samsung.knox.securefolder"
    const val PKG_DUAL_MESSENGER = "com.samsung.android.da.daagent"
    const val PKG_KNOX_CONTAINER = "com.samsung.android.knox.containercore"

    fun detect(context: Context): SamsungEnvironmentInfo {
        val manufacturer = Build.MANUFACTURER.orEmpty()
        val model = Build.MODEL.orEmpty()
        val device = Build.DEVICE.orEmpty()
        val isSamsung = manufacturer.equals("samsung", ignoreCase = true)

        val pm = context.packageManager
        val secureFolderInstalled = isPackageVisible(pm, PKG_SECURE_FOLDER)
        val dualMessengerInstalled = isPackageVisible(pm, PKG_DUAL_MESSENGER)
        val knoxContainerPresent = isPackageVisible(pm, PKG_KNOX_CONTAINER)
        val canLaunchSecureFolder = secureFolderInstalled && try {
            pm.getLaunchIntentForPackage(PKG_SECURE_FOLDER) != null
        } catch (_: Exception) {
            false
        }

        val oneUiHint = if (isSamsung) {
            when {
                Build.VERSION.SDK_INT >= 35 -> "One UI 7.x+ (Android ${Build.VERSION.RELEASE})"
                Build.VERSION.SDK_INT >= 34 -> "One UI 6.x (Android ${Build.VERSION.RELEASE})"
                Build.VERSION.SDK_INT >= 33 -> "One UI 5.x (Android ${Build.VERSION.RELEASE})"
                else -> "Samsung Experience / One UI (Android ${Build.VERSION.RELEASE})"
            }
        } else {
            "Non-Samsung device (${manufacturer.ifBlank { "Unknown" }})"
        }

        val summary = when {
            isSamsung && secureFolderInstalled ->
                "Samsung Galaxy detected with Secure Folder available. Open Secure Folder manually to add an isolated business app copy."
            isSamsung ->
                "Samsung Galaxy detected, though Secure Folder package was not visible (it may be disabled, unsupported on this model, or hidden by device policy)."
            else ->
                "This device is not reported as a Samsung Galaxy. Secure Folder is exclusive to supported Samsung Knox devices; use Android Work Profile instead."
        }

        return SamsungEnvironmentInfo(
            manufacturer = manufacturer.ifBlank { "Unknown" },
            model = model.ifBlank { "Android Device" },
            deviceName = device.ifBlank { "generic" },
            isSamsungDevice = isSamsung,
            oneUiVersionHint = oneUiHint,
            isSecureFolderInstalled = secureFolderInstalled,
            isDualMessengerInstalled = dualMessengerInstalled,
            isKnoxContainerCorePresent = knoxContainerPresent,
            canOpenSecureFolderLauncher = canLaunchSecureFolder,
            availabilitySummary = summary
        )
    }

    fun openSecureFolderApp(context: Context): Boolean {
        val pm = context.packageManager

        // 1. Standard launcher intent
        try {
            val direct = pm.getLaunchIntentForPackage(PKG_SECURE_FOLDER)
            if (direct != null) {
                direct.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(direct)
                return true
            }
        } catch (_: Exception) {
            // Try fallback queries below
        }

        // 2. Query any exported activity inside Secure Folder (One UI can hide the launcher icon)
        try {
            val queryIntent = Intent(Intent.ACTION_MAIN).apply {
                setPackage(PKG_SECURE_FOLDER)
            }
            val activities = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(queryIntent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(queryIntent, 0)
            }
            val target = activities.firstOrNull { it.activityInfo?.exported == true }
            if (target != null) {
                val intent = Intent(Intent.ACTION_MAIN).apply {
                    setClassName(target.activityInfo.packageName, target.activityInfo.name)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                return true
            }
        } catch (_: Exception) {
            // Try LauncherApps fallback below
        }

        // 3. Check LauncherApps across visible OS profiles (e.g. Knox user handle)
        try {
            val launcherApps = context.getSystemService(android.content.pm.LauncherApps::class.java)
            val userManager = context.getSystemService(android.os.UserManager::class.java)
            val profiles = userManager?.userProfiles.orEmpty()
            for (handle in profiles) {
                val found = launcherApps?.getActivityList(PKG_SECURE_FOLDER, handle)?.firstOrNull()
                if (found != null) {
                    launcherApps.startMainActivity(found.componentName, handle, null, null)
                    return true
                }
            }
        } catch (_: Exception) {
            // Secure Folder is hidden, locked, or not yet initialized
        }

        return false
    }

    fun openDeviceSettings(context: Context): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openSecurityAndPrivacySettings(context: Context): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            openDeviceSettings(context)
        }
    }

    private fun isPackageVisible(pm: PackageManager, pkg: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(pkg, 0)
            }
            true
        } catch (_: Exception) {
            false
        }
    }
}

data class GuideStep(
    val number: Int,
    val title: String,
    val detail: String,
    val tip: String
)

object SamsungSecureFolderGuideData {
    val setupSteps: List<GuideStep> = listOf(
        GuideStep(
            number = 1,
            title = "Open Samsung Security & Privacy",
            detail = "On your Galaxy phone, open Settings → Security and privacy → More security settings → Secure Folder.",
            tip = "You can also search \"Secure Folder\" in Settings or swipe down the Quick Panel."
        ),
        GuideStep(
            number = 2,
            title = "Sign in with Samsung Account",
            detail = "Verify your Samsung Account and accept Samsung Knox privacy terms to initialize the hardware-backed container.",
            tip = "Biometrics (fingerprint/PIN) can be set independently from your main lock screen."
        ),
        GuideStep(
            number = 3,
            title = "Add WhatsApp Business inside Secure Folder",
            detail = "Tap the '+' icon inside Secure Folder, choose Google Play Store (or Galaxy Store), and install the official WhatsApp Business app.",
            tip = "Always install from an official store—never sideload modified APKs."
        ),
        GuideStep(
            number = 4,
            title = "Register a Unique Business Number",
            detail = "Launch the Secure Folder copy of WhatsApp Business and verify a distinct phone number dedicated to that business line.",
            tip = "Chats, media, and contacts stay isolated from both Personal and Work Profile copies."
        ),
        GuideStep(
            number = 5,
            title = "Configure Notifications & Shortcuts",
            detail = "Inside Secure Folder → Settings → Notifications and data, choose whether notification previews appear when Secure Folder is locked.",
            tip = "Track your new business line in the Accounts tab here (metadata only, no passwords)."
        )
    )

    val realisticLimitations: List<String> = listOf(
        "Third-party apps cannot programmatically create, unlock, install apps into, or read data from Samsung Secure Folder.",
        "Secure Folder is only available on supported Samsung Galaxy devices with Samsung Knox.",
        "You can create only one Secure Folder per Galaxy device (not unlimited clones).",
        "Unlocked bootloader or rooted Galaxy devices permanently disable Knox Secure Folder.",
        "Samsung Dual Messenger works only for select personal messaging apps—WhatsApp Business typically relies on Work Profile + Secure Folder."
    )
}
