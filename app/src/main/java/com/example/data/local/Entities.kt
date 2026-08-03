package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "offline_locations")
data class LocationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: String,
    val latitude: Double,
    val longitude: Double,
    val speedKmh: Double,
    val timestampMs: Long,
    val isSynced: Boolean = false
)

@Entity(tableName = "favorite_stops")
data class FavoriteStopEntity(
    @PrimaryKey val stopId: String,
    val stopName: String,
    val routeName: String,
    val latitude: Double,
    val longitude: Double,
    val alertRadiusMeters: Int = 500,
    val savedAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_incidents")
data class IncidentEntity(
    @PrimaryKey val incidentId: String,
    val reporterName: String,
    val vehicleUnit: String,
    val type: String,
    val description: String,
    val timestampMs: Long,
    val latitude: Double,
    val longitude: Double,
    val isResolved: Boolean
)
