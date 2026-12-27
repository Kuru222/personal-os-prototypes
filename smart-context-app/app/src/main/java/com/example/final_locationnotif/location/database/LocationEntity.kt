package com.example.final_locationnotif.location.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "location_history")
data class LocationEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val latitude: Double,

    val longitude: Double,

    val accuracy: Float,

    val altitude: Double?,

    val speed: Float?,

    val bearing: Float?,

    val timestamp: Long,

    val source: String,

    val status: String

)