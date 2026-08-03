package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {
    @Query("SELECT * FROM offline_locations WHERE isSynced = 0 ORDER BY timestampMs ASC")
    fun getUnsyncedLocations(): Flow<List<LocationHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(location: LocationHistoryEntity)

    @Query("UPDATE offline_locations SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<Long>)

    @Query("DELETE FROM offline_locations WHERE isSynced = 1")
    suspend fun clearSyncedLocations()
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorite_stops ORDER BY savedAtMs DESC")
    fun getAllFavoriteStops(): Flow<List<FavoriteStopEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteStopEntity)

    @Query("DELETE FROM favorite_stops WHERE stopId = :stopId")
    suspend fun deleteFavoriteById(stopId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_stops WHERE stopId = :stopId)")
    fun isFavorite(stopId: String): Flow<Boolean>
}

@Dao
interface IncidentDao {
    @Query("SELECT * FROM cached_incidents ORDER BY timestampMs DESC")
    fun getAllIncidents(): Flow<List<IncidentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncident(incident: IncidentEntity)

    @Query("UPDATE cached_incidents SET isResolved = 1 WHERE incidentId = :id")
    suspend fun resolveIncident(id: String)
}
