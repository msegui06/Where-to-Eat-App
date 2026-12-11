package wpics.wheretoeat.model.sensor

import kotlinx.coroutines.flow.Flow

interface AccelerometerRepository {
    /**
     * true if device has an accelerometer
     */
    val isAvailable: Boolean

    fun gForce(): Flow<Float>
}