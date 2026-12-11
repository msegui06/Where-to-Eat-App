package wpics.wheretoeat.model.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import wpics.wheretoeat.model.context.HourRange
import wpics.wheretoeat.model.context.MealSchedule
import wpics.wheretoeat.model.reminder.BackgroundRun

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class DataStoreSettingsRepository(
    private val context: Context
) : SettingsRepository {
    // --------- theme ---------
    private val themeKey = stringPreferencesKey("theme_mode")

    // --------- meal times ---------
    private val breakfastStart = intPreferencesKey("breakfast_start")
    private val breakfastEnd = intPreferencesKey("breakfast_end")

    private val lunchStart = intPreferencesKey("lunch_start")
    private val lunchEnd = intPreferencesKey("lunch_end")

    private val dinnerStart = intPreferencesKey("dinner_start")
    private val dinnerEnd = intPreferencesKey("dinner_end")

    // --------- notifications ---------
    private val notificationKey = booleanPreferencesKey("notification_enabled")
    private val lastRunTimeKey = longPreferencesKey("last_run_time")
    private val lastRunResultKey = stringPreferencesKey("last_run_result")
    private val lastReminderKey = stringPreferencesKey("last_reminder")

    private val data: Flow<Preferences> = context.settingsDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e

    }
    override val themeMode: Flow<ThemeMode> = data.map { prefs ->
        ThemeMode.entries.firstOrNull { it.name == prefs[themeKey] } ?: ThemeMode.SYSTEM
    }

    override val mealSchedule: Flow<MealSchedule> = data.map { prefs ->
        val defaults = MealSchedule()
        val saved = MealSchedule(
            breakfast = HourRange(
                prefs[breakfastStart] ?: defaults.breakfast.start,
                prefs[breakfastEnd] ?: defaults.breakfast.end
            ),
            lunch = HourRange(
                prefs[lunchStart] ?: defaults.lunch.start,
                prefs[lunchEnd] ?: defaults.lunch.end
            ),
            dinner = HourRange(
                prefs[dinnerStart] ?: defaults.dinner.start,
                prefs[dinnerEnd] ?: defaults.dinner.end
            )
        )
        if (saved.isValid()) saved else defaults
    }

    override val notificationsEnabled: Flow<Boolean> = data.map { it[notificationKey] ?: false }

    override val lastBackgroundRun: Flow<BackgroundRun?> = data.map { prefs ->
        val time = prefs[lastRunTimeKey]
        val result = prefs[lastRunResultKey]
        if (time != null && result != null) BackgroundRun(time, result) else null
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[themeKey] = mode.name }
    }

    override suspend fun setMealSchedule(schedule: MealSchedule) {
        if (!schedule.isValid()) return
        context.settingsDataStore.edit {
            it[breakfastStart] = schedule.breakfast.start
            it[breakfastEnd] = schedule.breakfast.end

            it[lunchStart] = schedule.lunch.start
            it[lunchEnd] = schedule.lunch.end

            it[dinnerStart] = schedule.dinner.start
            it[dinnerEnd] = schedule.dinner.end
        }
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[notificationKey] = enabled }
    }

    override suspend fun recordBackgroundRun(run: BackgroundRun) {
        context.settingsDataStore.edit {
            it[lastRunTimeKey] = run.timeMillis
            it[lastRunResultKey] = run.result
        }
    }

    override suspend fun lastReminderKey(): String? = data.first()[lastReminderKey]

    override suspend fun setLastReminderKey(key: String) {
        context.settingsDataStore.edit { it[lastReminderKey] = key }
    }
}