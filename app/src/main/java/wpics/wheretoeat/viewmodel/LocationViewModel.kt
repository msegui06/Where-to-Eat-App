package wpics.wheretoeat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import wpics.wheretoeat.model.location.LocationRepository

class LocationViewModel(
    private val repository: LocationRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(LocationUIState())

    val uiState: StateFlow<LocationUIState> = _uiState

    fun onPermissionResult(granted: Boolean) {
        _uiState.value = _uiState.value.copy(
            permissionGranted = granted,
            status = if (granted) "Permission granted. Tap Get My Location." else "Permission denied. Discuss privacy + fallback."
        )
    }

    fun fetchLocationAndCity() {
        if (!_uiState.value.permissionGranted) return
        _uiState.value = _uiState.value.copy(isLoading = true, status = "Fetching location...")

        viewModelScope.launch {
            val cord = repository.getLastKnownOrCurrentLocation()
            _uiState.value = if (cord == null) {
                _uiState.value.copy(isLoading = false, status = "No location available")
            } else {
                val city = repository.reverseGeocodeCity(cord)
                _uiState.value.copy(
                    isLoading = false, status = "Got coordinates!",
                    coordinate = cord, city = city
                )
            }
        }
    }

}