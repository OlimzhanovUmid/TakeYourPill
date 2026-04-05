// commonMain — navigation/AppNavDisplay.kt
package com.uolimzhanov.takeyourpill.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.uolimzhanov.takeyourpill.ui.screens.AddMedicineStep1Screen
import com.uolimzhanov.takeyourpill.ui.screens.AddMedicineStep2Screen
import com.uolimzhanov.takeyourpill.ui.screens.MedicineCabinetScreen
import com.uolimzhanov.takeyourpill.ui.screens.NotificationScreen
import com.uolimzhanov.takeyourpill.ui.screens.PharmacyListScreen
import com.uolimzhanov.takeyourpill.ui.screens.ScheduleScreen

/**
 * Renders the MAIN bottom-nav flow (one of the three tab stacks).
 */
@Composable
fun MainNavDisplay(
    navState: AppNavigationState,
    modifier: Modifier = Modifier,
) {
    NavDisplay(
        backStack = navState.activeTabStack,
        modifier = modifier,
        onBack = { navState.pop() },
        entryProvider = entryProvider {

            // ── Tab roots ────────────────────────────────────────────────
            entry<ScheduleRoute> {
                ScheduleScreen(
                    onNavigate = { navState.push(it) }
                )
            }

            entry<MedicineCabinetRoute> {
                MedicineCabinetScreen(
                    onAddMedicine = { navState.push(AddMedicineStep1Route) }
                )
            }

            entry<PharmacyListRoute> {
                PharmacyListScreen()
            }

            // ── Add medicine 2-step flow ─────────────────────────────────
            entry<AddMedicineStep1Route> {
                AddMedicineStep1Screen(
                    onNext = { medicineId ->
                        navState.push(AddMedicineStep2Route(medicineId = medicineId))
                    },
                    onCancel = { navState.pop() }
                )
            }

            entry<AddMedicineStep2Route> { key ->
                AddMedicineStep2Screen(
                    medicineId = key.medicineId,
                    onSave = { navState.popAddMedicineFlow() },
                    onBack = { navState.pop() }
                )
            }
        }
    )
}

/**
 * Renders the NOTIFICATION flow.
 * Shown instead of (or on top of) the main scaffold when notificationStack is non-empty.
 */
@Composable
fun NotificationNavDisplay(
    navState: AppNavigationState,
    modifier: Modifier = Modifier,
) {
    NavDisplay(
        backStack = navState.notificationStack,
        modifier = modifier,
        onBack = { navState.closeNotification() },
        entryProvider = entryProvider {
            entry<NotificationRoute> { key ->
                NotificationScreen(
                    scheduleId = key.scheduleId,
                    onTaken = { navState.closeNotification() },
                    onRemindLater = { navState.closeNotification() },
                    onDismiss = { navState.closeNotification() }
                )
            }
        }
    )
}
