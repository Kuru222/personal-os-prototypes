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
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class PassiveLocationProvider(
    private val context: Context
) : LocationProvider {

    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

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

        return suspendCancellableCoroutine { continuation ->

            val request = CurrentLocationRequest.Builder()
                .setPriority(Priority.PRIORITY_PASSIVE)
                .build()

            fusedClient
                .getCurrentLocation(request, null)
                .addOnSuccessListener { location ->

                    if (!continuation.isActive) return@addOnSuccessListener

                    if (location == null) {
                        continuation.resume(null)
                        return@addOnSuccessListener
                    }

                    continuation.resume(

                        SmartLocation(

                            latitude = location.latitude,

                            longitude = location.longitude,

                            accuracy = location.accuracy,

                            timestamp = location.time,

                            altitude = if (location.hasAltitude()) location.altitude else null,

                            speed = if (location.hasSpeed()) location.speed else null,

                            bearing = if (location.hasBearing()) location.bearing else null,

                            source = LocationSource.PASSIVE,

                            status = LocationStatus.FRESH

                        )

                    )

                }
                .addOnFailureListener {

                    if (continuation.isActive) {

                        continuation.resume(null)

                    }

                }

        }

    }

}