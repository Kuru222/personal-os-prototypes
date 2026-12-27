package com.example.final_locationnotif

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.final_locationnotif.location.engine.SmartLocationEngine
import com.example.final_locationnotif.location.models.LocationProfile
import com.example.final_locationnotif.location.models.LocationSource
import com.example.final_locationnotif.location.models.LocationStatus
import com.example.final_locationnotif.location.models.SmartLocation
import com.example.final_locationnotif.location.providers.LocationProvider
import com.example.final_locationnotif.location.providers.MemoryCacheProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SmartLocationEngineTest {

    private class Fake(val location: SmartLocation?, val delayMs: Long = 0) : LocationProvider {
        var calls = 0

        override suspend fun getLocation(profile: LocationProfile): SmartLocation? {
            calls++
            delay(delayMs)
            return location
        }
    }

    private fun at(source: LocationSource, accuracy: Float, ageSeconds: Long = 0) = SmartLocation(
        latitude = 26.5,
        longitude = 80.2,
        accuracy = accuracy,
        timestamp = System.currentTimeMillis() - ageSeconds * 1000,
        source = source,
        status = LocationStatus.FRESH
    )

    private fun locate(
        profile: LocationProfile = LocationProfile.HIGH_ACCURACY,
        cache: SmartLocation? = null,
        balanced: SmartLocation? = null,
        gps: Fake = Fake(null)
    ): LocationSource? = runBlocking {
        SmartLocationEngine(
            ApplicationProvider.getApplicationContext<Context>(),
            Fake(cache), Fake(null), Fake(balanced), gps
        ).getLocation(profile)?.source
    }

    @Before
    fun clearMemory() = MemoryCacheProvider.clear()

    @Test
    fun recentMemoryIsReused() {
        MemoryCacheProvider.save(at(LocationSource.MEMORY, 10f, 5))
        val gps = Fake(at(LocationSource.GPS, 5f))
        assertEquals(LocationSource.MEMORY, locate(gps = gps))
        assertEquals(0, gps.calls)
    }

    @Test
    fun goodGpsBeatsPoorCache() {
        val gps = Fake(at(LocationSource.GPS, 5f))
        assertEquals(
            LocationSource.GPS,
            locate(cache = at(LocationSource.SYSTEM_CACHE, 500f), balanced = at(LocationSource.BALANCED, 100f), gps = gps)
        )
        assertEquals(LocationSource.GPS, MemoryCacheProvider.get()?.source)
    }

    @Test
    fun oldCacheIsNotAccepted() {
        val old = at(LocationSource.SYSTEM_CACHE, 10f, 86_400)
        assertEquals(LocationSource.GPS, locate(cache = old, gps = Fake(at(LocationSource.GPS, 5f))))
        MemoryCacheProvider.clear()
        assertEquals(LocationSource.BALANCED, locate(cache = old, balanced = at(LocationSource.BALANCED, 60f)))
    }

    @Test
    fun balancedProfileNeverUsesGps() {
        val gps = Fake(at(LocationSource.GPS, 5f))
        locate(LocationProfile.BALANCED, balanced = at(LocationSource.BALANCED, 500f), gps = gps)
        assertEquals(0, gps.calls)
    }

    @Test
    fun goodBalancedResultDoesNotWaitForGps() {
        val start = System.nanoTime()
        val gps = Fake(at(LocationSource.GPS, 5f), delayMs = 2500)
        assertEquals(LocationSource.BALANCED, locate(balanced = at(LocationSource.BALANCED, 15f), gps = gps))
        assertTrue((System.nanoTime() - start) / 1_000_000 < 2000)
    }
}
