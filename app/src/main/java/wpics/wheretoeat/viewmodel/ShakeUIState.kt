package wpics.wheretoeat.viewmodel

import wpics.wheretoeat.model.context.MealTimeWindow
import wpics.wheretoeat.model.restaurant.Restaurant

data class ShakeUIState (
    val sensorAvailable: Boolean = true,
    val gForce: Float = 1f,
    val shakeCount: Int = 0,
    val mealWindow: MealTimeWindow = MealTimeWindow.OFF_PEAK,
    val pick: Restaurant? = null,
    val searching: Boolean = false,     // true while loc + rest search is running after a shake
    val shakeJustHappened: Boolean = false,
    val shakeFired: Boolean = false,
    val message: String = "Waiting for sensor..."
)