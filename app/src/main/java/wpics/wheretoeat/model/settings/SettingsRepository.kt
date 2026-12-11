package wpics.wheretoeat.model.settings

import kotlinx.coroutines.flow.Flow
import wpics.wheretoeat.model.context.MealSchedule
import wpics.wheretoeat.model.reminder.BackgroundRun

interface SettingsRepository {
    val themeMode: Flow<ThemeMode>
    val mealSchedule: Flow<MealSchedule>
    val notificationsEnabled: Flow<Boolean>
    val lastBackgroundRun: Flow<BackgroundRun?>

    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setMealSchedule(schedule: MealSchedule)
    suspend fun setNotificationsEnabled(enabled: Boolean)
    suspend fun recordBackgroundRun(run: BackgroundRun)
    suspend fun lastReminderKey(): String? // make sure each meal is reminded of at most once per day
    suspend fun setLastReminderKey(key: String)
}