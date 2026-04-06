---
name: TakeYourPill Navigation Architecture
description: Core navigation decisions for TakeYourPill CMP app — framework, routes, deep links, back-stack ownership model
type: project
---

Navigation 3 alpha06 (`org.jetbrains.androidx.navigation3:navigation3-ui:1.0.0-alpha06`) is the chosen framework. The app targets Android + iOS via Compose Multiplatform (module: `sharedUI`).

**Key decisions:**

- Routes are `@Serializable data object / data class` implementing `NavKey` (kotlinx-serialization)
- Back stack is user-owned `SnapshotStateList` via `rememberNavBackStack` — Navigation 3 model, not NavController
- CMP/iOS requires explicit `SavedStateConfiguration` with `SerializersModule` (no reflection on non-JVM)
- Three tab roots: `ScheduleRoute`, `MedicineCabinetRoute`, `PharmacyListRoute` — each has its own `NavBackStack`
- `NotificationRoute(scheduleId: Long)` is a separate, independent back-stack rendered in place of the main scaffold
- Deep link scheme: `takeyourpill://notification/{scheduleId}` parsed via `expect/actual parseDeepLink(Any?)`
- `AppNavigationState` class owns all stacks and exposes navigation actions; screens never touch stacks directly
- `showBottomBar` hides the bottom nav when `AddMedicineStep1Route`, `AddMedicineStep2Route`, or `NotificationRoute` is active
- `popAddMedicineFlow()` uses `removeAll { it is Step1 || it is Step2 }` — idempotent, handles inconsistent state
- Spec lives at: `docs/design/navigation-spec.md`

**Why:** Navigation 3 was chosen for its Compose-native state model (no NavController) and CMP support; all design choices logged here are in the spec.

**How to apply:** When adding new screens or flows, register the new `NavKey` subclass in `appNavConfig`, add an `entry<T>` block in `AppNavDisplay.kt`, and update `AppNavigationState` with any new navigation actions.
