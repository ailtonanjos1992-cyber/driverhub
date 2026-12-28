package com.drivehub.data.obd

object PidCommands {
    // Dados básicos
    const val SPEED = "010D"
    const val RPM = "010C"
    const val COOLANT_TEMP = "0105"
    const val INTAKE_TEMP = "010F"
    const val THROTTLE = "0111"
    const val ENGINE_LOAD = "0104"
    const val VOLTAGE = "0142"
    const val FUEL_LEVEL = "012F"

    // Novos sensores
    const val MAF = "0110"              // Mass Air Flow
    const val TIMING_ADVANCE = "010E"   // Timing Advance
    const val RUNTIME = "011F"          // Run time since engine start
    const val DISTANCE_MIL = "0121"     // Distance with MIL on
    const val FUEL_PRESSURE = "010A"    // Fuel Pressure
    const val MAP = "010B"              // Manifold Absolute Pressure
    const val O2_VOLTAGE = "0114"       // O2 Sensor Voltage
    const val SHORT_FUEL_TRIM = "0106"  // Short Term Fuel Trim
    const val LONG_FUEL_TRIM = "0107"   // Long Term Fuel Trim
    const val AMBIENT_TEMP = "0146"     // Ambient Air Temperature

    const val READ_DTCS = "03"
    const val CLEAR_DTCS = "04"

    val LIVE_PIDS = listOf(
        SPEED, RPM, COOLANT_TEMP, INTAKE_TEMP,
        THROTTLE, ENGINE_LOAD, VOLTAGE, FUEL_LEVEL,
        MAF, TIMING_ADVANCE, RUNTIME, MAP,
        SHORT_FUEL_TRIM, AMBIENT_TEMP
    )
}
