package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "command_logs")
data class CommandLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceId: String,
    val deviceName: String,
    val commandType: String, // "RING_ALARM", "FLASHLIGHT_TOGGLE", "SEND_NOTIFICATION", "CAMERA_SNAP", "LOCK_SCREEN", "LOCATE", "VOLUME_SET"
    val commandTitle: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "SUCCESS", // "SUCCESS", "PENDING", "FAILED"
    val isIncoming: Boolean = false // false if sent from controller, true if received by device
)
