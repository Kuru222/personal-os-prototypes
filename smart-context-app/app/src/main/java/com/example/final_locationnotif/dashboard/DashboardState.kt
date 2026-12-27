package com.example.final_locationnotif.dashboard

import com.example.final_locationnotif.location.models.SmartLocation

data class DashboardState(

    val currentLocation: SmartLocation? = null,

    val totalLocations: Int = 0,

    val totalNotifications: Int = 0,

    val batteryStrategy: String = "PASSIVE",

    val loading: Boolean = false,

    val error: String? = null

)