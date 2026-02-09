package io.github.drewcyber.edgevpn.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.drewcyber.edgevpn.R
import io.github.drewcyber.edgevpn.ui.screens.*

sealed class Screen(val route: String, val title: Int, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Network : Screen("network", R.string.nav_network, Icons.Filled.AccountCircle)
    object Logs : Screen("logs", R.string.nav_logs, Icons.Filled.Article)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EdgeVPNApp() {
    val navController = rememberNavController()
    
    val screens = listOf(
        Screen.Network,
        Screen.Logs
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
                        },
                        modifier = Modifier.testTag("nav_${screen.route}")
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Network.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Network.route) {
                ConfigurationScreen()
            }
            composable(Screen.Logs.route) {
                LogsScreen()
            }
        }
    }
}
