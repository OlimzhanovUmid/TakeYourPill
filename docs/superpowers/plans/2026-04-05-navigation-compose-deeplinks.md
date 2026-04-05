# Navigation-Compose + Deep Links Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Replace Navigation 3 (`androidx.navigation3`) with `org.jetbrains.androidx.navigation:navigation-compose` 2.9.2 and wire declarative deep links for `NotificationRoute` via the `takeyourpill://` custom URI scheme.

**Architecture:** Single `NavHostController` + `NavHost` with three nested tab graphs (`ScheduleGraph`, `MedicineCabinetGraph`, `PharmacyGraph`) and `NotificationRoute` as a root-level composable with a `navDeepLink`. Tab switching uses `saveState`/`restoreState` to preserve per-tab back stacks. The Android `Activity` passes its launch `Intent` to the `NavController` automatically — no custom parsing code.

**Tech Stack:** `org.jetbrains.androidx.navigation:navigation-compose:2.9.2`, `@Serializable` KotlinX routes, `navDeepLink<T>(basePath)`, `AndroidManifest` intent filter for `takeyourpill://`.

---

## File Map

| Action | File |
|--------|------|
| Modify | `gradle/libs.versions.toml` |
| Modify | `androidApp/build.gradle.kts` |
| Modify | `sharedUI/src/commonMain/.../navigation/Routes.kt` |
| **Delete** | `sharedUI/src/commonMain/.../navigation/NavConfig.kt` |
| **Delete** | `sharedUI/src/commonMain/.../navigation/AppNavigationState.kt` |
| **Delete** | `sharedUI/src/commonMain/.../navigation/AppNavDisplay.kt` |
| **Create** | `sharedUI/src/commonMain/.../navigation/AppNavHost.kt` |
| Modify | `sharedUI/src/commonMain/.../App.kt` |
| Modify | `sharedUI/src/commonMain/.../ui/screens/ScheduleScreen.kt` |
| Modify | `androidApp/src/main/kotlin/.../androidApp/AppActivity.kt` |
| Modify | `androidApp/src/main/AndroidManifest.xml` |

> Path prefix for all `sharedUI` Kotlin files: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/`

---

## Task 1: Update Gradle Dependencies

**Files:**
- Modify: `gradle/libs.versions.toml`
- Modify: `androidApp/build.gradle.kts`

> Navigation tests are integration/UI tests (not unit-testable via JUnit). Build compilation is the verification step.

- [ ] **Step 1: Update `gradle/libs.versions.toml`**

Replace the entire `[versions]` and `[libraries]` navigation-related entries. Make these exact changes:

**In `[versions]`** — remove the two Nav3 version lines and add the navigation-compose version:
```toml
# REMOVE these two lines:
androidx-navigation3 = "1.0.0-alpha06"
navigation3Runtime = "1.0.1"

# ADD this line (after androidx-lifecycle line):
androidx-navigation-compose = "2.9.2"
```

**In `[libraries]`** — replace the lifecycle-viewmodel module and the two nav entries:
```toml
# REPLACE this line:
androidx-lifecycle-viewmodel = { module = "org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-navigation3", version.ref = "androidx-lifecycle" }
# WITH:
androidx-lifecycle-viewmodel = { module = "org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose", version.ref = "androidx-lifecycle" }

# REPLACE this line:
androidx-navigation-compose = { module = "org.jetbrains.androidx.navigation3:navigation3-ui", version.ref = "androidx-navigation3" }
# WITH:
androidx-navigation-compose = { module = "org.jetbrains.androidx.navigation:navigation-compose", version.ref = "androidx-navigation-compose" }

# REMOVE this line entirely:
androidx-navigation3-runtime = { group = "androidx.navigation3", name = "navigation3-runtime", version.ref = "navigation3Runtime" }
```

The `bundles.androidx` section already references `androidx-navigation-compose` by alias name — **no bundle changes needed**.

- [ ] **Step 2: Update `androidApp/build.gradle.kts`**

Remove the two nav dependencies that are no longer needed (navigation-compose is now in `sharedUI`'s commonMain bundle; nav3 runtime is gone):

```kotlin
dependencies {
    implementation(project(":sharedUI"))
    implementation(libs.androidx.activityCompose)
    // REMOVED: implementation(libs.androidx.navigation.compose)
    // REMOVED: implementation(libs.androidx.navigation3.runtime)
}
```

Final `androidApp/build.gradle.kts`:
```kotlin
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.uolimzhanov.takeyourpill.androidApp"
    compileSdk = 36

    defaultConfig {
        minSdk = 29
        targetSdk = 36

        applicationId = "com.uolimzhanov.takeyourpill.androidApp"
        versionCode = 1
        versionName = "1.0.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    implementation(project(":sharedUI"))
    implementation(libs.androidx.activityCompose)
}
```

- [ ] **Step 3: Commit**

```bash
git add gradle/libs.versions.toml androidApp/build.gradle.kts
git commit -m "build: replace navigation3 with navigation-compose 2.9.2"
```

---

## Task 2: Update Routes — Add Graph Roots, Remove NavKey

**Files:**
- Modify: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/navigation/Routes.kt`

- [ ] **Step 1: Rewrite `Routes.kt`**

```kotlin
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
```

- [ ] **Step 2: Fix `ScheduleScreen.kt` — remove NavKey import**

`ScheduleScreen` currently takes `onNavigate: (NavKey) -> Unit`. `NavKey` is Nav3-specific. Change the parameter to `Any` since navigation-compose's `navController.navigate(route: T)` accepts any `@Serializable` object:

```kotlin
// sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/ui/screens/ScheduleScreen.kt
package com.uolimzhanov.takeyourpill.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun ScheduleScreen(
    onNavigate: (Any) -> Unit = {},
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = "Расписание (stub)")
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/navigation/Routes.kt
git add sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/ui/screens/ScheduleScreen.kt
git commit -m "feat: add graph root routes, remove NavKey from ScheduleScreen"
```

---

## Task 3: Delete Nav3 Navigation Files

**Files:**
- Delete: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/navigation/NavConfig.kt`
- Delete: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/navigation/AppNavigationState.kt`
- Delete: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/navigation/AppNavDisplay.kt`

- [ ] **Step 1: Delete the three Nav3 files**

```bash
git rm sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/navigation/NavConfig.kt
git rm sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/navigation/AppNavigationState.kt
git rm sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/navigation/AppNavDisplay.kt
```

- [ ] **Step 2: Commit**

```bash
git commit -m "chore: delete Nav3 navigation files (NavConfig, AppNavigationState, AppNavDisplay)"
```

---

## Task 4: Create AppNavHost.kt

**Files:**
- Create: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/navigation/AppNavHost.kt`

- [ ] **Step 1: Create `AppNavHost.kt`**

```kotlin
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
```

- [ ] **Step 2: Commit**

```bash
git add sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/navigation/AppNavHost.kt
git commit -m "feat: add AppNavHost with nested tab graphs and NotificationRoute deep link"
```

---

## Task 5: Rewrite App.kt

**Files:**
- Modify: `sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/App.kt`

- [ ] **Step 1: Rewrite `App.kt`**

Key changes:
- Remove `deepLinkNavKey: NavKey?` parameter
- Replace `rememberAppNavigationState` with `rememberNavController()`
- Derive `showBottomBar` from `currentBackStackEntryAsState()` — visible only when on a tab root
- Tab selection derived from destination hierarchy — `currentDestination.hierarchy` contains all ancestor routes
- `AppBottomNavBar` receives `NavHostController` directly

```kotlin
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
```

- [ ] **Step 2: Commit**

```bash
git add sharedUI/src/commonMain/kotlin/com/uolimzhanov/takeyourpill/App.kt
git commit -m "feat: rewrite App.kt with NavController and bottom nav hierarchy detection"
```

---

## Task 6: Simplify AppActivity.kt

**Files:**
- Modify: `androidApp/src/main/kotlin/com/uolimzhanov/takeyourpill/androidApp/AppActivity.kt`

- [ ] **Step 1: Rewrite `AppActivity.kt`**

Remove all custom deep link parsing. `NavController` inside `App` automatically reads the launch `Intent` from the `Activity` via `LocalActivity`. `onNewIntent` sets the new intent so the `NavController` picks it up when the app is already running (activity `launchMode="singleTop"`).

```kotlin
package com.uolimzhanov.takeyourpill.androidApp

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsControllerCompat
import com.uolimzhanov.takeyourpill.App

class AppActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            App(onThemeChanged = { ThemeChanged(it) })
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}

@Composable
private fun ThemeChanged(isDark: Boolean) {
    val view = LocalView.current
    LaunchedEffect(isDark) {
        val window = (view.context as Activity).window
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = isDark
            isAppearanceLightNavigationBars = isDark
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add androidApp/src/main/kotlin/com/uolimzhanov/takeyourpill/androidApp/AppActivity.kt
git commit -m "feat: simplify AppActivity — remove custom deep link parsing"
```

---

## Task 7: Add Deep Link Intent Filter to AndroidManifest

**Files:**
- Modify: `androidApp/src/main/AndroidManifest.xml`

- [ ] **Step 1: Add intent filter inside the `<activity>` element**

Add the `VIEW` intent filter directly after the existing `MAIN/LAUNCHER` filter:

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:name=".TakeYourPillApp"
        android:icon="@mipmap/ic_launcher"
        android:label="Take Your Pill"
        android:theme="@android:style/Theme.Material.NoActionBar">
        <activity
            android:name=".AppActivity"
            android:configChanges="orientation|screenSize|screenLayout|keyboardHidden"
            android:launchMode="singleTop"
            android:windowSoftInputMode="adjustPan"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
            <intent-filter>
                <action android:name="android.intent.action.VIEW" />
                <category android:name="android.intent.category.DEFAULT" />
                <category android:name="android.intent.category.BROWSABLE" />
                <data android:scheme="takeyourpill" />
            </intent-filter>
        </activity>
    </application>

</manifest>
```

- [ ] **Step 2: Commit**

```bash
git add androidApp/src/main/AndroidManifest.xml
git commit -m "feat: add takeyourpill:// deep link intent filter"
```

---

## Task 8: Verify Build

- [ ] **Step 1: Sync and compile**

```bash
./gradlew :sharedUI:compileKotlinAndroid :androidApp:assembleDebug
```

Expected: `BUILD SUCCESSFUL`. If there are unresolved references to Nav3 types, search for remaining `navigation3` imports:

```bash
grep -r "navigation3" sharedUI/src/ androidApp/src/
```

Expected: no output (zero matches).

- [ ] **Step 2: Verify deep link URI manually (optional, on a connected device)**

```bash
adb shell am start \
  -W -a android.intent.action.VIEW \
  -d "takeyourpill://notification/42" \
  com.uolimzhanov.takeyourpill.androidApp
```

Expected: app opens directly to `NotificationScreen` with `scheduleId = 42`.

- [ ] **Step 3: Final commit if any lint fixes were needed**

```bash
git add -p
git commit -m "fix: resolve any remaining build issues after navigation-compose migration"
```
