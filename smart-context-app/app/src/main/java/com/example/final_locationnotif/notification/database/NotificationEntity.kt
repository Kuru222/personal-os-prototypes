package com.example.final_locationnotif.notification.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notification_history")
data class NotificationEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val packageName: String,

    val appName: String,

    val title: String?,

    val content: String?,

    val timestamp: Long,

    val category: String?,

    val priority: Int

)