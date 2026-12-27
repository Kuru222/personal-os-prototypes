package com.example.final_locationnotif.location.providers

import com.example.final_locationnotif.location.models.LocationProfile
import com.example.final_locationnotif.location.models.SmartLocation

interface LocationProvider {

    suspend fun getLocation(
        profile: LocationProfile
    ): SmartLocation?

}