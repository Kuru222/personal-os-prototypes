package com.example.final_locationnotif.notification.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(
        notification: NotificationEntity
    )

    @Query(
        "SELECT * FROM notification_history ORDER BY timestamp DESC"
    )
    fun getAllNotifications():
            Flow<List<NotificationEntity>>

    @Query(
        "DELETE FROM notification_history"
    )
    suspend fun clear()

}