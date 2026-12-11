package wpics.wheretoeat.model.restaurant

import wpics.wheretoeat.model.location.Coordinate

interface RestaurantRepository {
    /**
     * finds restaurants near [center] that match [query] (e.g., "ramen restaurant")
     *
     * @return the matches sorted nearest to furthest, or a failure
     */
    suspend fun findNearby(
        center: Coordinate,
        query: String,
        radiusMeters: Int
    ): Result<List<Restaurant>>
}