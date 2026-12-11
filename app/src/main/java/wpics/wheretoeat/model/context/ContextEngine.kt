package wpics.wheretoeat.model.context

import wpics.wheretoeat.model.restaurant.Restaurant

enum class MealTimeWindow { BREAKFAST, LUNCH, DINNER, OFF_PEAK }

object ContextEngine {
    const val SHAKE_THRESHOLD_G = 2.7f
    const val DEBOUNCE_MS = 1_000L
    const val RESULT_VISIBLE_MS = 3_000L
    const val SEARCH_RADIUS_METERS = 3_000

    // placeholder until restaurant API is wired
    val sampleRestaurants = listOf(
        Restaurant("Ramen House", "Ramen"),
        Restaurant("Taco Corner", "Mexican"),
        Restaurant("Green Bowl", "Salad"),
        Restaurant("Slice Society", "Pizza"),
        Restaurant("Pho 164", "Vietnamese")
    )

    fun mealWindow(
        hour: Int,
        schedule: MealSchedule = MealSchedule()
    ):  MealTimeWindow = schedule.windowAt(hour)

    fun isShake(
        g: Float,
        now: Long,
        lastShakeAt: Long
    ): Boolean =
        g > SHAKE_THRESHOLD_G && now - lastShakeAt > DEBOUNCE_MS

    /**
     * what to search for based on user's craving if given, otherwise based on the meal time window
     */
    fun searchQuery(
        meal: MealTimeWindow,
        craving: String
    ): String {
        val c = craving.trim()
        if (c.isNotEmpty()) return "$c restaurant"
        return when (meal) {
            MealTimeWindow.BREAKFAST -> "breakfast"
            MealTimeWindow.LUNCH -> "lunch restaurant"
            MealTimeWindow.DINNER -> "dinner restaurant"
            MealTimeWindow.OFF_PEAK -> "restaurant"
        }
    }

    fun candidatePool(
        found: List<Restaurant>,
        radiusMeters: Int
    ): List<Restaurant> {
        val within = found.filter { (it.distanceMeters ?: Int.MAX_VALUE) <= radiusMeters }
        return within.ifEmpty() {
            found.sortedBy { it.distanceMeters ?: Int.MAX_VALUE }.take(5)
        }
    }

    fun message(
        shakeJustHappened: Boolean,
        picked: Restaurant?,
        meal: MealTimeWindow
    ): String = when {
        shakeJustHappened && picked != null ->
            "Decision made: ${picked.name} (${picked.cuisine})."
        meal != MealTimeWindow.OFF_PEAK ->
            "It's ${meal.name.lowercase()} time. Shake your phone and I'll pick for you."
        else -> "Shake your phone any time to help you pick your next meal!"
    }
}