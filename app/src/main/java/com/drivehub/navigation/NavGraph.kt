package com.drivehub.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.drivehub.ui.dashboard.DashboardScreen
import com.drivehub.ui.diagnostics.DiagnosticsScreen
import com.drivehub.ui.maps.MapsScreen
import com.drivehub.ui.media.MediaScreen
import com.drivehub.ui.whatsapp.WhatsAppScreen
import com.drivehub.viewmodel.MainViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Speed)
    object Media : Screen("media", "Mídia", Icons.Default.MusicNote)
    object WhatsApp : Screen("whatsapp", "WhatsApp", Icons.Default.Message)
    object Diagnostics : Screen("diagnostics", "Diagnóstico", Icons.Default.Build)
    object Maps : Screen("maps", "Mapas", Icons.Default.Map)
}

val bottomNavItems = listOf(
    Screen.Dashboard,
    Screen.Media,
    Screen.WhatsApp,
    Screen.Diagnostics,
    Screen.Maps
)

@Composable
fun DriveHubNavGraph(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToWhatsApp = {
                        navController.navigate(Screen.WhatsApp.route)
                    }
                )
            }
            composable(Screen.Media.route) {
                MediaScreen(viewModel = viewModel)
            }
            composable(Screen.WhatsApp.route) {
                WhatsAppScreen(viewModel = viewModel)
            }
            composable(Screen.Diagnostics.route) {
                DiagnosticsScreen(viewModel = viewModel)
            }
            composable(Screen.Maps.route) {
                MapsScreen()
            }
        }
    }
}
