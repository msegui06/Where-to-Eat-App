package wpics.wheretoeat.model.restaurant

import wpics.wheretoeat.model.location.Coordinate

data class Restaurant(
    val name: String,
    val cuisine: String,
    val address: String? = null,
    val coordinate: Coordinate? = null,
    val distanceMeters: Int? = null
)