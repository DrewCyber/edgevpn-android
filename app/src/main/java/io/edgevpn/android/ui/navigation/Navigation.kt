package io.edgevpn.android.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.edgevpn.android.R
import io.edgevpn.android.ui.screens.*

sealed class Screen(val route: String, val title: Int, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Dashboard : Screen("dashboard", R.string.nav_dashboard, Icons.Filled.Dashboard)
    object Services : Screen("services", R.string.nav_services, Icons.Filled.Dns)
    object Config : Screen("config", R.string.nav_config, Icons.Filled.Settings)
    object Settings : Screen("settings", R.string.nav_settings, Icons.Filled.SettingsApplications)
}

object AdvancedSettings {
    const val route = "advanced_settings"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EdgeVPNApp() {
    val navController = rememberNavController()
    val screens = listOf(
        Screen.Dashboard,
        Screen.Services,
        Screen.Config,
        Screen.Settings
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EdgeVPN") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                
                screens.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(stringResource(screen.title)) },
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
                DashboardScreen()
            }
            composable(Screen.Services.route) {
                ServicesScreen()
            }
            composable(Screen.Config.route) {
                ConfigurationScreen(
                    onNavigateToAdvanced = { navController.navigate(AdvancedSettings.route) }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen()
            }
            composable(AdvancedSettings.route) {
                AdvancedSettingsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
