package com.example.final_locationnotif.notification.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.final_locationnotif.common.datastore.DatabaseProvider
import com.example.final_locationnotif.notification.models.NotificationPayload
import com.example.final_locationnotif.notification.repository.NotificationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SmartNotificationListenerService : NotificationListenerService() {

    private val serviceScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val repository by lazy {

        NotificationRepository(

            DatabaseProvider
                .notificationDatabase(this)
                .notificationDao()

        )

    }

    override fun onNotificationPosted(
        sbn: StatusBarNotification?
    ) {

        if (sbn == null) return

        val notification = sbn.notification ?: return

        val extras = notification.extras

        val title =
            extras?.getCharSequence("android.title")?.toString()

        val content =
            extras?.getCharSequence("android.text")?.toString()

        val appName = try {

            packageManager
                .getApplicationLabel(

                    packageManager.getApplicationInfo(
                        sbn.packageName,
                        0
                    )

                ).toString()

        } catch (e: Exception) {

            sbn.packageName

        }

        val payload = NotificationPayload(

            packageName = sbn.packageName,

            appName = appName,

            title = title,

            content = content,

            timestamp = sbn.postTime,

            category = notification.category,

            priority = notification.priority

        )

        serviceScope.launch {

            repository.save(payload)

        }

    }

}