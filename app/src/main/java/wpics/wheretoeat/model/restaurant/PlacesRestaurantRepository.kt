package wpics.wheretoeat.model.restaurant

import android.location.Location
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import wpics.wheretoeat.model.location.Coordinate
import java.net.HttpURLConnection
import java.net.URL

/**
 * Google Places API (New), Text Search
 */
class PlacesRestaurantRepository(
    private val apiKey: String
) : RestaurantRepository {
    override suspend fun findNearby(
        center: Coordinate,
        query: String,
        radiusMeters: Int
    ): Result<List<Restaurant>> = withContext(Dispatchers.IO) {
        try {
            require(apiKey.isNotBlank()) { "PLACES_API_KEY is missing" }

            val body = JSONObject()
                .put("textQuery", query)
                .put("includedType", "restaurant")
                .put("maxResultCount", 20)
                .put("locationBias", JSONObject()
                        .put("circle", JSONObject()
                            .put(
                            "center", JSONObject()
                                .put("latitude", center.lat)
                                .put("longitude", center.lng)
                        ).put("radius", radiusMeters.toDouble())
                    )
                )

            val conn = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 10_000
                readTimeout = 10_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("X-Goog-Api-Key", apiKey)
                setRequestProperty("X-Goog-FieldMask", FIELD_MASK)
            }
            try {
                conn.outputStream.use { it.write(body.toString().toByteArray()) }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) error("Places API error ${errorMessage(text)}")
                Result.success(parse(text, center))
            } finally {
                conn.disconnect()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parse(
        json: String,
        center: Coordinate
    ): List<Restaurant> {
        val places = JSONObject(json).optJSONArray("places") ?: return emptyList()
        return (0 until places.length()).mapNotNull { i ->
            val p = places.getJSONObject(i)
            val name = p.optJSONObject("displayName")?.optString("text").orEmpty()
            val loc = p.optJSONObject("location")
            if (name.isBlank() || loc == null) return@mapNotNull null

            val coord = Coordinate(loc.getDouble("latitude"), loc.getDouble("longitude"))
            val d = FloatArray(1)
            Location.distanceBetween(center.lat, center.lng, coord.lat, coord.lng, d)

            Restaurant(
                name = name,
                cuisine = p.optJSONObject("primaryTypeDisplayName")?.optString("text")?.takeIf { it.isNotBlank() } ?: "Restaurant",
                address = p.optString("formattedAddress").takeIf { it.isNotBlank() },
                coordinate = coord,
                distanceMeters = d[0].toInt()
            )
        }.sortedBy { it.distanceMeters }
    }

    private fun errorMessage(body: String): String =
        runCatching { JSONObject(body).getJSONObject("error").getString("message") }
            .getOrElse { body.take(200) }

    private companion object {
        const val ENDPOINT = "https://places.googleapis.com/v1/places:searchText"

        const val FIELD_MASK = "places.displayName,places.formattedAddress,places.location,places.primaryTypeDisplayName"
    }
}