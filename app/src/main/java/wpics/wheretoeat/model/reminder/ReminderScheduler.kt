package wpics.wheretoeat.model.reminder

interface ReminderScheduler {
    /**
     * checks every 15 min
     */
    fun schedule()

    fun cancel()

    /**
     * for testing notifications
     */
    fun runNow()
}