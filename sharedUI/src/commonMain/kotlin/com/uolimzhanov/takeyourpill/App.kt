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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import com.uolimzhanov.takeyourpill.core.presentation.LocalSnackbarHostState
import com.uolimzhanov.takeyourpill.navigation.AppNavigationState
import com.uolimzhanov.takeyourpill.navigation.MainNavDisplay
import com.uolimzhanov.takeyourpill.navigation.MedicineCabinetRoute
import com.uolimzhanov.takeyourpill.navigation.NotificationNavDisplay
import com.uolimzhanov.takeyourpill.navigation.PharmacyListRoute
import com.uolimzhanov.takeyourpill.navigation.ScheduleRoute
import com.uolimzhanov.takeyourpill.navigation.TAB_ROOTS
import com.uolimzhanov.takeyourpill.navigation.parseDeepLink
import com.uolimzhanov.takeyourpill.navigation.rememberAppNavigationState
import com.uolimzhanov.takeyourpill.theme.AppTheme

@Composable
fun App(
    // Android-only: pass intent for deep link parsing; null on iOS.
    deepLinkIntent: Any? = null,
    onThemeChanged: @Composable (isDark: Boolean) -> Unit = {}
) = AppTheme(onThemeChanged) {
    val snackbarHostState = remember { SnackbarHostState() }

    // Parse deep link from Android Intent (expect-actual pattern)
    val startingDeepLink: NavKey? = remember(deepLinkIntent) {
        parseDeepLink(deepLinkIntent)
    }

    val navState = rememberAppNavigationState(startingDeepLink = startingDeepLink)

    CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {

        // Notification screen overlays the entire app
        if (navState.notificationStack.isNotEmpty()) {
            NotificationNavDisplay(
                navState = navState,
                modifier = Modifier.fillMaxSize()
            )
            return@CompositionLocalProvider
        }

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                AnimatedVisibility(
                    visible = navState.showBottomBar,
                    enter = slideInVertically { it },
                    exit = slideOutVertically { it }
                ) {
                    AppBottomNavBar(navState)
                }
            }
        ) { innerPadding ->
            MainNavDisplay(
                navState = navState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}

@Composable
private fun AppBottomNavBar(navState: AppNavigationState) {
    NavigationBar {
        TAB_ROOTS.forEach { tab ->
            val isSelected = navState.activeTab == tab
            NavigationBarItem(
                selected = isSelected,
                onClick = { navState.switchTab(tab) },
                icon = {
                    Icon(
                        imageVector = when (tab) {
                            is ScheduleRoute -> Icons.Default.DateRange
                            is MedicineCabinetRoute -> Icons.Default.Favorite
                            is PharmacyListRoute -> Icons.Default.LocationOn
                            else -> error("Unexpected tab: $tab")
                        },
                        contentDescription = null
                    )
                },
                label = {
                    Text(
                        text = when (tab) {
                            is ScheduleRoute -> "Расписание"
                            is MedicineCabinetRoute -> "Аптечка"
                            is PharmacyListRoute -> "Аптеки"
                            else -> error("Unexpected tab: $tab")
                        }
                    )
                }
            )
        }
    }
}
