package com.example.final_locationnotif.context.models

enum class TimelineType {

    LOCATION,

    NOTIFICATION

}

data class TimelineItem(

    val id: Long,

    val timestamp: Long,

    val type: TimelineType,

    val title: String,

    val subtitle: String,

    val latitude: Double? = null,

    val longitude: Double? = null,

    val source: String? = null

)