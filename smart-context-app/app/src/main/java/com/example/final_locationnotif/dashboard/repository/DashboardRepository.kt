package com.example.final_locationnotif.dashboard.repository

import com.example.final_locationnotif.dashboard.DashboardState
import com.example.final_locationnotif.location.database.LocationDao
import com.example.final_locationnotif.location.models.LocationSource
import com.example.final_locationnotif.location.models.LocationStatus
import com.example.final_locationnotif.location.models.SmartLocation
import com.example.final_locationnotif.location.providers.MemoryCacheProvider
import com.example.final_locationnotif.notification.database.NotificationDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class DashboardRepository(

    private val locationDao: LocationDao,

    private val notificationDao: NotificationDao

) {

    suspend fun clearHistory() {

        locationDao.clear()

        notificationDao.clear()

        MemoryCacheProvider.clear()

    }

    val dashboardState: Flow<DashboardState> =

        combine(

            locationDao.getAllLocations(),

            notificationDao.getAllNotifications()

        ) { locations, notifications ->

            val latestLocation = locations.firstOrNull()

            DashboardState(

                currentLocation = latestLocation?.let {

                    SmartLocation(

                        latitude = it.latitude,

                        longitude = it.longitude,

                        accuracy = it.accuracy,

                        timestamp = it.timestamp,

                        altitude = it.altitude,

                        speed = it.speed,

                        bearing = it.bearing,

                        source = try {
                            LocationSource.valueOf(it.source)
                        } catch (e: Exception) {
                            LocationSource.BALANCED
                        },

                        status = try {
                            LocationStatus.valueOf(it.status)
                        } catch (e: Exception) {
                            LocationStatus.FRESH
                        }

                    )

                },

                totalLocations = locations.size,

                totalNotifications = notifications.size,

                batteryStrategy = latestLocation?.source ?: "NONE",

                loading = false,

                error = null

            )

        }

}
