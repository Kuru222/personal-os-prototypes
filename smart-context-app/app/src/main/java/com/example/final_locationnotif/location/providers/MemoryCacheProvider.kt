package com.example.final_locationnotif.location.providers

import com.example.final_locationnotif.location.models.SmartLocation

object MemoryCacheProvider {

    @Volatile
    private var cachedLocation: SmartLocation? = null

    fun save(location: SmartLocation) {
        cachedLocation = location
    }

    fun get(): SmartLocation? {
        return cachedLocation
    }

    fun clear() {
        cachedLocation = null
    }

    fun hasLocation(): Boolean {
        return cachedLocation != null
    }

}