// commonMain — navigation/Routes.kt
package com.uolimzhanov.takeyourpill.navigation

import kotlinx.serialization.Serializable

// ── Graph roots ───────────────────────────────────────────────────────────────

@Serializable data object ScheduleGraph
@Serializable data object MedicineCabinetGraph
@Serializable data object PharmacyGraph

// ── Bottom Nav roots ──────────────────────────────────────────────────────────

@Serializable data object ScheduleRoute
@Serializable data object MedicineCabinetRoute
@Serializable data object PharmacyListRoute

// ── Children of MedicineCabinet tab ──────────────────────────────────────────

@Serializable data object AddMedicineStep1Route

/**
 * medicineId == null  → creating a new medicine (Step1 passed fresh data)
 * medicineId != null  → editing an existing medicine (opened from MedicineCabinet)
 */
@Serializable
data class AddMedicineStep2Route(val medicineId: Long? = null)

// ── Deep-link entry ───────────────────────────────────────────────────────────

@Serializable
data class NotificationRoute(val scheduleId: Long)
