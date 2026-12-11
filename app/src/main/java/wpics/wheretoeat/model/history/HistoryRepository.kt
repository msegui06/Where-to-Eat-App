package wpics.wheretoeat.model.history

import kotlinx.coroutines.flow.Flow
import wpics.wheretoeat.model.context.MealTimeWindow
import wpics.wheretoeat.model.location.Coordinate
import wpics.wheretoeat.model.restaurant.Restaurant

interface HistoryRepository {
    suspend fun addPick(
        restaurant: Restaurant,
        mealWindow: MealTimeWindow,
        coordinate: Coordinate? = null
    )

    fun picks(): Flow<List<PickRestaurant>>

    suspend fun setFavorite(id: Long, favorite: Boolean)

    suspend fun clear()
}