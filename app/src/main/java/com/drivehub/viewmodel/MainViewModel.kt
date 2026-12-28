package com.drivehub.viewmodel

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drivehub.data.obd.ObdLiveData
import com.drivehub.data.obd.ObdManager
import com.drivehub.data.obd.TroubleCode
import com.drivehub.data.whatsapp.WhatsAppMessage
import com.drivehub.data.whatsapp.WhatsAppNotificationListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val obdManager = ObdManager()

    val obdData: StateFlow<ObdLiveData> = obdManager.liveData
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ObdLiveData())

    val troubleCodes: StateFlow<List<TroubleCode>> = obdManager.troubleCodes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latestWhatsApp: StateFlow<WhatsAppMessage?> = WhatsAppNotificationListener.latestMessage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val whatsAppHistory: StateFlow<List<WhatsAppMessage>> = WhatsAppNotificationListener.messageHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isConnecting = MutableStateFlow(false)
    val isConnecting: StateFlow<Boolean> = _isConnecting.asStateFlow()

    private val _connectionError = MutableStateFlow<String?>(null)
    val connectionError: StateFlow<String?> = _connectionError.asStateFlow()

    private val _pairedDevices = MutableStateFlow<List<BluetoothDevice>>(emptyList())
    val pairedDevices: StateFlow<List<BluetoothDevice>> = _pairedDevices.asStateFlow()

    fun loadPairedDevices(context: Context) {
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        val adapter = bluetoothManager.adapter
        if (adapter != null && adapter.isEnabled) {
            _pairedDevices.value = adapter.bondedDevices.toList()
        }
    }

    fun connectToDevice(device: BluetoothDevice) {
        viewModelScope.launch {
            _isConnecting.value = true
            _connectionError.value = null
            val success = obdManager.connect(device)
            _isConnecting.value = false
            if (!success) {
                _connectionError.value = "Falha ao conectar com o adaptador OBD2"
            }
        }
    }

    fun disconnectObd() {
        obdManager.disconnect()
    }

    fun readTroubleCodes() {
        viewModelScope.launch {
            obdManager.readTroubleCodes()
        }
    }

    fun clearTroubleCodes() {
        viewModelScope.launch {
            obdManager.clearTroubleCodes()
        }
    }

    fun toggleTts(enabled: Boolean) {
        WhatsAppNotificationListener.isTtsEnabled = enabled
    }

    override fun onCleared() {
        super.onCleared()
        obdManager.disconnect()
    }
}
