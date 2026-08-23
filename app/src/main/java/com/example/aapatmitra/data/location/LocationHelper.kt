package com.example.aapatmitra.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.*

enum class LocationState {
    IDLE,
    LOCATING,
    LOCATION_FOUND,
    PERMISSION_DENIED,
    GPS_DISABLED,
    ERROR
}

data class DeviceLocation(
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val city: String = "Gurugram",
    val state: String = "Haryana",
    val postalCode: String = "122002",
    val isRealGps: Boolean = false,
    val accuracyMeters: Float = 0f,
    val locationState: LocationState = LocationState.IDLE,
    val errorMessage: String? = null
)

object LocationHelper {

    const val DEFAULT_LAT = 28.4595
    const val DEFAULT_LNG = 77.0725
    const val DEFAULT_ADDRESS = "Golf Course Road, Sector 54, Gurugram, Haryana 122002"

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun isGpsEnabled(context: Context): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): DeviceLocation = withContext(Dispatchers.IO) {
        if (!hasLocationPermission(context)) {
            return@withContext DeviceLocation(
                latitude = DEFAULT_LAT,
                longitude = DEFAULT_LNG,
                address = DEFAULT_ADDRESS,
                isRealGps = false,
                locationState = LocationState.PERMISSION_DENIED,
                errorMessage = "Location permission is not granted"
            )
        }

        if (!isGpsEnabled(context)) {
            return@withContext DeviceLocation(
                latitude = DEFAULT_LAT,
                longitude = DEFAULT_LNG,
                address = DEFAULT_ADDRESS,
                isRealGps = false,
                locationState = LocationState.GPS_DISABLED,
                errorMessage = "GPS / Location services are turned off"
            )
        }

        var realLocation: Location? = null

        // 1. Try Google Play Services FusedLocationProviderClient first
        try {
            val fusedClient: FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)
            val cts = CancellationTokenSource()

            realLocation = withTimeoutOrNull(4500) {
                suspendCancellableCoroutine { continuation ->
                    fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                        .addOnSuccessListener { loc ->
                            if (continuation.isActive) {
                                continuation.resume(loc)
                            }
                        }
                        .addOnFailureListener {
                            if (continuation.isActive) {
                                continuation.resume(null)
                            }
                        }
                        .addOnCanceledListener {
                            if (continuation.isActive) {
                                continuation.resume(null)
                            }
                        }
                }
            }

            // If getCurrentLocation timed out, try fusedClient.lastLocation
            if (realLocation == null) {
                realLocation = withTimeoutOrNull(1500) {
                    suspendCancellableCoroutine { continuation ->
                        fusedClient.lastLocation
                            .addOnSuccessListener { loc ->
                                if (continuation.isActive) continuation.resume(loc)
                            }
                            .addOnFailureListener {
                                if (continuation.isActive) continuation.resume(null)
                            }
                    }
                }
            }
        } catch (_: Exception) {}

        // 2. Fallback to Android native LocationManager providers if Fused returned null
        if (realLocation == null) {
            try {
                val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                if (locationManager != null) {
                    val providers = listOf(
                        LocationManager.GPS_PROVIDER,
                        LocationManager.NETWORK_PROVIDER,
                        LocationManager.PASSIVE_PROVIDER
                    )
                    for (provider in providers) {
                        if (locationManager.isProviderEnabled(provider)) {
                            val loc = locationManager.getLastKnownLocation(provider)
                            if (loc != null) {
                                if (realLocation == null || loc.accuracy < realLocation.accuracy) {
                                    realLocation = loc
                                }
                            }
                        }
                    }
                }
            } catch (_: Exception) {}
        }

        if (realLocation != null) {
            val resolvedAddress = reverseGeocode(context, realLocation.latitude, realLocation.longitude)
            DeviceLocation(
                latitude = realLocation.latitude,
                longitude = realLocation.longitude,
                address = resolvedAddress.address,
                city = resolvedAddress.city,
                state = resolvedAddress.state,
                postalCode = resolvedAddress.postalCode,
                isRealGps = true,
                accuracyMeters = realLocation.accuracy,
                locationState = LocationState.LOCATION_FOUND,
                errorMessage = null
            )
        } else {
            DeviceLocation(
                latitude = DEFAULT_LAT,
                longitude = DEFAULT_LNG,
                address = DEFAULT_ADDRESS,
                isRealGps = false,
                locationState = LocationState.ERROR,
                errorMessage = "Could not acquire current GPS fix"
            )
        }
    }

    suspend fun reverseGeocode(context: Context, lat: Double, lng: Double): AddressResult = withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val addresses = geocoder.getFromLocation(lat, lng, 1)
                if (!addresses.isNullOrEmpty()) {
                    val addr = addresses[0]
                    val fullAddress = (0..addr.maxAddressLineIndex).mapNotNull { addr.getAddressLine(it) }.joinToString(", ")
                    return@withContext AddressResult(
                        address = fullAddress.ifBlank { "${addr.subLocality ?: ""}, ${addr.locality ?: "City"}, ${addr.adminArea ?: ""}" },
                        city = addr.locality ?: addr.subAdminArea ?: "Gurugram",
                        state = addr.adminArea ?: "Haryana",
                        postalCode = addr.postalCode ?: "122002"
                    )
                }
            } else {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(lat, lng, 1)
                if (!addresses.isNullOrEmpty()) {
                    val addr = addresses[0]
                    val fullAddress = (0..addr.maxAddressLineIndex).mapNotNull { addr.getAddressLine(it) }.joinToString(", ")
                    return@withContext AddressResult(
                        address = fullAddress.ifBlank { "${addr.subLocality ?: ""}, ${addr.locality ?: "City"}, ${addr.adminArea ?: ""}" },
                        city = addr.locality ?: addr.subAdminArea ?: "Gurugram",
                        state = addr.adminArea ?: "Haryana",
                        postalCode = addr.postalCode ?: "122002"
                    )
                }
            }
        } catch (_: Exception) {}

        AddressResult(
            address = "Lat: ${String.format(Locale.US, "%.5f", lat)}, Lng: ${String.format(Locale.US, "%.5f", lng)}",
            city = "Current Area",
            state = "Local",
            postalCode = "122002"
        )
    }

    /**
     * Calculate geographical distance in kilometers between two lat/lng pairs using Haversine formula
     */
    fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        val dist = earthRadiusKm * c
        return round(dist * 10) / 10.0
    }
}

data class AddressResult(
    val address: String,
    val city: String,
    val state: String,
    val postalCode: String
)
