package wpics.wheretoeat.model.context

/**
 * rule for when a meal reminder is sent
 */
object ReminderPolicy {
    /**
     * @return reason why no reminder has been sent, or null if one should be
     * [force] is the "run now" button -> skips every check so it notifications can be demonstrated
     */
    fun skipReason(
        force: Boolean,
        enabled: Boolean,
        meal: MealTimeWindow,
        alreadyRemindedForThisMeal: Boolean
    ): String? = when {
        force -> null
        !enabled -> "reminders are off"
        meal == MealTimeWindow.OFF_PEAK -> "not a meal time"
        alreadyRemindedForThisMeal -> "already reminded for ${meal.name.lowercase()} today"
        else -> null
    }
}