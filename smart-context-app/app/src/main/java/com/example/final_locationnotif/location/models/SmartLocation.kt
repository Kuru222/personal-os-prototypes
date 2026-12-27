package com.example.final_locationnotif.location.models

data class SmartLocation(

    val latitude: Double,

    val longitude: Double,

    val accuracy: Float,

    val timestamp: Long,

    val altitude: Double? = null,

    val speed: Float? = null,

    val bearing: Float? = null,

    val source: LocationSource,

    val status: LocationStatus

) {

    fun ageMillis(): Long =
        System.currentTimeMillis() - timestamp

    fun ageSeconds(): Long =
        ageMillis() / 1000

    fun isFresh(maxAgeMillis: Long): Boolean =
        ageMillis() <= maxAgeMillis

}