package com.example.final_locationnotif.location.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(
        location: LocationEntity
    )

    @Query(
        "SELECT * FROM location_history ORDER BY timestamp DESC"
    )
    fun getAllLocations():
            Flow<List<LocationEntity>>

    @Query(
        "SELECT * FROM location_history ORDER BY timestamp DESC LIMIT 1"
    )
    suspend fun getLatestLocation(): LocationEntity?

    @Query(
        "DELETE FROM location_history"
    )
    suspend fun clear()

}