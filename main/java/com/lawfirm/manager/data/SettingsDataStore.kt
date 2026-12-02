package com.lawfirm.manager.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "law_firm_settings")

data class AppSettings(
    val officeName: String = "مكتب الميزان للمحاماة والاستشارات القانونية",
    val lawyerTitle: String = "الأستاذ المحامي",
    val currencySymbol: String = "ر.ي",
    val darkMode: Boolean = false,
    val biometricLockEnabled: Boolean = false,
    val alarmHour: Int = 20,          // 8:00 مساءً افتراضياً
    val alarmMinute: Int = 0,
    val daysBeforeAlarm: Int = 1,     // قبل الجلسة بيوم واحد
    val vibrateOnAlarm: Boolean = true,
    val transitionStyle: String = "SLIDE_FADE" // SLIDE_FADE, SCALE_FADE, JUDICIAL_CURTAIN
)

class SettingsDataStore(private val context: Context) {
    companion object {
        val OFFICE_NAME = stringPreferencesKey("office_name")
        val LAWYER_TITLE = stringPreferencesKey("lawyer_title")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock")
        val ALARM_HOUR = intPreferencesKey("alarm_hour")
        val ALARM_MINUTE = intPreferencesKey("alarm_minute")
        val DAYS_BEFORE = intPreferencesKey("days_before")
        val VIBRATE_ALARM = booleanPreferencesKey("vibrate_alarm")
        val TRANSITION_STYLE = stringPreferencesKey("transition_style")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            officeName = prefs[OFFICE_NAME] ?: "مكتب الميزان للمحاماة والاستشارات القانونية",
            lawyerTitle = prefs[LAWYER_TITLE] ?: "الأستاذ المحامي",
            currencySymbol = prefs[CURRENCY_SYMBOL] ?: "ر.ي",
            darkMode = prefs[DARK_MODE] ?: false,
            biometricLockEnabled = prefs[BIOMETRIC_LOCK] ?: false,
            alarmHour = prefs[ALARM_HOUR] ?: 20,
            alarmMinute = prefs[ALARM_MINUTE] ?: 0,
            daysBeforeAlarm = prefs[DAYS_BEFORE] ?: 1,
            vibrateOnAlarm = prefs[VIBRATE_ALARM] ?: true,
            transitionStyle = prefs[TRANSITION_STYLE] ?: "SLIDE_FADE"
        )
    }

    suspend fun updateOfficeProfile(officeName: String, lawyerTitle: String, currency: String) {
        context.dataStore.edit {
            it[OFFICE_NAME] = officeName
            it[LAWYER_TITLE] = lawyerTitle
            it[CURRENCY_SYMBOL] = currency
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[DARK_MODE] = enabled }
    }

    suspend fun setBiometricLock(enabled: Boolean) {
        context.dataStore.edit { it[BIOMETRIC_LOCK] = enabled }
    }

    suspend fun updateAlarmPreferences(hour: Int, minute: Int, daysBefore: Int, vibrate: Boolean) {
        context.dataStore.edit {
            it[ALARM_HOUR] = hour
            it[ALARM_MINUTE] = minute
            it[DAYS_BEFORE] = daysBefore
            it[VIBRATE_ALARM] = vibrate
        }
    }

    suspend fun setTransitionStyle(style: String) {
        context.dataStore.edit { it[TRANSITION_STYLE] = style }
    }
}
