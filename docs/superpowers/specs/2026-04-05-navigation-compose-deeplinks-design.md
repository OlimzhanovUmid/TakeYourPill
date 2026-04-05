# Navigation Rewrite: navigation-compose + Deep Links

**Date:** 2026-04-05  
**Branch:** feature/mvp_claude  
**Status:** Approved

---

## Context

The app currently uses Navigation 3 (`androidx.navigation3`) with a custom `AppNavigationState` holding per-tab `NavBackStack<NavKey>` instances and a manual deep link parser (`DeepLinkParser*.kt`) that has already been deleted, leaving `AppActivity.kt` broken. This spec replaces the entire navigation layer with `org.jetbrains.androidx.navigation:navigation-compose` 2.9.2.

---

## Goal

- Replace Navigation 3 with KMP navigation-compose (single `NavController` + `NavHost`)
- Implement deep links declaratively via `navDeepLink<T>(basePath)` — no custom parsing
- Custom URI scheme: `takeyourpill://`
- MVP deep-link target: `NotificationRoute(scheduleId: Long)` only

---

## Dependency Changes

### `gradle/libs.versions.toml`

**Remove:**
```toml
androidx-navigation3 = "1.0.0-alpha06"
navigation3Runtime = "1.0.1"
```

**Add:**
```toml
androidx-navigation-compose = "2.9.2"
```

**Replace library alias** (keep name `androidx-navigation-compose`):
```toml
# old: module = "org.jetbrains.androidx.navigation3:navigation3-ui"
androidx-navigation-compose = { module = "org.jetbrains.androidx.navigation:navigation-compose", version.ref = "androidx-navigation-compose" }
```

**Remove library aliases:**
- `androidx-navigation3-runtime`

The `bundles.androidx` entry already references `androidx-navigation-compose` by alias — no bundle body change needed.

### `androidApp/build.gradle.kts`

Remove `libs.androidx.navigation3.runtime` from dependencies.

---

## Routes

File: `sharedUI/src/commonMain/.../navigation/Routes.kt`

```kotlin
// Graph roots (new)
@Serializable data object ScheduleGraph
@Serializable data object MedicineCabinetGraph
@Serializable data object PharmacyGraph

// Screen routes (unchanged)
@Serializable data object ScheduleRoute
@Serializable data object MedicineCabinetRoute
@Serializable data object PharmacyListRoute
@Serializable data object AddMedicineStep1Route
@Serializable data class AddMedicineStep2Route(val medicineId: Long? = null)

// Deep-link entry (unchanged)
@Serializable data class NotificationRoute(val scheduleId: Long)
```

---

## Files Deleted

| File | Reason |
|------|--------|
| `navigation/NavConfig.kt` | Nav3-specific `SavedStateConfiguration` |
| `navigation/AppNavigationState.kt` | Replaced by `NavController` |
| `navigation/AppNavDisplay.kt` | Replaced by `AppNavHost.kt` |

---

## NavHost Structure

New file: `sharedUI/src/commonMain/.../navigation/AppNavHost.kt`

```
NavHost(startDestination = ScheduleGraph)
├── navigation<ScheduleGraph>(startDestination = ScheduleRoute)
│   └── composable<ScheduleRoute>
├── navigation<MedicineCabinetGraph>(startDestination = MedicineCabinetRoute)
│   ├── composable<MedicineCabinetRoute>
│   ├── composable<AddMedicineStep1Route>
│   └── composable<AddMedicineStep2Route>
├── navigation<PharmacyGraph>(startDestination = PharmacyListRoute)
│   └── composable<PharmacyListRoute>
└── composable<NotificationRoute>(deepLinks = [navDeepLink<NotificationRoute>(basePath = "takeyourpill://notification")])
```

`NotificationRoute` is a root-level composable (not inside any tab graph) so it overlays the entire back stack when navigated to. Back press / action buttons call `navController.popBackStack()`.

Tab switching uses:
```kotlin
navController.navigate(tabGraph) {
    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}
```

Bottom bar visibility: hide when current destination route is `AddMedicineStep1Route`, `AddMedicineStep2Route`, or `NotificationRoute`.

---

## App.kt Changes

- Remove `deepLinkNavKey: NavKey?` parameter
- Use `rememberNavController()`
- Use `navController.currentBackStackEntryAsState()` to determine bottom bar visibility and active tab
- Pass `navController` down to `AppNavHost` and `AppBottomNavBar`

---

## Android Wiring

### AndroidManifest.xml

Add inside `<activity android:name=".AppActivity">`:

```xml
<intent-filter>
    <action android:name="android.intent.action.VIEW" />
    <category android:name="android.intent.category.DEFAULT" />
    <category android:name="android.intent.category.BROWSABLE" />
    <data android:scheme="takeyourpill" />
</intent-filter>
```

### AppActivity.kt

- Remove all custom deep link parsing (was already broken/deleted)
- Remove `deepLinkNavKey` from `App(...)` call
- `NavController` handles the launch `Intent` automatically via `LocalActivity`
- `onNewIntent` kept as-is (`setIntent(intent)`)

---

## Deep Link URI

| Route | URI Pattern |
|-------|-------------|
| `NotificationRoute(scheduleId)` | `takeyourpill://notification/{scheduleId}` |

Generated automatically by `navDeepLink<NotificationRoute>(basePath = "takeyourpill://notification")` using the `scheduleId` field from the `@Serializable` class.

---

## Out of Scope

- HTTP/App Links (not needed for offline MVP)
- Deep links for other routes (not required by spec)
- iOS deep link handling (separate platform concern, not part of this task)
