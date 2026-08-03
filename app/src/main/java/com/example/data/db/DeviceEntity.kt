package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "devices")
data class DeviceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val model: String,
    val deviceType: String, // "PHONE", "TABLET", "TV", "WATCH"
    val isCurrentDevice: Boolean = false,
    val isOnline: Boolean = true,
    val batteryLevel: Int = 85,
    val isCharging: Boolean = false,
    val storageAvailableGb: Float = 42.5f,
    val totalStorageGb: Float = 128.0f,
    val ramUsedPercent: Int = 48,
    val screenOn: Boolean = true,
    val flashlightOn: Boolean = false,
    val ringerMode: String = "NORMAL", // "NORMAL", "VIBRATE", "SILENT"
    val volumePercent: Int = 70,
    val ipAddress: String = "192.168.1.105",
    val wifiSsid: String = "Home_WiFi_5G",
    val locationLat: Double = 40.416775,
    val locationLng: Double = -3.703790,
    val locationAddress: String = "Madrid, España",
    val lastSyncTimestamp: Long = System.currentTimeMillis(),
    val pairingCode: String = "849201"
)
