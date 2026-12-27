package com.example.final_locationnotif.location.repository

import com.example.final_locationnotif.location.database.LocationDao
import com.example.final_locationnotif.location.database.LocationEntity
import com.example.final_locationnotif.location.models.SmartLocation
import kotlinx.coroutines.flow.Flow

class LocationRepository(

    private val dao: LocationDao

) {

    val history: Flow<List<LocationEntity>> =
        dao.getAllLocations()

    suspend fun saveLocation(

        location: SmartLocation

    ) {

        dao.insert(

            LocationEntity(

                latitude = location.latitude,

                longitude = location.longitude,

                accuracy = location.accuracy,

                altitude = location.altitude,

                speed = location.speed,

                bearing = location.bearing,

                timestamp = location.timestamp,

                source = location.source.name,

                status = location.status.name

            )

        )

    }

    suspend fun latestLocation() =
        dao.getLatestLocation()

}