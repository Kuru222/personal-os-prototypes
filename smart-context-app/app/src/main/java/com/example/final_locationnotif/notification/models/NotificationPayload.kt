package com.example.final_locationnotif.notification.models

data class NotificationPayload(

    val packageName: String,

    val appName: String,

    val title: String?,

    val content: String?,

    val timestamp: Long,

    val category: String?,

    val priority: Int

)