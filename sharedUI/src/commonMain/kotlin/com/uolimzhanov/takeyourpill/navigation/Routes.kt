// commonMain — navigation/Routes.kt
package com.uolimzhanov.takeyourpill.navigation

import kotlinx.serialization.Serializable
import androidx.navigation3.runtime.NavKey

// ── Bottom Nav roots ─────────────────────────────────────────────────────────

@Serializable
data object ScheduleRoute : NavKey

@Serializable
data object MedicineCabinetRoute : NavKey

@Serializable
data object PharmacyListRoute : NavKey

// ── Children of MedicineCabinet tab ──────────────────────────────────────────

@Serializable
data object AddMedicineStep1Route : NavKey

/**
 * medicineId == null  → creating a new medicine (Step1 passed fresh data)
 * medicineId != null  → editing an existing medicine (opened from MedicineCabinet)
 */
@Serializable
data class AddMedicineStep2Route(val medicineId: Long? = null) : NavKey

// ── Deep-link entry ───────────────────────────────────────────────────────────

@Serializable
data class NotificationRoute(val scheduleId: Long) : NavKey
