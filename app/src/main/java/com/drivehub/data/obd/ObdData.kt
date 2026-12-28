package com.drivehub.data.obd

data class ObdLiveData(
    val speed: Int = 0,                  // km/h
    val rpm: Int = 0,
    val coolantTemp: Int = 0,            // °C
    val intakeTemp: Int = 0,             // °C
    val throttlePosition: Float = 0f,    // %
    val engineLoad: Float = 0f,          // %
    val batteryVoltage: Float = 0f,      // V
    val fuelLevel: Float = 0f,           // %
    // Novos sensores
    val maf: Float = 0f,                 // g/s
    val timingAdvance: Float = 0f,       // degrees
    val runtime: Int = 0,                // seconds
    val map: Int = 0,                    // kPa
    val shortFuelTrim: Float = 0f,       // %
    val ambientTemp: Int = 0,            // °C
    val isConnected: Boolean = false,
    val lastUpdate: Long = 0L
)

data class TroubleCode(
    val code: String,
    val description: String,
    val isPending: Boolean = false
)
