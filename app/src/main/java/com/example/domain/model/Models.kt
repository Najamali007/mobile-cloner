package com.example.domain.model

import android.graphics.drawable.Drawable

enum class CompatibilityStatus(val label: String) {
    RECOMMENDED("Supported"),
    SUPPORTED_LIMITED("Limited"),
    MULTI_ACCOUNT_NATIVE("Native Multi-Account"),
    MANUAL_CHECK("Check Manually"),
    UNSUPPORTED("Not Recommended")
}

enum class IsolationMethod(val label: String, val shortLabel: String) {
    PERSONAL_PROFILE("Personal Profile", "Personal"),
    WORK_PROFILE("Android Work Profile", "Work Profile"),
    SAMSUNG_SECURE_FOLDER("Samsung Secure Folder", "Secure Folder"),
    SAMSUNG_DUAL_MESSENGER("Samsung Dual Messenger", "Dual Messenger"),
    NATIVE_IN_APP_SWITCH("Built-in Account Switcher", "In-App Switch")
}

enum class AccountStatus(val label: String) {
    PLANNED("Planned"),
    ACTIVE("Active"),
    PAUSED("Paused"),
    NEEDS_SETUP("Needs Setup")
}

enum class AppCategory(val label: String) {
    MESSAGING("Messaging"),
    COMMUNICATION("Team Comms"),
    EMAIL("Email"),
    SOCIAL_BUSINESS("Social Business"),
    OTHER("Utility")
}

data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val versionName: String,
    val icon: Drawable? = null,
    val isSystemApp: Boolean = false,
    val category: AppCategory = AppCategory.OTHER,
    val compatibility: CompatibilityStatus = CompatibilityStatus.MANUAL_CHECK,
    val supportedMethods: List<IsolationMethod> = listOf(IsolationMethod.WORK_PROFILE),
    val maxRealisticInstances: String = "1 per isolated Android profile",
    val compatibilityNotes: String = ""
)

data class CompatibilityReport(
    val packageName: String,
    val appName: String,
    val isInstalled: Boolean,
    val status: CompatibilityStatus,
    val category: AppCategory,
    val supportedMethods: List<IsolationMethod>,
    val realisticLimitSummary: String,
    val technicalNotes: String,
    val securityCaveats: List<String>
)

data class ProfileStatusInfo(
    val workProfileProvisioningAllowed: Boolean,
    val isAppProfileOwner: Boolean,
    val isAppDeviceOwner: Boolean,
    val isRunningInsideManagedProfile: Boolean,
    val activeUserProfileCount: Int,
    val crossProfileTargetAvailable: Boolean,
    val crossProfileAppCount: Int,
    val managedProfileStatusLabel: String,
    val statusDetailMessage: String,
    val androidVersionLabel: String,
    val apiLevel: Int,
    val securityPatchLevel: String,
    val supportsDpcApi31Plus: Boolean,
    val canLaunchCrossProfile: Boolean,
    val canRemoveManagedProfileDirectly: Boolean
)

data class StorageSnapshot(
    val totalDeviceBytes: Long,
    val availableDeviceBytes: Long,
    val usedDeviceBytes: Long,
    val appDatabaseBytes: Long,
    val appCacheBytes: Long,
    val appFilesBytes: Long,
    val trackedAccountsCount: Int,
    val permissionBoundaryNote: String
)

data class SamsungEnvironmentInfo(
    val manufacturer: String,
    val model: String,
    val deviceName: String,
    val isSamsungDevice: Boolean,
    val oneUiVersionHint: String,
    val isSecureFolderInstalled: Boolean,
    val isDualMessengerInstalled: Boolean,
    val isKnoxContainerCorePresent: Boolean,
    val canOpenSecureFolderLauncher: Boolean,
    val availabilitySummary: String
)

object AppRoute {
    const val DASHBOARD = "dashboard"
    const val INSTALLED_APPS = "installed_apps"
    const val ACCOUNTS = "accounts"
    const val PROFILES = "profiles"
    const val SETTINGS = "settings"
    const val COMPATIBILITY_CHECKER = "compatibility_checker"
    const val SAMSUNG_GUIDE = "samsung_guide"
    const val PROFILE_STATUS = "profile_status"
    const val NOTIFICATION_SETTINGS = "notification_settings"
    const val NOTIFICATIONS_INBOX = "notifications_inbox"
    const val STORAGE_INFO = "storage_info"
    const val PRIVACY_SECURITY = "privacy_security"
}
