package wpics.wheretoeat.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.flow.first
import wpics.wheretoeat.model.context.ContextEngine
import wpics.wheretoeat.model.context.ReminderPolicy
import wpics.wheretoeat.model.reminder.BackgroundRun
import wpics.wheretoeat.model.settings.DataStoreSettingsRepository
import java.time.LocalDateTime

class MealReminderWorker(
    context: Context,
    params: WorkerParameters
): CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val force = inputData.getBoolean(KEY_FORCE, false)
        val repo = DataStoreSettingsRepository(applicationContext)

        val now = LocalDateTime.now()
        val meal = repo.mealSchedule.first().windowAt(now.hour)
        val mealKey = "${now.toLocalDate()}-${meal.name}"

        val skipReason = ReminderPolicy.skipReason(
            force = force,
            enabled = repo.notificationsEnabled.first(),
            meal = meal,
            alreadyRemindedForThisMeal = repo.lastReminderKey() == mealKey
        )

        val outcome = when {
            skipReason != null -> "Skipped: $skipReason"
            !MealNotifier.canPost(applicationContext) -> "Skipped: notification permission not granted"
            else -> {
                MealNotifier.post(applicationContext, ContextEngine.message(false, null, meal))
                // run now demo
                if (!force) repo.setLastReminderKey(mealKey)
                "Reminder sent (${meal.name.lowercase()})"
            }
        }

        repo.recordBackgroundRun(
            BackgroundRun(
                timeMillis = System.currentTimeMillis(),
                result = (if (force) "Run now: " else "Scheduled: ") + outcome
            )
        )

        return Result.success()
    }

    companion object {
        const val KEY_FORCE = "force"
    }
}