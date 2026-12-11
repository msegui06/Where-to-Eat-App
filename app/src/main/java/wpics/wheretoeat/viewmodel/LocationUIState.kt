package wpics.wheretoeat.viewmodel

import wpics.wheretoeat.model.location.Coordinate

data class LocationUIState(
    val permissionGranted: Boolean = false,

    val isLoading: Boolean = false,

    val status: String = "Tap request permission to begin",

    val coordinate: Coordinate? = null,

    val city: String? = null,

    val geofenceStatus: String? = null,

    val manualCity: String = ""
)