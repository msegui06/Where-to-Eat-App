package wpics.wheretoeat.model.location

import android.Manifest
import android.content.Context
import android.location.Geocoder
import android.util.Log
import androidx.annotation.RequiresPermission
import java.util.Locale
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

class PlayServicesLocationRepository(
    private val context: Context
) : LocationRepository {
    @RequiresPermission(
        allOf =
            [Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION]
    )

    override suspend fun getLastKnownOrCurrentLocation(): Coordinate? {
        val client = LocationServices.getFusedLocationProviderClient(context)

        // try to get location
        try {
            return suspendCancellableCoroutine { continuation ->
                client.lastLocation.addOnSuccessListener { location ->
                    if (location != null) {
                        continuation.resume(Coordinate(location.latitude, location.longitude))
                    } else {
                        // case where GPS is off
                        val cts = CancellationTokenSource()

                        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                            .addOnSuccessListener { cur ->
                                continuation.resume(cur?.let {
                                    Coordinate(it.latitude, it.longitude)
                                })
                            }
                            .addOnFailureListener {
                                Log.e("WheretoEat", "Location is null. GPS may be disabled")
                            }
                    }
                }.addOnFailureListener { e ->
                    Log.e("WheretoEat", "Location fetch failed:${e.message}")
                }
            }
        } catch (e: SecurityException) {
            Log.e("WheretoEat", "Permission error: ${e.message}")
            return null
        }
    }

    override suspend fun geocodeCity(name: String): Place? =
        withContext(Dispatchers.IO) {
            try {
                val g = Geocoder(context, Locale.getDefault())
                val addresses = g.getFromLocationName(name, 1)

                // match found
                if (!addresses.isNullOrEmpty()) {
                    val address = addresses[0]
                    val newCoord = Coordinate(address.latitude, address.longitude)

                    Place(address.locality ?: address.subAdminArea, newCoord)
                } else {
                    null
                }
            } catch (e: Exception) {
                null
            }
        }

    override suspend fun reverseGeocodeCity(coordinate: Coordinate): String? =
        withContext(Dispatchers.IO) {
            try {
                val g = Geocoder(context, Locale.getDefault())
                val r = g.getFromLocation(coordinate.lat, coordinate.lng, 1)

                r?.firstOrNull()?.locality ?: r?.firstOrNull()?.subAdminArea
            } catch (e: Exception) {
                null
            }
        }
}