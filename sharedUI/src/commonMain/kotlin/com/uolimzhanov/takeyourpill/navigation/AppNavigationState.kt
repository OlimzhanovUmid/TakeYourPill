// commonMain — navigation/AppNavigationState.kt
package com.uolimzhanov.takeyourpill.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.rememberNavBackStack

/**
 * The three bottom-nav tab roots, in display order.
 */
val TAB_ROOTS: List<NavKey> = listOf(
    ScheduleRoute,
    MedicineCabinetRoute,
    PharmacyListRoute,
)

class AppNavigationState(
    val scheduleStack: NavBackStack<NavKey>,
    val medicineCabinetStack: NavBackStack<NavKey>,
    val pharmacyStack: NavBackStack<NavKey>,
    val notificationStack: NavBackStack<NavKey>,
    initialTab: NavKey = ScheduleRoute,
) {
    var activeTab: NavKey by mutableStateOf(initialTab)

    /** The stack that NavDisplay should render for the main (bottom-nav) flow. */
    val activeTabStack: NavBackStack<NavKey>
        get() = when (activeTab) {
            is ScheduleRoute -> scheduleStack
            is MedicineCabinetRoute -> medicineCabinetStack
            is PharmacyListRoute -> pharmacyStack
            else -> error("Unexpected tab: $activeTab")
        }

    /**
     * Whether the current visible destination requires hiding the bottom bar.
     * True when the notification flow is active OR when a child screen is on top
     * of any tab (Step1 / Step2).
     */
    val showBottomBar: Boolean
        get() {
            if (notificationStack.isNotEmpty()) return false
            val top = activeTabStack.lastOrNull()
            return top is ScheduleRoute
                || top is MedicineCabinetRoute
                || top is PharmacyListRoute
        }

    // ── Navigation actions ─────────────────────────────────────────────────

    fun switchTab(tab: NavKey) {
        require(tab in TAB_ROOTS) { "switchTab: $tab is not a tab root" }
        activeTab = tab
    }

    fun push(key: NavKey) {
        activeTabStack.add(key)
    }

    /**
     * Pop the top of the active tab stack.
     * Returns false if the stack is already at its root (nothing to pop).
     */
    fun pop(): Boolean {
        val stack = activeTabStack
        return if (stack.size > 1) {
            stack.removeAt(stack.lastIndex)
            true
        } else false
    }

    /**
     * Called when the medicine is saved after Step2.
     * Pops both Step2 and Step1 from the MedicineCabinet stack, landing on the root.
     */
    fun popAddMedicineFlow() {
        val stack = medicineCabinetStack
        stack.removeAll { it is AddMedicineStep1Route || it is AddMedicineStep2Route }
    }

    /**
     * Open the notification screen. Clears any previous notification entry
     * to prevent stack accumulation from multiple rapid taps.
     */
    fun openNotification(scheduleId: Long) {
        notificationStack.clear()
        notificationStack.add(NotificationRoute(scheduleId))
    }

    fun closeNotification() {
        notificationStack.clear()
    }
}

@Composable
fun rememberAppNavigationState(
    startingDeepLink: NavKey? = null,
): AppNavigationState {
    val scheduleStack = rememberNavBackStack(appNavConfig, ScheduleRoute)
    val medicineCabinetStack = rememberNavBackStack(appNavConfig, MedicineCabinetRoute)
    val pharmacyStack = rememberNavBackStack(appNavConfig, PharmacyListRoute)

    // Notification stack starts empty; populated when a deep link arrives.
    // Pass no initial elements — an empty notification stack means no notification is active.
    val notificationStack = rememberNavBackStack(appNavConfig)

    return remember(startingDeepLink) {
        AppNavigationState(
            scheduleStack = scheduleStack,
            medicineCabinetStack = medicineCabinetStack,
            pharmacyStack = pharmacyStack,
            notificationStack = notificationStack,
        ).also { state ->
            if (startingDeepLink is NotificationRoute) {
                state.openNotification(startingDeepLink.scheduleId)
            }
        }
    }
}
