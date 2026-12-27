package com.example.final_locationnotif.location.engine

import android.content.Context
import com.example.final_locationnotif.common.datastore.DatabaseProvider
import com.example.final_locationnotif.location.models.LocationProfile
import com.example.final_locationnotif.location.models.SmartLocation
import com.example.final_locationnotif.location.providers.AndroidCacheProvider
import com.example.final_locationnotif.location.providers.BalancedLocationProvider
import com.example.final_locationnotif.location.providers.GPSBurstProvider
import com.example.final_locationnotif.location.providers.LocationProvider
import com.example.final_locationnotif.location.providers.MemoryCacheProvider
import com.example.final_locationnotif.location.providers.PassiveLocationProvider
import com.example.final_locationnotif.location.repository.LocationRepository

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeoutOrNull

class SmartLocationEngine(
    private val context: Context,
    private val androidCacheProvider: LocationProvider = AndroidCacheProvider(context),
    private val passiveProvider: LocationProvider = PassiveLocationProvider(context),
    private val balancedProvider: LocationProvider = BalancedLocationProvider(context),
    private val gpsBurstProvider: LocationProvider = GPSBurstProvider(context)
) {

    companion object {
        private const val ACCURACY_BUFFER = 1.25f
    }

    private val repository by lazy {
        LocationRepository(
            DatabaseProvider
                .locationDatabase(context)
                .locationDao()
        )
    }

    /**
     * Returns the RAM cached location instantly.
     * This never activates GPS or any hardware.
     */
    fun getCachedLocationSync(): SmartLocation? {
        return MemoryCacheProvider.get()
    }

    /**
     * Loads the latest location from Room database if RAM cache is empty.
     */
    suspend fun getLastSavedLocation(): SmartLocation? {
        MemoryCacheProvider.get()?.let { return it }

        val entity = repository.latestLocation() ?: return null
        val smartLoc = SmartLocation(
            latitude = entity.latitude,
            longitude = entity.longitude,
            accuracy = entity.accuracy,
            altitude = entity.altitude,
            speed = entity.speed,
            bearing = entity.bearing,
            timestamp = entity.timestamp,
            source = try {
                com.example.final_locationnotif.location.models.LocationSource.valueOf(entity.source)
            } catch (e: Exception) {
                com.example.final_locationnotif.location.models.LocationSource.PASSIVE
            },
            status = com.example.final_locationnotif.location.models.LocationStatus.STALE
        )
        MemoryCacheProvider.save(smartLoc)
        return smartLoc
    }

    /**
     * Parallel location pipeline with 3.0s timeout cap.
     */
    suspend fun getLocation(
        profile: LocationProfile
    ): SmartLocation? = coroutineScope {

        var bestLocation: SmartLocation? = null

        fun checkCandidate(loc: SmartLocation?): SmartLocation? {
            if (loc == null) return null
            if (acceptable(loc, profile)) return loc
            if (isBetter(loc, bestLocation, profile)) {
                bestLocation = loc
            }
            return null
        }

        // 1. Instant RAM Cache (< 1 ms)
        MemoryCacheProvider.get()?.let {
            checkCandidate(it)?.let { match ->
                return@coroutineScope match
            }
        }

        // 2. Fast System Cache (< 50 ms)
        androidCacheProvider.getLocation(profile)?.let {
            checkCandidate(it)?.let { match ->
                save(match)
                return@coroutineScope match
            }
        }

        // 3. Fast Passive (< 50 ms)
        passiveProvider.getLocation(profile)?.let {
            checkCandidate(it)?.let { match ->
                save(match)
                return@coroutineScope match
            }
        }

        // 4. Parallel Fused & GPS fetch (capped at 3.0 seconds total)
        val match = withTimeoutOrNull(3000L) {
            val balancedDeferred = async { balancedProvider.getLocation(profile) }
            val gpsDeferred =
                if (profile.allowGps) async { gpsBurstProvider.getLocation(profile) } else null

            checkCandidate(balancedDeferred.await())?.let { balanced ->
                gpsDeferred?.cancel()
                return@withTimeoutOrNull balanced
            }

            checkCandidate(gpsDeferred?.await())
        }

        if (match != null) {
            save(match)
            return@coroutineScope match
        }

        // Return best candidate if available
        bestLocation?.let {
            save(it)
            return@coroutineScope it
        }

        // Fallback to database
        getLastSavedLocation()
    }

    /**
     * Prefers a recent location over an old one, then the more accurate one.
     */
    private fun isBetter(
        location: SmartLocation,
        current: SmartLocation?,
        profile: LocationProfile
    ): Boolean {

        if (current == null) return true

        val fresh = location.isFresh(profile.maxAgeMillis)

        if (fresh != current.isFresh(profile.maxAgeMillis)) return fresh

        return location.accuracy < current.accuracy

    }

    /**
     * Recent enough, and accurate enough with a 25% tolerance
     * to avoid unnecessary GPS escalation.
     */
    private fun acceptable(
        location: SmartLocation,
        profile: LocationProfile
    ): Boolean {

        return location.isFresh(profile.maxAgeMillis) &&
                location.accuracy <= profile.desiredAccuracy * ACCURACY_BUFFER

    }

    /**
     * Saves to both RAM and Room.
     */
    private suspend fun save(
        location: SmartLocation
    ) {

        MemoryCacheProvider.save(location)

        repository.saveLocation(location)

    }

}
