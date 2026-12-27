package com.example.final_locationnotif.notification.repository

import com.example.final_locationnotif.notification.database.NotificationDao
import com.example.final_locationnotif.notification.database.NotificationEntity
import com.example.final_locationnotif.notification.models.NotificationPayload
import kotlinx.coroutines.flow.Flow

class NotificationRepository(

    private val dao: NotificationDao

) {

    val history: Flow<List<NotificationEntity>> =
        dao.getAllNotifications()

    suspend fun save(

        payload: NotificationPayload

    ) {

        dao.insert(

            NotificationEntity(

                packageName = payload.packageName,

                appName = payload.appName,

                title = payload.title,

                content = payload.content,

                timestamp = payload.timestamp,

                category = payload.category,

                priority = payload.priority

            )

        )

    }

    suspend fun clear() {

        dao.clear()

    }

}