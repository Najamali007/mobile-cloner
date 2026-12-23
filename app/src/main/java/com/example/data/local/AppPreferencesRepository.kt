package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "multi_business_cloner_prefs"
)

data class AppPreferences(
    val setupRemindersEnabled: Boolean = false,
    val compatibilityAlertsEnabled: Boolean = true,
    val quietHoursEnabled: Boolean = false,
    val quietHoursRange: String = "22:00 – 07:00",
    val hideSensitiveLabelsOnDashboard: Boolean = false,
    val showSystemAppsInList: Boolean = false,
    val acknowledgeNoFakeCloning: Boolean = true,
    val lockScreenPrivacyReminder: Boolean = true,
    val captureAllAppNotifications: Boolean = true,
    val storeNotificationPreviews: Boolean = true,
    val forwardAlertsWhenClosed: Boolean = true
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val SETUP_REMINDERS = booleanPreferencesKey("setup_reminders_enabled")
        val COMPATIBILITY_ALERTS = booleanPreferencesKey("compatibility_alerts_enabled")
        val QUIET_HOURS = booleanPreferencesKey("quiet_hours_enabled")
        val QUIET_HOURS_RANGE = stringPreferencesKey("quiet_hours_range")
        val HIDE_SENSITIVE_LABELS = booleanPreferencesKey("hide_sensitive_labels")
        val SHOW_SYSTEM_APPS = booleanPreferencesKey("show_system_apps")
        val LOCK_PRIVACY_REMINDER = booleanPreferencesKey("lock_privacy_reminder")
        val CAPTURE_ALL_NOTIFS = booleanPreferencesKey("capture_all_notifications")
        val STORE_NOTIF_PREVIEWS = booleanPreferencesKey("store_notification_previews")
        val FORWARD_CLOSED_ALERTS = booleanPreferencesKey("forward_alerts_when_closed")
    }

    val preferencesFlow: Flow<AppPreferences> = context.appDataStore.data.map { prefs ->
        AppPreferences(
            setupRemindersEnabled = prefs[Keys.SETUP_REMINDERS] ?: false,
            compatibilityAlertsEnabled = prefs[Keys.COMPATIBILITY_ALERTS] ?: true,
            quietHoursEnabled = prefs[Keys.QUIET_HOURS] ?: false,
            quietHoursRange = prefs[Keys.QUIET_HOURS_RANGE] ?: "22:00 – 07:00",
            hideSensitiveLabelsOnDashboard = prefs[Keys.HIDE_SENSITIVE_LABELS] ?: false,
            showSystemAppsInList = prefs[Keys.SHOW_SYSTEM_APPS] ?: false,
            lockScreenPrivacyReminder = prefs[Keys.LOCK_PRIVACY_REMINDER] ?: true,
            captureAllAppNotifications = prefs[Keys.CAPTURE_ALL_NOTIFS] ?: true,
            storeNotificationPreviews = prefs[Keys.STORE_NOTIF_PREVIEWS] ?: true,
            forwardAlertsWhenClosed = prefs[Keys.FORWARD_CLOSED_ALERTS] ?: true
        )
    }

    suspend fun setSetupRemindersEnabled(enabled: Boolean) {
        context.appDataStore.edit { it[Keys.SETUP_REMINDERS] = enabled }
    }

    suspend fun setCompatibilityAlertsEnabled(enabled: Boolean) {
        context.appDataStore.edit { it[Keys.COMPATIBILITY_ALERTS] = enabled }
    }

    suspend fun setQuietHoursEnabled(enabled: Boolean) {
        context.appDataStore.edit { it[Keys.QUIET_HOURS] = enabled }
    }

    suspend fun setQuietHoursRange(range: String) {
        context.appDataStore.edit { it[Keys.QUIET_HOURS_RANGE] = range }
    }

    suspend fun setHideSensitiveLabels(hidden: Boolean) {
        context.appDataStore.edit { it[Keys.HIDE_SENSITIVE_LABELS] = hidden }
    }

    suspend fun setShowSystemApps(show: Boolean) {
        context.appDataStore.edit { it[Keys.SHOW_SYSTEM_APPS] = show }
    }

    suspend fun setLockScreenPrivacyReminder(enabled: Boolean) {
        context.appDataStore.edit { it[Keys.LOCK_PRIVACY_REMINDER] = enabled }
    }

    suspend fun setCaptureAllAppNotifications(enabled: Boolean) {
        context.appDataStore.edit { it[Keys.CAPTURE_ALL_NOTIFS] = enabled }
    }

    suspend fun setStoreNotificationPreviews(enabled: Boolean) {
        context.appDataStore.edit { it[Keys.STORE_NOTIF_PREVIEWS] = enabled }
    }

    suspend fun setForwardAlertsWhenClosed(enabled: Boolean) {
        context.appDataStore.edit { it[Keys.FORWARD_CLOSED_ALERTS] = enabled }
    }

    suspend fun resetAllPreferences() {
        context.appDataStore.edit { it.clear() }
    }
}
