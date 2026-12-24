package com.example.ui.state

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.AppNotificationEntity
import com.example.data.local.AppPreferences
import com.example.data.local.AppPreferencesRepository
import com.example.data.local.BusinessAccountEntity
import com.example.data.notifications.NotificationHelper
import com.example.data.repository.AccountRepository
import com.example.data.repository.AppCatalogRepository
import com.example.data.shortcuts.ShortcutHelper
import com.example.data.storage.SlotFolderManager
import com.example.data.storage.StorageInfoProvider
import com.example.domain.compatibility.AppCompatibilityChecker
import com.example.domain.model.AccountStatus
import com.example.domain.model.CompatibilityReport
import com.example.domain.model.CompatibilityStatus
import com.example.domain.model.InstalledAppInfo
import com.example.domain.model.IsolationMethod
import com.example.domain.model.ProfileStatusInfo
import com.example.domain.model.SamsungEnvironmentInfo
import com.example.domain.model.SlotBadgeColor
import com.example.domain.model.SlotBadgeIcon
import com.example.domain.model.SlotNameValidator
import com.example.domain.model.StorageSnapshot
import com.example.enterprise.WorkProfileManager
import com.example.notifications.BusinessNotificationListenerService
import com.example.samsung.SamsungEnvironmentDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SlotLaunchIssue(
    val account: BusinessAccountEntity,
    val title: String,
    val message: String,
    val isWorkProfile: Boolean,
    val isSecureFolder: Boolean,
    val canOpenMainCopy: Boolean
)

enum class AppListFilter(val label: String) {
    ALL("All"),
    SUPPORTED("Supported"),
    NATIVE_MULTI("Native Multi"),
    LIMITED("Limited"),
    CHECK_MANUALLY("Manual Check")
}

data class MainUiState(
    val isLoadingApps: Boolean = true,
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val filteredApps: List<InstalledAppInfo> = emptyList(),
    val appLoadError: String? = null,
    val appSearchQuery: String = "",
    val appFilter: AppListFilter = AppListFilter.ALL,
    val accounts: List<BusinessAccountEntity> = emptyList(),
    val notifications: List<AppNotificationEntity> = emptyList(),
    val unreadNotificationsCount: Int = 0,
    val isNotificationListenerEnabled: Boolean = false,
    val profileStatus: ProfileStatusInfo? = null,
    val samsungInfo: SamsungEnvironmentInfo? = null,
    val storageSnapshot: StorageSnapshot? = null,
    val preferences: AppPreferences = AppPreferences(),
    val checkerQuery: String = "com.whatsapp.w4b",
    val checkerReport: CompatibilityReport? = null,
    val hasNotificationPermission: Boolean = false
) {
    val totalDetectedApps: Int get() = installedApps.size
    val supportedAppsCount: Int
        get() = installedApps.count {
            it.compatibility == CompatibilityStatus.RECOMMENDED ||
                it.compatibility == CompatibilityStatus.MULTI_ACCOUNT_NATIVE ||
                it.compatibility == CompatibilityStatus.SUPPORTED_LIMITED
        }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val accountRepository = AccountRepository(database.businessAccountDao())
    private val notificationDao = database.appNotificationDao()
    private val preferencesRepository = AppPreferencesRepository(application)
    private val appCatalogRepository = AppCatalogRepository(application)
    private val storageInfoProvider = StorageInfoProvider(application)
    private val slotFolderManager = SlotFolderManager(application)
    val workProfileManager = WorkProfileManager(application)

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    private val _isLoadingApps = MutableStateFlow(true)
    private val _appLoadError = MutableStateFlow<String?>(null)
    private val _appSearchQuery = MutableStateFlow("")
    private val _appFilter = MutableStateFlow(AppListFilter.ALL)
    private val _profileStatus = MutableStateFlow<ProfileStatusInfo?>(null)
    private val _samsungInfo = MutableStateFlow<SamsungEnvironmentInfo?>(null)
    private val _storageSnapshot = MutableStateFlow<StorageSnapshot?>(null)
    private val _checkerQuery = MutableStateFlow("com.whatsapp.w4b")
    private val _checkerReport = MutableStateFlow<CompatibilityReport?>(null)
    private val _hasNotifPermission = MutableStateFlow(NotificationHelper.hasNotificationPermission(application))
    private val _listenerEnabled = MutableStateFlow(
        BusinessNotificationListenerService.isNotificationAccessEnabled(application)
    )

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    // Filter installed apps off the main thread so search & chips stay silky smooth
    private val filteredAppsFlow = combine(_installedApps, _appSearchQuery, _appFilter) { apps, query, filter ->
        val q = query.trim()
        apps.filter { app ->
            val matchesFilter = when (filter) {
                AppListFilter.ALL -> true
                AppListFilter.SUPPORTED -> app.compatibility == CompatibilityStatus.RECOMMENDED
                AppListFilter.NATIVE_MULTI -> app.compatibility == CompatibilityStatus.MULTI_ACCOUNT_NATIVE
                AppListFilter.LIMITED -> app.compatibility == CompatibilityStatus.SUPPORTED_LIMITED
                AppListFilter.CHECK_MANUALLY ->
                    app.compatibility == CompatibilityStatus.MANUAL_CHECK ||
                        app.compatibility == CompatibilityStatus.UNSUPPORTED
            }
            val matchesSearch = q.isEmpty() ||
                app.appName.contains(q, ignoreCase = true) ||
                app.packageName.contains(q, ignoreCase = true) ||
                app.category.label.contains(q, ignoreCase = true)
            matchesFilter && matchesSearch
        }
    }.flowOn(Dispatchers.Default)

    private val appsBundleFlow = combine(
        _isLoadingApps,
        _installedApps,
        filteredAppsFlow,
        _appLoadError,
        combine(_appSearchQuery, _appFilter) { q, f -> q to f }
    ) { loading, apps, filtered, err, qf ->
        AppsBundle(loading, apps, filtered, err, qf.first, qf.second)
    }

    private val notificationsBundleFlow = combine(
        notificationDao.observeRecent(),
        notificationDao.observeUnreadCount(),
        _listenerEnabled
    ) { list, unread, enabled ->
        NotificationsBundle(list, unread, enabled)
    }

    val uiState: StateFlow<MainUiState> = combine(
        appsBundleFlow,
        accountRepository.allAccounts,
        notificationsBundleFlow,
        combine(
            preferencesRepository.preferencesFlow,
            _profileStatus,
            _samsungInfo,
            _storageSnapshot
        ) { prefs, profile, samsung, storage ->
            SystemPrefsBundle(prefs, profile, samsung, storage)
        },
        combine(_checkerQuery, _checkerReport, _hasNotifPermission) { q, report, notifPerm ->
            CheckerBundle(q, report, notifPerm)
        }
    ) { appsBundle, accounts, notifBundle, sysBundle, checkerBundle ->
        MainUiState(
            isLoadingApps = appsBundle.loading,
            installedApps = appsBundle.apps,
            filteredApps = appsBundle.filtered,
            appLoadError = appsBundle.error,
            appSearchQuery = appsBundle.query,
            appFilter = appsBundle.filter,
            accounts = accounts,
            notifications = notifBundle.list,
            unreadNotificationsCount = notifBundle.unreadCount,
            isNotificationListenerEnabled = notifBundle.listenerEnabled,
            profileStatus = sysBundle.profile,
            samsungInfo = sysBundle.samsung,
            storageSnapshot = sysBundle.storage,
            preferences = sysBundle.prefs,
            checkerQuery = checkerBundle.query,
            checkerReport = checkerBundle.report,
            hasNotificationPermission = checkerBundle.hasNotifPermission
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    private val _showAddAccountDialog = MutableStateFlow(false)
    val showAddAccountDialog: StateFlow<Boolean> = _showAddAccountDialog.asStateFlow()

    private val _editingAccount = MutableStateFlow<BusinessAccountEntity?>(null)
    val editingAccount: StateFlow<BusinessAccountEntity?> = _editingAccount.asStateFlow()

    private val _prefillPackage = MutableStateFlow<Pair<String, String>?>(null)
    val prefillPackage: StateFlow<Pair<String, String>?> = _prefillPackage.asStateFlow()

    private val _slotLaunchIssue = MutableStateFlow<SlotLaunchIssue?>(null)
    val slotLaunchIssue: StateFlow<SlotLaunchIssue?> = _slotLaunchIssue.asStateFlow()

    init {
        refreshAll()
        checkCompatibility("com.whatsapp.w4b")
    }

    fun refreshAll() {
        refreshSystemInfo()
        refreshInstalledApps()
    }

    fun refreshNotificationAccessStatus() {
        val ctx = getApplication<Application>()
        val enabled = BusinessNotificationListenerService.isNotificationAccessEnabled(ctx)
        _listenerEnabled.value = enabled
        _hasNotifPermission.value = NotificationHelper.hasNotificationPermission(ctx)
        if (enabled) {
            BusinessNotificationListenerService.requestRebindIfEnabled(ctx)
        }
    }

    fun refreshSystemInfo() {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            val profile = workProfileManager.readProfileStatus()
            val samsung = SamsungEnvironmentDetector.detect(ctx)
            val currentCount = uiState.value.accounts.size
            val storage = storageInfoProvider.collectSnapshot(currentCount)
            val notifPerm = NotificationHelper.hasNotificationPermission(ctx)
            val listenerOn = BusinessNotificationListenerService.isNotificationAccessEnabled(ctx)
            _profileStatus.value = profile
            _samsungInfo.value = samsung
            _storageSnapshot.value = storage
            _hasNotifPermission.value = notifPerm
            _listenerEnabled.value = listenerOn
            if (listenerOn) {
                BusinessNotificationListenerService.requestRebindIfEnabled(ctx)
            }
        }
    }

    fun refreshStorage() {
        viewModelScope.launch(Dispatchers.IO) {
            _storageSnapshot.value = storageInfoProvider.collectSnapshot(uiState.value.accounts.size)
        }
    }

    fun refreshInstalledApps(includeSystemOverride: Boolean? = null) {
        viewModelScope.launch {
            _isLoadingApps.value = true
            _appLoadError.value = null
            try {
                val includeSystem = includeSystemOverride ?: uiState.value.preferences.showSystemAppsInList
                val apps = appCatalogRepository.loadInstalledApps(includeSystemApps = includeSystem)
                _installedApps.value = apps
                _checkerReport.value = evaluatePackageInternal(_checkerQuery.value, apps)
            } catch (e: Exception) {
                _appLoadError.value = e.message ?: "Unable to query installed applications."
            } finally {
                _isLoadingApps.value = false
            }
        }
    }

    fun updateAppSearch(query: String) {
        _appSearchQuery.value = query
    }

    fun updateAppFilter(filter: AppListFilter) {
        _appFilter.value = filter
    }

    fun updateCheckerQuery(query: String) {
        _checkerQuery.value = query
    }

    fun checkCompatibility(packageName: String) {
        val clean = packageName.trim()
        _checkerQuery.value = clean
        _checkerReport.value = evaluatePackageInternal(clean, _installedApps.value)
    }

    private fun evaluatePackageInternal(
        packageName: String,
        installed: List<InstalledAppInfo>
    ): CompatibilityReport? {
        val clean = packageName.trim().lowercase()
        if (clean.isEmpty()) return null
        val match = installed.firstOrNull { it.packageName.equals(clean, ignoreCase = true) }
        return AppCompatibilityChecker.evaluate(
            packageName = clean,
            appName = match?.appName,
            isInstalled = match != null,
            isSystemApp = match?.isSystemApp ?: false
        )
    }

    fun openAddAccountDialog(prefillAppName: String? = null, prefillPkg: String? = null) {
        _editingAccount.value = null
        _prefillPackage.value = if (prefillAppName != null && prefillPkg != null) {
            prefillAppName to prefillPkg
        } else {
            null
        }
        _showAddAccountDialog.value = true
    }

    fun openEditAccountDialog(account: BusinessAccountEntity) {
        _prefillPackage.value = null
        _editingAccount.value = account
        _showAddAccountDialog.value = true
    }

    fun dismissAccountDialog() {
        _showAddAccountDialog.value = false
        _editingAccount.value = null
        _prefillPackage.value = null
    }

    fun saveAccount(
        id: Long?,
        label: String,
        appName: String,
        packageName: String,
        isolationMethod: IsolationMethod,
        status: AccountStatus,
        businessRole: String,
        notes: String
    ) {
        if (label.isBlank() || appName.isBlank()) {
            emitMessage("Please enter an account label and application name.")
            return
        }
        viewModelScope.launch {
            if (id != null && id > 0L) {
                val existing = _editingAccount.value
                accountRepository.updateAccount(
                    BusinessAccountEntity(
                        id = id,
                        label = label,
                        appName = appName,
                        packageName = packageName.ifBlank { "com.whatsapp.w4b" },
                        isolationMethod = isolationMethod.name,
                        status = status.name,
                        businessRole = businessRole,
                        notes = notes,
                        createdAt = existing?.createdAt ?: System.currentTimeMillis()
                    )
                )
                emitMessage("Updated \"$label\".")
            } else {
                accountRepository.addAccount(
                    BusinessAccountEntity(
                        label = label,
                        appName = appName,
                        packageName = packageName.ifBlank { "com.whatsapp.w4b" },
                        isolationMethod = isolationMethod.name,
                        status = status.name,
                        businessRole = businessRole,
                        notes = notes
                    )
                )
                emitMessage("Saved \"$label\" locally.")
            }
            dismissAccountDialog()
            refreshStorage()
        }
    }

    fun saveSlot(
        id: Long?,
        rawLabel: String,
        appName: String,
        packageName: String,
        isolationMethod: IsolationMethod,
        badgeIcon: SlotBadgeIcon,
        badgeColor: SlotBadgeColor,
        pinToHome: Boolean
    ) {
        val cleanLabel = SlotNameValidator.sanitize(rawLabel)
        if (!SlotNameValidator.isValid(cleanLabel) || appName.isBlank()) {
            emitMessage("Enter 1 to 5 letters or numbers.")
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val savedEntity = if (id != null && id > 0L) {
                val existing = _editingAccount.value
                val updated = BusinessAccountEntity(
                    id = id,
                    label = cleanLabel,
                    appName = appName,
                    packageName = packageName,
                    isolationMethod = isolationMethod.name,
                    status = existing?.status ?: AccountStatus.ACTIVE.name,
                    businessRole = existing?.businessRole.orEmpty(),
                    notes = existing?.notes.orEmpty(),
                    badgeIcon = badgeIcon.name,
                    badgeColor = badgeColor.name,
                    slotFolderPath = existing?.slotFolderPath.orEmpty(),
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now
                )
                val folderPath = slotFolderManager.ensureSlotFolder(updated)
                val finalEntity = updated.copy(slotFolderPath = folderPath)
                accountRepository.updateAccount(finalEntity)
                emitMessage("Updated \"$cleanLabel\".")
                finalEntity
            } else {
                val draft = BusinessAccountEntity(
                    label = cleanLabel,
                    appName = appName,
                    packageName = packageName,
                    isolationMethod = isolationMethod.name,
                    status = AccountStatus.ACTIVE.name,
                    badgeIcon = badgeIcon.name,
                    badgeColor = badgeColor.name,
                    createdAt = now,
                    updatedAt = now
                )
                val newId = accountRepository.addAccount(draft)
                val withId = draft.copy(id = newId)
                val folderPath = slotFolderManager.ensureSlotFolder(withId)
                val finalEntity = withId.copy(slotFolderPath = folderPath)
                accountRepository.updateAccount(finalEntity)
                emitMessage("Saved \"$cleanLabel\".")
                finalEntity
            }
            if (pinToHome) {
                pinShortcut(savedEntity)
            }
            dismissAccountDialog()
            refreshStorage()
        }
    }

    fun pinShortcut(account: BusinessAccountEntity) {
        val drawable = _installedApps.value.firstOrNull { it.packageName == account.packageName }?.icon
        val result = ShortcutHelper.pinSlotShortcut(getApplication(), account, drawable)
        result.fold(
            onSuccess = { emitMessage(it) },
            onFailure = { emitMessage(it.message ?: "Could not pin shortcut on this launcher.") }
        )
    }

    fun dismissSlotLaunchIssue() {
        _slotLaunchIssue.value = null
    }

    fun openSlot(account: BusinessAccountEntity) {
        val ctx = getApplication<Application>()
        val method = IsolationMethod.entries.firstOrNull { it.name == account.isolationMethod }
        val mainAvailable = try {
            ctx.packageManager.getLaunchIntentForPackage(account.packageName) != null
        } catch (_: Exception) {
            false
        }
        when (method) {
            IsolationMethod.WORK_PROFILE -> {
                val result = workProfileManager.launchAppInWorkProfile(account.packageName)
                result.fold(
                    onSuccess = { emitMessage(it) },
                    onFailure = { err ->
                        _slotLaunchIssue.value = SlotLaunchIssue(
                            account = account,
                            title = "Work Profile Copy Not Ready",
                            message = err.message
                                ?: "This app is not installed inside your Work Profile yet.",
                            isWorkProfile = true,
                            isSecureFolder = false,
                            canOpenMainCopy = mainAvailable
                        )
                    }
                )
            }
            IsolationMethod.SAMSUNG_SECURE_FOLDER -> {
                if (!SamsungEnvironmentDetector.openSecureFolderApp(ctx)) {
                    _slotLaunchIssue.value = SlotLaunchIssue(
                        account = account,
                        title = "Secure Folder Not Launchable",
                        message = "One UI blocked or hid the Secure Folder launcher icon (it may be locked or not enabled yet). Open phone Settings and search \"Secure Folder\" — do NOT use Auto Blocker. Android also prevents apps from opening inside Secure Folder directly.",
                        isWorkProfile = false,
                        isSecureFolder = true,
                        canOpenMainCopy = mainAvailable
                    )
                }
            }
            else -> {
                launchInstalledApp(account.packageName, account.appName)
            }
        }
    }

    fun openSlotById(slotId: Long) {
        viewModelScope.launch {
            val found = withContext(Dispatchers.IO) {
                database.businessAccountDao().getAccountById(slotId)
            } ?: return@launch
            openSlot(found)
        }
    }

    fun deleteAccount(account: BusinessAccountEntity) {
        viewModelScope.launch {
            slotFolderManager.deleteSlotFolder(account.slotFolderPath)
            accountRepository.deleteAccount(account)
            emitMessage("Removed \"${account.label}\".")
            refreshStorage()
        }
    }

    fun clearAllAccounts() {
        viewModelScope.launch {
            slotFolderManager.clearAllSlotFolders()
            accountRepository.clearAllAccounts()
            emitMessage("All slots cleared.")
            refreshStorage()
        }
    }

    fun markNotificationReadAndOpen(item: AppNotificationEntity) {
        viewModelScope.launch {
            if (!item.isRead) {
                notificationDao.markRead(item.id)
            }
        }
        if (item.isWorkProfile) {
            launchAppInWorkProfile(item.packageName)
        } else {
            launchInstalledApp(item.packageName, item.appName)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            notificationDao.markAllRead()
        }
    }

    fun deleteNotification(id: Long) {
        viewModelScope.launch {
            notificationDao.deleteById(id)
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            notificationDao.clearAll()
            emitMessage("Notification inbox cleared.")
        }
    }

    fun openNotificationAccessSettings() {
        if (!BusinessNotificationListenerService.openNotificationListenerSettings(getApplication())) {
            emitMessage("Unable to open Notification Access settings.")
        }
    }

    fun openBatteryOptimizationSettings() {
        if (!BusinessNotificationListenerService.openBatteryOptimizationSettings(getApplication())) {
            emitMessage("Unable to open Battery Optimization settings.")
        }
    }

    fun launchInstalledApp(packageName: String, appName: String) {
        val ok = appCatalogRepository.launchInstalledApp(packageName)
        if (!ok) {
            emitMessage("$appName is not currently installed or launchable in this profile.")
        }
    }

    fun launchAppInWorkProfile(packageName: String) {
        val result = workProfileManager.launchAppInWorkProfile(packageName)
        result.fold(
            onSuccess = { emitMessage(it) },
            onFailure = { emitMessage(it.message ?: "Unable to launch app in Work Profile.") }
        )
    }

    fun removeManagedProfile() {
        val result = workProfileManager.removeManagedProfileIfOwner()
        result.fold(
            onSuccess = {
                emitMessage(it)
                refreshSystemInfo()
            },
            onFailure = { emitMessage(it.message ?: "Unable to remove Work Profile.") }
        )
    }

    fun openWorkProfileSettings() {
        if (!workProfileManager.openAccountsOrWorkSettings()) {
            emitMessage("Unable to open Android Accounts settings.")
        }
    }

    fun openSamsungSecureFolder() {
        val ctx = getApplication<Application>()
        if (!SamsungEnvironmentDetector.openSecureFolderApp(ctx)) {
            emitMessage("Secure Folder is hidden or not set up. Search \"Secure Folder\" in phone Settings (not Auto Blocker).")
        }
    }

    fun openDeviceSettings() {
        if (!SamsungEnvironmentDetector.openDeviceSettings(getApplication())) {
            emitMessage("Unable to open device Settings.")
        }
    }

    fun openSecuritySettings() {
        if (!SamsungEnvironmentDetector.openSecurityAndPrivacySettings(getApplication())) {
            emitMessage("Unable to open Security Settings.")
        }
    }

    fun openNotificationSettings() {
        if (!workProfileManager.openNotificationSettings()) {
            emitMessage("Unable to open Notification Settings.")
        }
    }

    fun buildProvisioningIntent(): Intent = workProfileManager.createProvisioningIntent()

    fun sendTestNotification() {
        val ok = NotificationHelper.postTestReminder(getApplication())
        if (ok) {
            emitMessage("Test workspace reminder sent.")
        } else {
            emitMessage("Notification permission is required to display reminders.")
        }
    }

    fun clearLocalCache() {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = storageInfoProvider.clearAppCache()
            _storageSnapshot.value = storageInfoProvider.collectSnapshot(uiState.value.accounts.size)
            emitMessage(if (ok) "App cache cleared." else "Could not clear cache.")
        }
    }

    fun updateNotificationPermissionFlag(granted: Boolean) {
        _hasNotifPermission.value = granted
    }

    fun setSetupRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setSetupRemindersEnabled(enabled)
        }
    }

    fun setCompatibilityAlertsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setCompatibilityAlertsEnabled(enabled)
        }
    }

    fun setQuietHoursEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setQuietHoursEnabled(enabled)
        }
    }

    fun setQuietHoursRange(range: String) {
        viewModelScope.launch {
            preferencesRepository.setQuietHoursRange(range)
        }
    }

    fun setCaptureAllAppNotifications(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setCaptureAllAppNotifications(enabled)
        }
    }

    fun setStoreNotificationPreviews(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setStoreNotificationPreviews(enabled)
        }
    }

    fun setForwardAlertsWhenClosed(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setForwardAlertsWhenClosed(enabled)
        }
    }

    fun setHideSensitiveLabels(hidden: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setHideSensitiveLabels(hidden)
        }
    }

    fun setShowSystemApps(show: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setShowSystemApps(show)
            refreshInstalledApps(includeSystemOverride = show)
        }
    }

    fun setLockScreenPrivacyReminder(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setLockScreenPrivacyReminder(enabled)
        }
    }

    fun buildMetadataSummaryText(): String {
        val state = uiState.value
        val lines = mutableListOf<String>()
        lines += "Multi Business Cloner — Local Metadata Summary"
        lines += "Note: Contains zero passwords, OTP codes, messages, or contacts."
        lines += "Detected Apps: ${state.totalDetectedApps} | Supported: ${state.supportedAppsCount}"
        lines += "Work Profile Status: ${state.profileStatus?.managedProfileStatusLabel ?: "Unknown"}"
        lines += "Notification Listener Active: ${state.isNotificationListenerEnabled}"
        lines += "Samsung Secure Folder Visible: ${state.samsungInfo?.isSecureFolderInstalled == true}"
        lines += "Tracked Accounts (${state.accounts.size}):"
        if (state.accounts.isEmpty()) {
            lines += "  - None"
        } else {
            state.accounts.forEach { acc ->
                lines += "  - ${acc.label} | ${acc.appName} (${acc.packageName}) | ${acc.isolationMethod} | ${acc.status}"
            }
        }
        return lines.joinToString("\n")
    }

    fun emitMessage(msg: String) {
        _messages.tryEmit(msg)
    }

    private data class AppsBundle(
        val loading: Boolean,
        val apps: List<InstalledAppInfo>,
        val filtered: List<InstalledAppInfo>,
        val error: String?,
        val query: String,
        val filter: AppListFilter
    )

    private data class NotificationsBundle(
        val list: List<AppNotificationEntity>,
        val unreadCount: Int,
        val listenerEnabled: Boolean
    )

    private data class SystemPrefsBundle(
        val prefs: AppPreferences,
        val profile: ProfileStatusInfo?,
        val samsung: SamsungEnvironmentInfo?,
        val storage: StorageSnapshot?
    )

    private data class CheckerBundle(
        val query: String,
        val report: CompatibilityReport?,
        val hasNotifPermission: Boolean
    )
}
