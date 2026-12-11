package wpics.wheretoeat.viewmodel

import android.icu.util.Calendar
import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import wpics.wheretoeat.model.context.ContextEngine
import wpics.wheretoeat.model.context.MealSchedule
import wpics.wheretoeat.model.context.MealTimeWindow
import wpics.wheretoeat.model.history.HistoryRepository
import wpics.wheretoeat.model.location.LocationRepository
import wpics.wheretoeat.model.restaurant.Restaurant
import wpics.wheretoeat.model.restaurant.RestaurantRepository
import wpics.wheretoeat.model.sensor.AccelerometerRepository
import wpics.wheretoeat.model.settings.SettingsRepository

class ShakeViewModel (
     accelerometer: AccelerometerRepository,
     private val locationRepository: LocationRepository,
     private val restaurantRepository: RestaurantRepository,
     private val  historyRepository: HistoryRepository,
    private val settingsRepository: SettingsRepository
): ViewModel() {
    private data class PickState(
        val restaurant: Restaurant? = null,
        val searching: Boolean = false,
        val note: String? = null
    )

    private data class PickOutcome(
        val restaurant: Restaurant?,
        val note: String?
    )

    private var lastShakeAt = 0L
    private var hasShaken = false
    private var craving = ""
    private var pickJob: Job? = null
    private val pickState = MutableStateFlow(PickState())

    /**
     * optional craving input
     */
    fun setCraving(text: String) {
        craving = text
    }

    private var schedule = MealSchedule()
    init {
        viewModelScope.launch {
            settingsRepository.mealSchedule.collect { schedule = it }
        }
    }

    private val sensorState: Flow<ShakeUIState> = accelerometer.gForce()
        .scan(ShakeUIState(sensorAvailable = accelerometer.isAvailable)) { prev, g ->
            val now = SystemClock.elapsedRealtime()
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val meal = ContextEngine.mealWindow(hour, schedule)

            val shake = ContextEngine.isShake(g, now, lastShakeAt)
            if (shake) {
                lastShakeAt = now
                hasShaken = true
            }
            prev.copy(
                gForce = g,
                mealWindow = meal,
                shakeCount = prev.shakeCount + if (shake) 1 else 0,
                shakeJustHappened = hasShaken && now - lastShakeAt < ContextEngine.RESULT_VISIBLE_MS,
                shakeFired = shake,
            )
        }.onEach {
            if (it.shakeFired) startPick(it.mealWindow)
        }

    /**
     * on listen to accelerometer when dashboard is open
     */
    val uiState: StateFlow<ShakeUIState> = combine(sensorState, pickState) { sensor, pick ->
        sensor.copy(
            pick = pick.restaurant,
            searching = pick.searching,
            message = when {
                pick.searching -> "Finding a restaurant near you..."
                pick.note != null -> pick.note
                else -> ContextEngine.message(sensor.shakeJustHappened, pick.restaurant, sensor.mealWindow)
            }
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        ShakeUIState(sensorAvailable = accelerometer.isAvailable)
    )

    private fun startPick(
        meal: MealTimeWindow
    ) {
        pickJob?.cancel()
        pickJob = viewModelScope.launch {
            pickState.update { it.copy(searching = true, note = null) }
            val outcome = choosePick(meal)
            pickState.update {
                PickState(
                    restaurant = outcome.restaurant ?: it.restaurant,
                    searching = false,
                    note = outcome.note
                )
            }
            // every success is saved w its timestamp + meal window
            outcome.restaurant?.let { historyRepository.addPick(it, meal, it.coordinate) }
        }
    }

    private suspend fun choosePick(
        meal: MealTimeWindow
    ): PickOutcome {
        val here = withTimeoutOrNull(LOCATION_TIMEOUT_MS) {
            locationRepository.getLastKnownOrCurrentLocation()
        } ?: return PickOutcome(
            null,
            "No location. Tap Request Permission, allow locaiton, and turn on GPS"
        )

        val query = ContextEngine.searchQuery(meal, craving)
        return restaurantRepository
            .findNearby(here, query, ContextEngine.SEARCH_RADIUS_METERS)
            .fold(
                onSuccess = { found ->
                    val pool = ContextEngine.candidatePool(found, ContextEngine.SEARCH_RADIUS_METERS)
                    if (pool.isEmpty()) {
                        PickOutcome(
                            null,
                            "No restaurants found for \"$query\" nearby. Try another craving."
                        )
                    } else {
                        PickOutcome(
                            pool.random(),
                            null
                        )
                    }
                },
                onFailure = { e ->
                    PickOutcome(
                        null,
                        "Couldn't search restaurants: ${e.message}"
                    )
                }
            )
    }

    private companion object {
        const val LOCATION_TIMEOUT_MS = 15_000L
    }
}