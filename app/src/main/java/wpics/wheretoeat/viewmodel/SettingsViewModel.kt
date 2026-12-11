package wpics.wheretoeat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import wpics.wheretoeat.model.context.HourRange
import wpics.wheretoeat.model.context.MealSchedule
import wpics.wheretoeat.model.context.MealTimeWindow
import wpics.wheretoeat.model.reminder.BackgroundRun
import wpics.wheretoeat.model.reminder.ReminderScheduler
import wpics.wheretoeat.model.settings.SettingsRepository
import wpics.wheretoeat.model.settings.ThemeMode

class SettingsViewModel(
    private val repository: SettingsRepository,
    private val scheduler: ReminderScheduler
) : ViewModel() {
    val themeMode: StateFlow<ThemeMode?> = repository.themeMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val mealSchedule: StateFlow<MealSchedule> = repository.mealSchedule
        .stateIn(viewModelScope, SharingStarted.Eagerly, MealSchedule())

    val notificationsEnabled: StateFlow<Boolean> = repository.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val lastBackgroundRun: StateFlow<BackgroundRun?> = repository.lastBackgroundRun
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
    init {
        // if reminders are left on, make sure bg job exists
        viewModelScope.launch {
            if (repository.notificationsEnabled.first()) scheduler.schedule()
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setMealRange(meal: MealTimeWindow, range: HourRange) {
        val updated = mealSchedule.value.withRange(meal, range)
        if (!updated.isValid()) return
        viewModelScope.launch {
            repository.setMealSchedule(updated)
        }
    }

    fun resetMealRange() {
        viewModelScope.launch {
            repository.setMealSchedule(MealSchedule())
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
            if (enabled) scheduler.schedule() else scheduler.cancel()
        }
    }

    fun runReminderNow() {
        scheduler.runNow()
    }
}