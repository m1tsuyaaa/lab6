package com.example.unscramble.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.unscramble.R

object Destinations {
    const val GAME = "game"
    const val FLOWS = "flows"
}

/**
 * Единая Activity + Navigation Compose. Нижняя панель переключает игровой экран
 * и демонстрационный экран потоков; состояние игры хранится в ViewModel экрана.
 */
@Composable
fun UnscrambleApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute == Destinations.GAME,
                    onClick = {
                        navController.navigate(Destinations.GAME) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Filled.PlayArrow, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_game)) }
                )
                NavigationBarItem(
                    selected = currentRoute == Destinations.FLOWS,
                    onClick = {
                        navController.navigate(Destinations.FLOWS) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Filled.Refresh, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_flows)) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Destinations.GAME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Destinations.GAME) {
                GameScreen()
            }
            composable(Destinations.FLOWS) {
                FlowDemoScreen()
            }
        }
    }
}
