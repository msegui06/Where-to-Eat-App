package wpics.wheretoeat.model.location

interface LocationRepository {
    /**
     * a special function that can be paused and resumed without
     * blocking the underlying thread when retrieving a location
     *
     * @return A [Coordinate] containing latitude and longitude if
     * there is one, null otherwise
     */
    suspend fun getLastKnownOrCurrentLocation(): Coordinate?

    /**
     * a special function that can be paused and resumed: using
     * a provided city name retrieve a city with coordinates
     * without blocking the thread
     *
     * @param name A city name
     *
     * @return A place with city name and coordinates if found,
     * {@code null} otherwise
     */
    suspend fun geocodeCity(name: String): Place?

    /**
     * a special function that can b paused and resumed: gets a
     * city name from coordinates without blocking the thread
     *
     * @param coordinate A coordinate
     *
     * @return A city name if found, {@code null} otherwise
     */
    suspend fun reverseGeocodeCity(coordinate: Coordinate): String?
}