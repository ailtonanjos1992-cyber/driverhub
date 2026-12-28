package com.drivehub.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Cores otimizadas para uso noturno no carro
private val DriveHubDarkColors = darkColorScheme(
    primary = Color(0xFF00E5FF),          // Ciano neon
    onPrimary = Color(0xFF00363A),
    primaryContainer = Color(0xFF004F56),
    onPrimaryContainer = Color(0xFF90F1FF),
    secondary = Color(0xFF4CAF50),        // Verde status
    onSecondary = Color(0xFF003910),
    tertiary = Color(0xFFFF9800),         // Laranja alerta
    background = Color(0xFF0A0E14),       // Quase preto
    onBackground = Color(0xFFE6E8EB),
    surface = Color(0xFF141A22),
    onSurface = Color(0xFFE6E8EB),
    surfaceVariant = Color(0xFF1E2630),
    onSurfaceVariant = Color(0xFFB0B8C1),
    error = Color(0xFFFF5252),
    onError = Color(0xFF690005)
)

@Composable
fun DriveHubTheme(
    darkTheme: Boolean = true, // Sempre dark no carro
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DriveHubDarkColors,
        content = content
    )
}
