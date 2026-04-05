package com.uolimzhanov.takeyourpill

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.uolimzhanov.takeyourpill.core.presentation.LocalSnackbarHostState
import com.uolimzhanov.takeyourpill.navigation.AppNavHost
import com.uolimzhanov.takeyourpill.navigation.MedicineCabinetGraph
import com.uolimzhanov.takeyourpill.navigation.MedicineCabinetRoute
import com.uolimzhanov.takeyourpill.navigation.PharmacyGraph
import com.uolimzhanov.takeyourpill.navigation.PharmacyListRoute
import com.uolimzhanov.takeyourpill.navigation.ScheduleGraph
import com.uolimzhanov.takeyourpill.navigation.ScheduleRoute
import com.uolimzhanov.takeyourpill.theme.AppTheme

@Composable
fun App(
    onThemeChanged: @Composable (isDark: Boolean) -> Unit = {}
) = AppTheme(onThemeChanged) {
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = currentDestination?.let { dest ->
        dest.hasRoute(ScheduleRoute::class) ||
            dest.hasRoute(MedicineCabinetRoute::class) ||
            dest.hasRoute(PharmacyListRoute::class)
    } ?: false

    CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                AnimatedVisibility(
                    visible = showBottomBar,
                    enter = slideInVertically { it },
                    exit = slideOutVertically { it }
                ) {
                    AppBottomNavBar(navController)
                }
            }
        ) { innerPadding ->
            AppNavHost(
                navController = navController,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}

@Composable
private fun AppBottomNavBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar {
        NavigationBarItem(
            selected = currentDestination?.hierarchy?.any { it.hasRoute(ScheduleGraph::class) } == true,
            onClick = {
                navController.navigate(ScheduleGraph) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
            label = { Text("Расписание") }
        )
        NavigationBarItem(
            selected = currentDestination?.hierarchy?.any { it.hasRoute(MedicineCabinetGraph::class) } == true,
            onClick = {
                navController.navigate(MedicineCabinetGraph) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            icon = { Icon(Icons.Default.Favorite, contentDescription = null) },
            label = { Text("Аптечка") }
        )
        NavigationBarItem(
            selected = currentDestination?.hierarchy?.any { it.hasRoute(PharmacyGraph::class) } == true,
            onClick = {
                navController.navigate(PharmacyGraph) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            icon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
            label = { Text("Аптеки") }
        )
    }
}
