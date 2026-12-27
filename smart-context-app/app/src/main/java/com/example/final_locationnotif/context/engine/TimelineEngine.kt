package com.example.final_locationnotif.context.engine

import com.example.final_locationnotif.context.models.TimelineItem
import com.example.final_locationnotif.context.models.TimelineType
import com.example.final_locationnotif.location.database.LocationEntity
import com.example.final_locationnotif.notification.database.NotificationEntity

object TimelineEngine {

    fun buildTimeline(

        locations: List<LocationEntity>,

        notifications: List<NotificationEntity>

    ): List<TimelineItem> {

        val timeline = mutableListOf<TimelineItem>()

        locations.forEach {

            timeline.add(

                TimelineItem(

                    id = it.id,

                    timestamp = it.timestamp,

                    type = TimelineType.LOCATION,

                    title = "Location",

                    subtitle = "${it.source} • ${it.accuracy} m",

                    latitude = it.latitude,

                    longitude = it.longitude,

                    source = it.source

                )

            )

        }

        notifications.forEach {

            timeline.add(

                TimelineItem(

                    id = it.id,

                    timestamp = it.timestamp,

                    type = TimelineType.NOTIFICATION,

                    title = it.appName,

                    subtitle = it.title ?: "",

                    source = "Notification"

                )

            )

        }

        return timeline.sortedByDescending {

            it.timestamp

        }

    }

}