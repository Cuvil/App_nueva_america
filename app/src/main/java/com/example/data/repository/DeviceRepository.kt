package com.example.data.repository

import android.content.Context
import android.os.Build
import com.example.data.db.AppDatabase
import com.example.data.db.CommandLogEntity
import com.example.data.db.DeviceEntity
import com.example.data.hardware.DeviceHardwareManager
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class DeviceRepository(context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val deviceDao = db.deviceDao()
    private val commandLogDao = db.commandLogDao()
    val hardwareManager = DeviceHardwareManager(context)

    val allDevices: Flow<List<DeviceEntity>> = deviceDao.getAllDevices()
    val allLogs: Flow<List<CommandLogEntity>> = commandLogDao.getAllLogs()

    fun getDeviceById(id: String): Flow<DeviceEntity?> = deviceDao.getDeviceById(id)
    fun getLogsForDevice(deviceId: String): Flow<List<CommandLogEntity>> = commandLogDao.getLogsForDevice(deviceId)

    suspend fun initializeSeedData() {
        // Sync local device status
        val realBattery = hardwareManager.getBatteryInfo()
        val realStorage = hardwareManager.getStorageInfo()
        val realRam = hardwareManager.getRamInfo()
        val realVol = hardwareManager.getSystemVolumePercent()

        val currentDevice = DeviceEntity(
            id = "THIS_DEVICE",
            name = "Este Dispositivo (${Build.MODEL})",
            model = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
            deviceType = if (Build.MODEL.lowercase().contains("tablet")) "TABLET" else "PHONE",
            isCurrentDevice = true,
            isOnline = true,
            batteryLevel = realBattery.levelPercent,
            isCharging = realBattery.isCharging,
            storageAvailableGb = realStorage.availableGb,
            totalStorageGb = realStorage.totalGb,
            ramUsedPercent = realRam.usedPercent,
            volumePercent = realVol,
            ipAddress = "192.168.1.45",
            wifiSsid = "MiRed_Casa_5G",
            locationAddress = "Oficina Principal - Lima, Perú",
            locationLat = -12.046374,
            locationLng = -77.042793,
            pairingCode = "948123"
        )
        deviceDao.insertOrUpdateDevice(currentDevice)

        // Seed companion target devices if database doesn't have remote devices
        val existingRemote = deviceDao.getCurrentDevice()
        val seedList = listOf(
            DeviceEntity(
                id = "DEV_TAB_01",
                name = "Tablet Salón",
                model = "Xiaomi Pad 6 Pro",
                deviceType = "TABLET",
                isCurrentDevice = false,
                isOnline = true,
                batteryLevel = 78,
                isCharging = false,
                storageAvailableGb = 84.2f,
                totalStorageGb = 256.0f,
                ramUsedPercent = 42,
                screenOn = true,
                flashlightOn = false,
                volumePercent = 65,
                ipAddress = "192.168.1.102",
                wifiSsid = "MiRed_Casa_5G",
                locationAddress = "Sala de Estar (Piso 1)",
                locationLat = -12.048200,
                locationLng = -77.043500,
                pairingCode = "381029"
            ),
            DeviceEntity(
                id = "DEV_PHONE_02",
                name = "Celular Secundario",
                model = "Samsung Galaxy S22",
                deviceType = "PHONE",
                isCurrentDevice = false,
                isOnline = true,
                batteryLevel = 92,
                isCharging = true,
                storageAvailableGb = 45.0f,
                totalStorageGb = 128.0f,
                ramUsedPercent = 55,
                screenOn = false,
                flashlightOn = false,
                volumePercent = 80,
                ipAddress = "192.168.1.115",
                wifiSsid = "MiRed_Casa_5G",
                locationAddress = "Habitación Principal",
                locationLat = -12.045100,
                locationLng = -77.041200,
                pairingCode = "729401"
            ),
            DeviceEntity(
                id = "DEV_TV_03",
                name = "Android TV Box",
                model = "Chromecast con Google TV",
                deviceType = "TV",
                isCurrentDevice = false,
                isOnline = false,
                batteryLevel = 100,
                isCharging = true,
                storageAvailableGb = 12.8f,
                totalStorageGb = 32.0f,
                ramUsedPercent = 68,
                screenOn = false,
                flashlightOn = false,
                volumePercent = 40,
                ipAddress = "192.168.1.150",
                wifiSsid = "MiRed_Casa_5G",
                locationAddress = "Centro de Entretenimiento",
                locationLat = -12.046374,
                locationLng = -77.042793,
                pairingCode = "105938"
            )
        )
        for (dev in seedList) {
            deviceDao.insertOrUpdateDevice(dev)
        }
    }

    suspend fun addPairDevice(name: String, model: String, deviceType: String, pairingCode: String): DeviceEntity {
        val newDev = DeviceEntity(
            id = "DEV_${UUID.randomUUID().toString().take(8).uppercase()}",
            name = name.ifBlank { "Nuevo Dispositivo" },
            model = model.ifBlank { "Android Device" },
            deviceType = deviceType,
            isCurrentDevice = false,
            isOnline = true,
            batteryLevel = (60..99).random(),
            isCharging = false,
            storageAvailableGb = 64.0f,
            totalStorageGb = 128.0f,
            ramUsedPercent = (30..70).random(),
            ipAddress = "192.168.1.${(100..250).random()}",
            wifiSsid = "Red_Emparejada",
            locationAddress = "Ubicación Vinculada",
            pairingCode = pairingCode.ifBlank { "123456" }
        )
        deviceDao.insertOrUpdateDevice(newDev)

        commandLogDao.insertLog(
            CommandLogEntity(
                deviceId = newDev.id,
                deviceName = newDev.name,
                commandType = "PAIR_DEVICE",
                commandTitle = "Dispositivo Vinculado",
                details = "Código $pairingCode aceptado correctamente",
                status = "SUCCESS"
            )
        )
        return newDev
    }

    suspend fun updateDevice(device: DeviceEntity) {
        deviceDao.updateDevice(device)
    }

    suspend fun deleteDevice(deviceId: String) {
        deviceDao.deleteDevice(deviceId)
    }

    suspend fun executeRemoteCommand(
        targetDevice: DeviceEntity,
        commandType: String,
        paramVal: String = ""
    ): CommandLogEntity {
        var updatedDevice = targetDevice

        var title = ""
        var detailStr = ""

        when (commandType) {
            "RING_ALARM" -> {
                title = "Alarma Sonora / Buscar Dispositivo"
                detailStr = "Siren alert triggered on remote screen"
                if (targetDevice.isCurrentDevice) {
                    hardwareManager.playAlarmSound()
                } else {
                    hardwareManager.triggerVibration(1000)
                }
            }
            "STOP_ALARM" -> {
                title = "Detener Alarma"
                detailStr = "Alarm silenced"
                if (targetDevice.isCurrentDevice) {
                    hardwareManager.stopAlarmSound()
                }
            }
            "FLASHLIGHT_TOGGLE" -> {
                val newState = !targetDevice.flashlightOn
                title = if (newState) "Encender Linterna" else "Apagar Linterna"
                detailStr = "State changed to ${if (newState) "ON" else "OFF"}"
                updatedDevice = targetDevice.copy(flashlightOn = newState)
                if (targetDevice.isCurrentDevice) {
                    hardwareManager.toggleFlashlight(newState)
                }
            }
            "VOLUME_SET" -> {
                val volPct = paramVal.toIntOrNull() ?: 50
                title = "Ajustar Volumen Remoto"
                detailStr = "Volume set to $volPct%"
                updatedDevice = targetDevice.copy(volumePercent = volPct)
                if (targetDevice.isCurrentDevice) {
                    hardwareManager.setSystemVolume(volPct)
                }
            }
            "SEND_NOTIFICATION" -> {
                title = "Mensaje Emergente Remoto"
                detailStr = "Notificación enviada: \"${paramVal.ifBlank { "¡Hola desde tu celular principal!" }}\""
                if (targetDevice.isCurrentDevice) {
                    hardwareManager.triggerVibration(300)
                }
            }
            "CAMERA_SNAP" -> {
                title = "Captura Remota de Cámara"
                detailStr = "Image request captured from remote device sensor"
            }
            "LOCK_SCREEN" -> {
                val newLock = !targetDevice.screenOn
                title = if (newLock) "Encender Pantalla" else "Bloquear Pantalla"
                detailStr = "Screen lock command dispatched"
                updatedDevice = targetDevice.copy(screenOn = newLock)
            }
            "LOCATE" -> {
                title = "Ubicación GPS Actualizada"
                detailStr = "Coordenadas: Lat ${targetDevice.locationLat}, Lng ${targetDevice.locationLng}"
                updatedDevice = targetDevice.copy(lastSyncTimestamp = System.currentTimeMillis())
            }
            "OPTIMIZE_STORAGE" -> {
                title = "Limpieza Remota de Caché"
                val freed = (0.5f..1.8f).random()
                val newAvail = (targetDevice.storageAvailableGb + freed).coerceAtMost(targetDevice.totalStorageGb)
                detailStr = "Se liberaron ${String.format("%.1f", freed)} GB de memoria"
                updatedDevice = targetDevice.copy(storageAvailableGb = newAvail)
            }
            else -> {
                title = "Comando Personalizado: $commandType"
                detailStr = "Ejecutado con parámetro: $paramVal"
            }
        }

        deviceDao.insertOrUpdateDevice(updatedDevice)

        val log = CommandLogEntity(
            deviceId = targetDevice.id,
            deviceName = targetDevice.name,
            commandType = commandType,
            commandTitle = title,
            details = detailStr,
            timestamp = System.currentTimeMillis(),
            status = "SUCCESS",
            isIncoming = targetDevice.isCurrentDevice
        )
        commandLogDao.insertLog(log)
        return log
    }

    suspend fun clearLogs() {
        commandLogDao.clearLogs()
    }
}
