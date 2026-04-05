// commonMain — navigation/AppNavHost.kt
package com.uolimzhanov.takeyourpill.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import com.uolimzhanov.takeyourpill.ui.screens.AddMedicineStep1Screen
import com.uolimzhanov.takeyourpill.ui.screens.AddMedicineStep2Screen
import com.uolimzhanov.takeyourpill.ui.screens.MedicineCabinetScreen
import com.uolimzhanov.takeyourpill.ui.screens.NotificationScreen
import com.uolimzhanov.takeyourpill.ui.screens.PharmacyListScreen
import com.uolimzhanov.takeyourpill.ui.screens.ScheduleScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = ScheduleGraph,
        modifier = modifier,
    ) {

        navigation<ScheduleGraph>(startDestination = ScheduleRoute) {
            composable<ScheduleRoute> {
                ScheduleScreen(onNavigate = { navController.navigate(it) })
            }
        }

        navigation<MedicineCabinetGraph>(startDestination = MedicineCabinetRoute) {
            composable<MedicineCabinetRoute> {
                MedicineCabinetScreen(
                    onAddMedicine = { navController.navigate(AddMedicineStep1Route) }
                )
            }
            composable<AddMedicineStep1Route> {
                AddMedicineStep1Screen(
                    onNext = { medicineId ->
                        navController.navigate(AddMedicineStep2Route(medicineId = medicineId))
                    },
                    onCancel = { navController.popBackStack() }
                )
            }
            composable<AddMedicineStep2Route> { backStackEntry ->
                val route = backStackEntry.toRoute<AddMedicineStep2Route>()
                AddMedicineStep2Screen(
                    medicineId = route.medicineId,
                    onSave = {
                        navController.popBackStack(
                            route = MedicineCabinetRoute,
                            inclusive = false,
                        )
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        navigation<PharmacyGraph>(startDestination = PharmacyListRoute) {
            composable<PharmacyListRoute> {
                PharmacyListScreen()
            }
        }

        composable<NotificationRoute>(
            deepLinks = listOf(
                navDeepLink<NotificationRoute>(basePath = "takeyourpill://notification")
            )
        ) { backStackEntry ->
            val route = backStackEntry.toRoute<NotificationRoute>()
            NotificationScreen(
                scheduleId = route.scheduleId,
                onTaken = { navController.popBackStack() },
                onRemindLater = { navController.popBackStack() },
                onDismiss = { navController.popBackStack() }
            )
        }
    }
}
