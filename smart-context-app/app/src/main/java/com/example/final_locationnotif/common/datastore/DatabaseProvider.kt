package com.example.final_locationnotif.common.datastore

import android.content.Context
import androidx.room.Room
import com.example.final_locationnotif.location.database.LocationDatabase
import com.example.final_locationnotif.notification.database.NotificationDatabase

object DatabaseProvider {

    @Volatile
    private var locationDatabase: LocationDatabase? = null

    @Volatile
    private var notificationDatabase: NotificationDatabase? = null

    fun locationDatabase(
        context: Context
    ): LocationDatabase {

        return locationDatabase ?: synchronized(this) {

            locationDatabase ?: Room.databaseBuilder(

                context.applicationContext,

                LocationDatabase::class.java,

                "location_database"

            ).fallbackToDestructiveMigration(dropAllTables = true).build().also {

                locationDatabase = it

            }

        }

    }

    fun notificationDatabase(
        context: Context
    ): NotificationDatabase {

        return notificationDatabase ?: synchronized(this) {

            notificationDatabase ?: Room.databaseBuilder(

                context.applicationContext,

                NotificationDatabase::class.java,

                "notification_database"

            ).fallbackToDestructiveMigration(dropAllTables = true).build().also {

                notificationDatabase = it

            }

        }

    }

}