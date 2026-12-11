package wpics.wheretoeat.model.context

/**
 * 24hr day
 * [start] inclusive
 * [end] exclusive
 */
data class HourRange(
    val start: Int,
    val end: Int
) {
    operator fun contains(
        hour: Int
    ): Boolean = hour in start until end
}

data class MealSchedule(
    val breakfast: HourRange = HourRange(6, 11),
    val lunch: HourRange = HourRange(11, 15),
    val dinner: HourRange = HourRange(17, 22)
) {
    fun windowAt(
        hour: Int
    ): MealTimeWindow = when {
        hour in breakfast -> MealTimeWindow.BREAKFAST
        hour in lunch -> MealTimeWindow.LUNCH
        hour in dinner -> MealTimeWindow.DINNER
        else -> MealTimeWindow.OFF_PEAK
    }

    fun rangeOf(
        meal: MealTimeWindow
    ): HourRange? = when (meal) {
        MealTimeWindow.BREAKFAST -> breakfast
        MealTimeWindow.LUNCH -> lunch
        MealTimeWindow.DINNER -> dinner
        else -> null
    }

    fun withRange(
        meal: MealTimeWindow,
        range: HourRange
    ): MealSchedule = when (meal) {
        MealTimeWindow.BREAKFAST -> copy(breakfast = range)
        MealTimeWindow.LUNCH -> copy(lunch = range)
        MealTimeWindow.DINNER -> copy(dinner = range)
        else -> this
    }

    fun isValid(): Boolean =
        breakfast.start >= 0 &&
                breakfast.start < breakfast.end &&
                breakfast.end <= lunch.start &&
                lunch.start < lunch.end &&
                lunch.end <= dinner.start &&
                dinner.start < dinner.end &&
                dinner.end <= 24
}