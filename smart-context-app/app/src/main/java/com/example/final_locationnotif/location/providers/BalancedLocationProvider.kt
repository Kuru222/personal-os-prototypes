package com.example.final_locationnotif.location.providers

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.example.final_locationnotif.location.models.LocationProfile
import com.example.final_locationnotif.location.models.LocationSource
import com.example.final_locationnotif.location.models.LocationStatus
import com.example.final_locationnotif.location.models.SmartLocation
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

class BalancedLocationProvider(
    private val context: Context
) : LocationProvider {

    @SuppressLint("MissingPermission")
    override suspend fun getLocation(
        profile: LocationProfile
    ): SmartLocation? {

        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            return null
        }

        return withTimeoutOrNull(2500L) {
            suspendCancellableCoroutine { continuation ->

                val request = CurrentLocationRequest.Builder()
                    .setPriority(Priority.PRIORITY_BALANCED_POWER_ACCURACY)
                    .setMaxUpdateAgeMillis(profile.maxAgeMillis)
                    .build()

                LocationServices
                    .getFusedLocationProviderClient(context)
                    .getCurrentLocation(request, null)
                    .addOnSuccessListener { location ->

                        if (!continuation.isActive) return@addOnSuccessListener

                        val finalLoc = location ?: getSystemLocation(context)

                        if (finalLoc == null) {
                            continuation.resume(null)
                            return@addOnSuccessListener
                        }

                        continuation.resume(
                            SmartLocation(
                                latitude = finalLoc.latitude,
                                longitude = finalLoc.longitude,
                                accuracy = finalLoc.accuracy,
                                timestamp = finalLoc.time,
                                altitude = if (finalLoc.hasAltitude()) finalLoc.altitude else null,
                                speed = if (finalLoc.hasSpeed()) finalLoc.speed else null,
                                bearing = if (finalLoc.hasBearing()) finalLoc.bearing else null,
                                source = LocationSource.BALANCED,
                                status = LocationStatus.FRESH
                            )
                        )

                    }
                    .addOnFailureListener {

                        if (!continuation.isActive) return@addOnFailureListener

                        val finalLoc = getSystemLocation(context)
                        if (finalLoc != null) {
                            continuation.resume(
                                SmartLocation(
                                    latitude = finalLoc.latitude,
                                    longitude = finalLoc.longitude,
                                    accuracy = finalLoc.accuracy,
                                    timestamp = finalLoc.time,
                                    altitude = if (finalLoc.hasAltitude()) finalLoc.altitude else null,
                                    speed = if (finalLoc.hasSpeed()) finalLoc.speed else null,
                                    bearing = if (finalLoc.hasBearing()) finalLoc.bearing else null,
                                    source = LocationSource.BALANCED,
                                    status = LocationStatus.FRESH
                                )
                            )
                        } else {
                            continuation.resume(null)
                        }

                    }

            }
        }

    }

    @SuppressLint("MissingPermission")
    private fun getSystemLocation(context: Context): android.location.Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? android.location.LocationManager ?: return null
        var best: android.location.Location? = null
        val providers = listOf(
            android.location.LocationManager.GPS_PROVIDER,
            android.location.LocationManager.NETWORK_PROVIDER,
            android.location.LocationManager.PASSIVE_PROVIDER
        )
        for (p in providers) {
            try {
                val l = lm.getLastKnownLocation(p) ?: continue
                if (best == null || l.time > best.time) {
                    best = l
                }
            } catch (_: Exception) {}
        }
        return best
    }

}