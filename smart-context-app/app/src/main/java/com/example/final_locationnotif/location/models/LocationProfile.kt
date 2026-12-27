package com.example.final_locationnotif.location.models

enum class LocationProfile(

    val maxAgeMillis: Long,

    val desiredAccuracy: Float,

    val allowGps: Boolean

) {

    BATTERY_SAVER(

        10 * 60 * 1000,

        150f,

        false

    ),

    BALANCED(

        2 * 60 * 1000,

        75f,

        false

    ),

    HIGH_ACCURACY(

        30 * 1000,

        20f,

        true

    ),

    NAVIGATION(

        10 * 1000,

        8f,

        true

    )

}