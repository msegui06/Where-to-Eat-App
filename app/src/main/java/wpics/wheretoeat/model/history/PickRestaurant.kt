package wpics.wheretoeat.model.history

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pick_history")
data class PickRestaurant(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val restaurantName: String,
    val cuisine: String,
    val mealWindow: String,             // BREAKFAST / LUNCH / DINNER / OFF_PEAK
    val city: String? = null,
    val address: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val isFavorite: Boolean = false
)