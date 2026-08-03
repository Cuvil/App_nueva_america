package com.example.data.hardware

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log

data class RealBatteryInfo(
    val levelPercent: Int,
    val isCharging: Boolean
)

data class RealStorageInfo(
    val availableGb: Float,
    val totalGb: Float
)

data class RealRamInfo(
    val usedPercent: Int,
    val totalGb: Float,
    val availableGb: Float
)

class DeviceHardwareManager(private val context: Context) {

    private var currentRingtone: Ringtone? = null

    fun getBatteryInfo(): RealBatteryInfo {
        return try {
            val intentFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val batteryStatus = context.registerReceiver(null, intentFilter)
            val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            
            val batteryPct = if (level >= 0 && scale > 0) ((level / scale.toFloat()) * 100).toInt() else 85
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
            RealBatteryInfo(batteryPct, isCharging)
        } catch (e: Exception) {
            RealBatteryInfo(88, false)
        }
    }

    fun getStorageInfo(): RealStorageInfo {
        return try {
            val path = Environment.getDataDirectory()
            val stat = StatFs(path.path)
            val blockSize = stat.blockSizeLong
            val totalBlocks = stat.blockCountLong
            val availableBlocks = stat.availableBlocksLong

            val totalGb = (totalBlocks * blockSize) / (1024f * 1024f * 1024f)
            val availableGb = (availableBlocks * blockSize) / (1024f * 1024f * 1024f)

            RealStorageInfo(
                availableGb = String.format("%.1f", availableGb).toFloat(),
                totalGb = String.format("%.1f", totalGb).toFloat()
            )
        } catch (e: Exception) {
            RealStorageInfo(38.4f, 128.0f)
        }
    }

    fun getRamInfo(): RealRamInfo {
        return try {
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
            val memoryInfo = android.app.ActivityManager.MemoryInfo()
            activityManager.getMemoryInfo(memoryInfo)

            val totalGb = memoryInfo.totalMem / (1024f * 1024f * 1024f)
            val availGb = memoryInfo.availMem / (1024f * 1024f * 1024f)
            val usedGb = totalGb - availGb
            val usedPct = ((usedGb / totalGb) * 100).toInt()

            RealRamInfo(
                usedPercent = usedPct,
                totalGb = String.format("%.1f", totalGb).toFloat(),
                availableGb = String.format("%.1f", availGb).toFloat()
            )
        } catch (e: Exception) {
            RealRamInfo(45, 8.0f, 4.4f)
        }
    }

    fun toggleFlashlight(enable: Boolean): Boolean {
        return try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
                val characteristics = cameraManager.getCameraCharacteristics(id)
                characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            if (cameraId != null) {
                cameraManager.setTorchMode(cameraId, enable)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e("HardwareManager", "Error toggling flashlight: ${e.message}")
            false
        }
    }

    fun triggerVibration(durationMs: Long = 1000) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                val vibrator = vibratorManager.defaultVibrator
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(durationMs)
                }
            }
        } catch (e: Exception) {
            Log.e("HardwareManager", "Vibration error: ${e.message}")
        }
    }

    fun playAlarmSound(): Boolean {
        return try {
            if (currentRingtone?.isPlaying == true) {
                currentRingtone?.stop()
                currentRingtone = null
                false
            } else {
                val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                val ringtone = RingtoneManager.getRingtone(context, alarmUri)
                ringtone.audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                ringtone.play()
                currentRingtone = ringtone
                triggerVibration(2000)
                true
            }
        } catch (e: Exception) {
            Log.e("HardwareManager", "Alarm audio error: ${e.message}")
            false
        }
    }

    fun stopAlarmSound() {
        try {
            if (currentRingtone?.isPlaying == true) {
                currentRingtone?.stop()
            }
            currentRingtone = null
        } catch (e: Exception) {
            Log.e("HardwareManager", "Error stopping alarm: ${e.message}")
        }
    }

    fun setSystemVolume(volumePercent: Int) {
        try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val targetVol = ((volumePercent / 100f) * maxVol).toInt()
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, AudioManager.FLAG_SHOW_UI)
        } catch (e: Exception) {
            Log.e("HardwareManager", "Error setting volume: ${e.message}")
        }
    }

    fun getSystemVolumePercent(): Int {
        return try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            if (maxVol > 0) ((curVol / maxVol.toFloat()) * 100).toInt() else 70
        } catch (e: Exception) {
            70
        }
    }
}
