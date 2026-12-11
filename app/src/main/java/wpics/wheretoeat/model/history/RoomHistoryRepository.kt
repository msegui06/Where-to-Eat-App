package wpics.wheretoeat.model.history

import kotlinx.coroutines.flow.Flow
import wpics.wheretoeat.model.context.MealTimeWindow
import wpics.wheretoeat.model.location.Coordinate
import wpics.wheretoeat.model.restaurant.Restaurant

class RoomHistoryRepository(
    private val dao: PickDao
) : HistoryRepository {
    override suspend fun addPick(
        restaurant: Restaurant,
        mealWindow: MealTimeWindow,
        coordinate: Coordinate?
    ) {
        dao.insert(
            PickRestaurant(
                timestamp = System.currentTimeMillis(),
                restaurantName = restaurant.name,
                cuisine = restaurant.cuisine,
                mealWindow = mealWindow.name,             // BREAKFAST / LUNCH / DINNER / OFF_PEAK
                city = null,
                address = null,
                lat = coordinate?.lat,
                lng = coordinate?.lng
            )
        )
    }

    override fun picks(): Flow<List<PickRestaurant>> = dao.observeAll()

    override suspend fun setFavorite(id: Long, favorite: Boolean) = dao.setFavorite(id, favorite)

    override suspend fun clear() = dao.clear()
}