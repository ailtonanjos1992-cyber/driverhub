package com.drivehub.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.Message
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivehub.ui.components.BluetoothConnectDialog
import com.drivehub.ui.components.CircularGauge
import com.drivehub.ui.components.DataCard
import com.drivehub.viewmodel.MainViewModel

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToWhatsApp: () -> Unit
) {
    val obd by viewModel.obdData.collectAsState()
    val latestMsg by viewModel.latestWhatsApp.collectAsState()
    val pairedDevices by viewModel.pairedDevices.collectAsState()
    val isConnecting by viewModel.isConnecting.collectAsState()
    var showBluetoothDialog by remember { mutableStateOf(false) }

    if (showBluetoothDialog) {
        BluetoothConnectDialog(
            devices = pairedDevices,
            isConnecting = isConnecting,
            onDeviceSelected = { device ->
                viewModel.connectToDevice(device)
                showBluetoothDialog = false
            },
            onDismiss = { showBluetoothDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("DriveHub", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (obd.isConnected) Icons.Default.BluetoothConnected else Icons.Default.BluetoothDisabled,
                    contentDescription = null,
                    tint = if (obd.isConnected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (obd.isConnected) "OBD2 Conectado" else "OBD2 Desconectado",
                    color = if (obd.isConnected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.width(12.dp))
                if (obd.isConnected) {
                    TextButton(onClick = { viewModel.disconnectObd() }) { Text("Desconectar") }
                } else {
                    Button(onClick = { showBluetoothDialog = true }) {
                        Icon(Icons.Default.Bluetooth, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Conectar")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            CircularGauge(value = obd.speed.toFloat(), maxValue = 220f, label = "Velocidade", unit = "km/h", size = 170.dp, progressColor = MaterialTheme.colorScheme.primary)
            CircularGauge(value = obd.rpm.toFloat(), maxValue = 8000f, label = "RPM", unit = "rpm", size = 170.dp, progressColor = MaterialTheme.colorScheme.tertiary)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DataCard(title = "Temp. Motor", value = "${obd.coolantTemp}", unit = "°C", modifier = Modifier.weight(1f))
            DataCard(title = "Carga", value = "%.0f".format(obd.engineLoad), unit = "%", modifier = Modifier.weight(1f))
            DataCard(title = "Bateria", value = "%.1f".format(obd.batteryVoltage), unit = "V", modifier = Modifier.weight(1f))
            DataCard(title = "Combustível", value = "%.0f".format(obd.fuelLevel), unit = "%", modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DataCard(title = "MAF", value = "%.1f".format(obd.maf), unit = "g/s", modifier = Modifier.weight(1f))
            DataCard(title = "MAP", value = "${obd.map}", unit = "kPa", modifier = Modifier.weight(1f))
            DataCard(title = "Temp. Ar", value = "${obd.intakeTemp}", unit = "°C", modifier = Modifier.weight(1f))
            DataCard(title = "Ambiente", value = "${obd.ambientTemp}", unit = "°C", modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DataCard(title = "Acelerador", value = "%.0f".format(obd.throttlePosition), unit = "%", modifier = Modifier.weight(1f))
            DataCard(title = "Avanço", value = "%.1f".format(obd.timingAdvance), unit = "°", modifier = Modifier.weight(1f))
            DataCard(title = "Fuel Trim", value = "%.1f".format(obd.shortFuelTrim), unit = "%", modifier = Modifier.weight(1f))
            DataCard(title = "Tempo Ligado", value = "${obd.runtime / 60}", unit = "min", modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (latestMsg != null) {
            Card(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                onClick = onNavigateToWhatsApp
            ) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Message, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(latestMsg!!.sender, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(latestMsg!!.message, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Message, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Nenhuma mensagem recente do WhatsApp", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
