package wpics.wheretoeat.model.reminder

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import wpics.wheretoeat.worker.MealReminderWorker
import java.util.concurrent.TimeUnit

class WorkManagerReminderScheduler(
    context: Context
): ReminderScheduler {
    private val workManager = WorkManager.getInstance(context.applicationContext)

    override fun schedule() {
        val request = PeriodicWorkRequestBuilder<MealReminderWorker>(15, TimeUnit.MINUTES).build()
        workManager.enqueueUniquePeriodicWork(
            PERIODIC_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    override fun cancel() {
        workManager.cancelUniqueWork(PERIODIC_NAME)
    }

    override fun runNow() {
        val request = OneTimeWorkRequestBuilder<MealReminderWorker>()
            .setInputData(workDataOf(MealReminderWorker.KEY_FORCE to true))
            .build()
        workManager.enqueue(request)
    }

    private companion object {
        const val PERIODIC_NAME = "meal_reminder_periodic"
    }
}