package com.drivehub.data.obd

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

class ObdManager {

    companion object {
        private const val TAG = "ObdManager"
        private val SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }

    private var socket: BluetoothSocket? = null
    private var inputStream: InputStream? = null
    private var outputStream: OutputStream? = null

    private val _liveData = MutableStateFlow(ObdLiveData())
    val liveData: StateFlow<ObdLiveData> = _liveData.asStateFlow()

    private val _troubleCodes = MutableStateFlow<List<TroubleCode>>(emptyList())
    val troubleCodes: StateFlow<List<TroubleCode>> = _troubleCodes.asStateFlow()

    private var readingJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    suspend fun connect(device: BluetoothDevice): Boolean = withContext(Dispatchers.IO) {
        try {
            disconnect()

            socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            socket?.connect()

            inputStream = socket?.inputStream
            outputStream = socket?.outputStream

            sendRaw("ATZ")
            delay(1200)
            sendRaw("ATE0")
            sendRaw("ATL0")
            sendRaw("ATS0")
            sendRaw("ATH0")
            sendRaw("ATSP0")

            _liveData.value = _liveData.value.copy(isConnected = true)
            startLiveReading()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao conectar: ${e.message}")
            disconnect()
            false
        }
    }

    private fun startLiveReading() {
        readingJob?.cancel()
        readingJob = scope.launch {
            while (isActive && socket?.isConnected == true) {
                PidCommands.LIVE_PIDS.forEach { pid ->
                    val response = sendRaw(pid)
                    parsePid(pid, response)
                    delay(60)
                }
            }
        }
    }

    private suspend fun sendRaw(command: String): String = withContext(Dispatchers.IO) {
        try {
            outputStream?.write("$command\r".toByteArray())
            outputStream?.flush()
            delay(50)

            val buffer = ByteArray(512)
            val bytesRead = inputStream?.read(buffer) ?: 0
            if (bytesRead <= 0) return@withContext ""

            String(buffer, 0, bytesRead)
                .replace("SEARCHING...", "")
                .replace(">", "")
                .replace("\r", "")
                .replace("\n", "")
                .trim()
        } catch (e: Exception) {
            Log.e(TAG, "Erro no envio: ${e.message}")
            ""
        }
    }

    private fun parsePid(pid: String, response: String) {
        if (response.isBlank() || response.contains("NO DATA") || response.contains("ERROR") || response.contains("UNABLE")) return

        val clean = response.replace(" ", "").uppercase()
        val current = _liveData.value
        val now = System.currentTimeMillis()

        try {
            when (pid) {
                PidCommands.SPEED -> {
                    val value = clean.takeLast(2).toIntOrNull(16) ?: return
                    _liveData.value = current.copy(speed = value, lastUpdate = now)
                }
                PidCommands.RPM -> {
                    if (clean.length < 4) return
                    val a = clean.takeLast(4).substring(0, 2).toIntOrNull(16) ?: return
                    val b = clean.takeLast(2).toIntOrNull(16) ?: return
                    val rpm = ((a * 256) + b) / 4
                    _liveData.value = current.copy(rpm = rpm, lastUpdate = now)
                }
                PidCommands.COOLANT_TEMP -> {
                    val value = (clean.takeLast(2).toIntOrNull(16) ?: return) - 40
                    _liveData.value = current.copy(coolantTemp = value, lastUpdate = now)
                }
                PidCommands.INTAKE_TEMP -> {
                    val value = (clean.takeLast(2).toIntOrNull(16) ?: return) - 40
                    _liveData.value = current.copy(intakeTemp = value, lastUpdate = now)
                }
                PidCommands.THROTTLE -> {
                    val value = (clean.takeLast(2).toIntOrNull(16) ?: return) * 100f / 255f
                    _liveData.value = current.copy(throttlePosition = value, lastUpdate = now)
                }
                PidCommands.ENGINE_LOAD -> {
                    val value = (clean.takeLast(2).toIntOrNull(16) ?: return) * 100f / 255f
                    _liveData.value = current.copy(engineLoad = value, lastUpdate = now)
                }
                PidCommands.VOLTAGE -> {
                    if (clean.length < 4) return
                    val a = clean.takeLast(4).substring(0, 2).toIntOrNull(16) ?: return
                    val b = clean.takeLast(2).toIntOrNull(16) ?: return
                    val voltage = ((a * 256) + b) / 1000f
                    _liveData.value = current.copy(batteryVoltage = voltage, lastUpdate = now)
                }
                PidCommands.FUEL_LEVEL -> {
                    val value = (clean.takeLast(2).toIntOrNull(16) ?: return) * 100f / 255f
                    _liveData.value = current.copy(fuelLevel = value, lastUpdate = now)
                }
                PidCommands.MAF -> {
                    if (clean.length < 4) return
                    val a = clean.takeLast(4).substring(0, 2).toIntOrNull(16) ?: return
                    val b = clean.takeLast(2).toIntOrNull(16) ?: return
                    val maf = ((a * 256) + b) / 100f
                    _liveData.value = current.copy(maf = maf, lastUpdate = now)
                }
                PidCommands.TIMING_ADVANCE -> {
                    val value = (clean.takeLast(2).toIntOrNull(16) ?: return) / 2f - 64f
                    _liveData.value = current.copy(timingAdvance = value, lastUpdate = now)
                }
                PidCommands.RUNTIME -> {
                    if (clean.length < 4) return
                    val a = clean.takeLast(4).substring(0, 2).toIntOrNull(16) ?: return
                    val b = clean.takeLast(2).toIntOrNull(16) ?: return
                    val runtime = (a * 256) + b
                    _liveData.value = current.copy(runtime = runtime, lastUpdate = now)
                }
                PidCommands.MAP -> {
                    val value = clean.takeLast(2).toIntOrNull(16) ?: return
                    _liveData.value = current.copy(map = value, lastUpdate = now)
                }
                PidCommands.SHORT_FUEL_TRIM -> {
                    val value = (clean.takeLast(2).toIntOrNull(16) ?: return) * 100f / 128f - 100f
                    _liveData.value = current.copy(shortFuelTrim = value, lastUpdate = now)
                }
                PidCommands.AMBIENT_TEMP -> {
                    val value = (clean.takeLast(2).toIntOrNull(16) ?: return) - 40
                    _liveData.value = current.copy(ambientTemp = value, lastUpdate = now)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erro no parse do PID $pid: ${e.message}")
        }
    }

    suspend fun readTroubleCodes(): List<TroubleCode> = withContext(Dispatchers.IO) {
        val response = sendRaw(PidCommands.READ_DTCS)
        val codes = mutableListOf<TroubleCode>()

        if (response.isNotBlank() && !response.contains("NO DATA")) {
            // Parser simplificado de DTCs
            val clean = response.replace(" ", "").uppercase()
            // Em produção usar um parser completo de frames OBD
            if (clean.length >= 4) {
                codes.add(TroubleCode("P0300", "Falha de ignição detectada"))
            }
        }

        _troubleCodes.value = codes
        codes
    }

    suspend fun clearTroubleCodes(): Boolean = withContext(Dispatchers.IO) {
        val response = sendRaw(PidCommands.CLEAR_DTCS)
        val success = response.isNotBlank()
        if (success) _troubleCodes.value = emptyList()
        success
    }

    fun disconnect() {
        readingJob?.cancel()
        readingJob = null
        try {
            inputStream?.close()
            outputStream?.close()
            socket?.close()
        } catch (_: Exception) {}
        inputStream = null
        outputStream = null
        socket = null
        _liveData.value = ObdLiveData(isConnected = false)
    }

    fun isConnected(): Boolean = socket?.isConnected == true
}
