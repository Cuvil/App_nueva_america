package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.CommandLogEntity
import com.example.data.db.DeviceEntity
import com.example.data.repository.DeviceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DeviceControlViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DeviceRepository(application)

    val devices: StateFlow<List<DeviceEntity>> = repository.allDevices
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val logs: StateFlow<List<CommandLogEntity>> = repository.allLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedDeviceId = MutableStateFlow<String?>("DEV_TAB_01")
    val selectedDeviceId: StateFlow<String?> = _selectedDeviceId.asStateFlow()

    private val _selectedDevice = MutableStateFlow<DeviceEntity?>(null)
    val selectedDevice: StateFlow<DeviceEntity?> = _selectedDevice.asStateFlow()

    private val _currentTab = MutableStateFlow(0) // 0: Devices, 1: Local Device, 2: Pair, 3: Logs
    val currentTab: StateFlow<Int> = _currentTab.asStateFlow()

    private val _userFeedbackMessage = MutableStateFlow<String?>(null)
    val userFeedbackMessage: StateFlow<String?> = _userFeedbackMessage.asStateFlow()

    private val _isAlarmActive = MutableStateFlow(false)
    val isAlarmActive: StateFlow<Boolean> = _isAlarmActive.asStateFlow()

    private val _isLocalFlashlightOn = MutableStateFlow(false)
    val isLocalFlashlightOn: StateFlow<Boolean> = _isLocalFlashlightOn.asStateFlow()

    private val _localVolumePercent = MutableStateFlow(70)
    val localVolumePercent: StateFlow<Int> = _localVolumePercent.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initializeSeedData()
            _localVolumePercent.value = repository.hardwareManager.getSystemVolumePercent()
        }

        viewModelScope.launch {
            devices.collect { deviceList ->
                if (deviceList.isNotEmpty()) {
                    val targetId = _selectedDeviceId.value
                    val match = deviceList.firstOrNull { it.id == targetId }
                        ?: deviceList.firstOrNull { !it.isCurrentDevice }
                        ?: deviceList.first()
                    _selectedDevice.value = match
                }
            }
        }
    }

    fun selectTab(tabIndex: Int) {
        _currentTab.value = tabIndex
    }

    fun selectDevice(device: DeviceEntity) {
        _selectedDeviceId.value = device.id
        _selectedDevice.value = device
    }

    fun executeCommand(targetDevice: DeviceEntity?, commandType: String, paramVal: String = "") {
        val dev = targetDevice ?: _selectedDevice.value ?: return
        viewModelScope.launch {
            val log = repository.executeRemoteCommand(dev, commandType, paramVal)
            if (commandType == "RING_ALARM") {
                _isAlarmActive.value = true
            } else if (commandType == "STOP_ALARM") {
                _isAlarmActive.value = false
            }
            showFeedback("${log.commandTitle}: ${log.details}")
        }
    }

    fun toggleLocalFlashlight() {
        val nextState = !_isLocalFlashlightOn.value
        _isLocalFlashlightOn.value = nextState
        repository.hardwareManager.toggleFlashlight(nextState)
        viewModelScope.launch {
            val current = devices.value.firstOrNull { it.isCurrentDevice }
            if (current != null) {
                repository.executeRemoteCommand(current, "FLASHLIGHT_TOGGLE")
            }
        }
        showFeedback(if (nextState) "Linterna local encendida" else "Linterna local apagada")
    }

    fun setLocalVolume(percent: Int) {
        _localVolumePercent.value = percent
        repository.hardwareManager.setSystemVolume(percent)
        viewModelScope.launch {
            val current = devices.value.firstOrNull { it.isCurrentDevice }
            if (current != null) {
                repository.executeRemoteCommand(current, "VOLUME_SET", percent.toString())
            }
        }
    }

    fun toggleLocalAlarm() {
        val ringing = repository.hardwareManager.playAlarmSound()
        _isAlarmActive.value = ringing
        showFeedback(if (ringing) "Alarma activada en este dispositivo" else "Alarma silenciada")
    }

    fun pairNewDevice(deviceName: String, model: String, deviceType: String, code: String) {
        viewModelScope.launch {
            val newDevice = repository.addPairDevice(deviceName, model, deviceType, code)
            selectDevice(newDevice)
            selectTab(0)
            showFeedback("¡Dispositivo '${newDevice.name}' vinculado con éxito!")
        }
    }

    fun deleteDevice(deviceId: String) {
        viewModelScope.launch {
            repository.deleteDevice(deviceId)
            showFeedback("Dispositivo eliminado de la lista")
        }
    }

    fun clearAllLogs() {
        viewModelScope.launch {
            repository.clearLogs()
            showFeedback("Historial de comandos limpiado")
        }
    }

    fun showFeedback(msg: String) {
        _userFeedbackMessage.value = msg
    }

    fun clearFeedback() {
        _userFeedbackMessage.value = null
    }

    fun refreshLocalDeviceStats() {
        viewModelScope.launch {
            repository.initializeSeedData()
            _localVolumePercent.value = repository.hardwareManager.getSystemVolumePercent()
            showFeedback("Métricas del dispositivo local actualizadas")
        }
    }
}
