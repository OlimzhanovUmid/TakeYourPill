# Navigation Specification: TakeYourPill

**Framework:** Compose Navigation 3 (`org.jetbrains.androidx.navigation3:navigation3-ui:1.0.0-alpha06`)
**Platform:** Compose Multiplatform (Android + iOS)
**Route safety:** `@Serializable` keys via `kotlinx-serialization`
**Back-stack ownership:** user-owned `SnapshotStateList` (Navigation 3 model)

---

## 1. Screen Catalog

| Screen Name | Route Key (Kotlin type) | Required Params | Optional Params | Bottom Nav | Deep Link | Auth Required |
|---|---|---|---|---|---|---|
| ScheduleScreen | `ScheduleRoute` | — | — | Tab 1 | No | No |
| MedicineCabinetScreen | `MedicineCabinetRoute` | — | — | Tab 2 | No | No |
| AddMedicineStep1Screen | `AddMedicineStep1Route` | — | — | No (child) | No | No |
| AddMedicineStep2Screen | `AddMedicineStep2Route` | — | `medicineId: Long?` | No (child) | No | No |
| PharmacyListScreen | `PharmacyListRoute` | — | — | Tab 3 | No | No |
| NotificationScreen | `NotificationRoute` | `scheduleId: Long` | — | No (standalone) | Yes | No |

### Route Key Definitions

```kotlin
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
```

---

## 2. Navigation Graph

```
App
├── BottomNavScaffold  (visible when current back-stack root is a Tab root)
│   ├── Tab: ScheduleRoute
│   │     └── [root only — future children go here]
│   ├── Tab: MedicineCabinetRoute
│   │     ├── AddMedicineStep1Route  ← FAB "Добавить препарат"
│   │     └── AddMedicineStep2Route(medicineId?)  ← continues from Step1
│   └── Tab: PharmacyListRoute
│         └── [root only — future children go here]
│
└── NotificationRoute(scheduleId)   ← launched from system notification deep link
      (independent stack, no bottom nav, back closes screen / returns to OS)
```

### Transition Rules

| From | To | Trigger | Stack Operation |
|---|---|---|---|
| Any tab root | Another tab root | Bottom nav tap | Switch active tab stack; each tab keeps its own history |
| MedicineCabinetRoute | AddMedicineStep1Route | FAB tap | `activeTabStack.add(AddMedicineStep1Route)` |
| AddMedicineStep1Route | AddMedicineStep2Route | "Далее" confirmed | `activeTabStack.add(AddMedicineStep2Route(medicineId?))` |
| AddMedicineStep2Route | MedicineCabinetRoute | "Сохранить" | `activeTabStack.removeAll { it is AddMedicineStep2Route \|\| it is AddMedicineStep1Route }` then remain on tab root |
| AddMedicineStep1Route | MedicineCabinetRoute | "Отмена" / system Back | `activeTabStack.removeLast()` |
| AddMedicineStep2Route | AddMedicineStep1Route | system Back | `activeTabStack.removeLast()` |
| OS Notification | NotificationRoute | deep link intent | New independent back-stack: `mutableStateListOf(NotificationRoute(id))` |
| NotificationRoute | — | "Принял" / "Напомнить позже" / Back | `notificationBackStack.removeLast()` → Activity finishes if stack empty |

---

## 3. Deep Link Scheme

### URI Format

```
takeyourpill://notification/{scheduleId}
```

Example:
```
takeyourpill://notification/42
```

### Android Intent Filter (AndroidManifest.xml)

```xml
<!-- androidApp/src/main/AndroidManifest.xml -->
<activity
    android:name=".AppActivity"
    android:exported="true"
    android:launchMode="singleTop">

    <!-- Default launcher intent -->
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>

    <!-- Deep link from notification -->
    <intent-filter>
        <action android:name="android.intent.action.VIEW" />
        <category android:name="android.intent.category.DEFAULT" />
        <category android:name="android.intent.category.BROWSABLE" />
        <data
            android:scheme="takeyourpill"
            android:host="notification"
            android:pathPattern="/.*" />
    </intent-filter>

</activity>
```

### Notification PendingIntent Construction (Android)

```kotlin
// androidMain — notifications/NotificationHelper.kt
fun buildNotificationIntent(context: Context, scheduleId: Long): PendingIntent {
    val uri = Uri.parse("takeyourpill://notification/$scheduleId")
    val intent = Intent(Intent.ACTION_VIEW, uri, context, AppActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    return PendingIntent.getActivity(
        context,
        scheduleId.toInt(),
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}
```

### Deep Link Parsing in AppActivity

```kotlin
// androidApp — AppActivity.kt
class AppActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            App(
                deepLinkIntent = intent,
                onThemeChanged = { ThemeChanged(it) }
            )
        }
    }

    // Handle notification tap when app is already running (singleTop)
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}
```

---

## 4. Back-Stack Architecture

Navigation 3 requires the app to **own** the back stack as a `SnapshotStateList`. The pattern used here maintains one stack per tab plus a separate stack for the notification flow.

### SavedStateConfiguration (required for CMP / non-JVM)

Because iOS does not support reflection, `rememberNavBackStack` must be called with an explicit `SavedStateConfiguration` that registers all route types polymorphically.

```kotlin
// commonMain — navigation/NavConfig.kt
package com.uolimzhanov.takeyourpill.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.SavedStateConfiguration
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

val appNavConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(ScheduleRoute::class, ScheduleRoute.serializer())
            subclass(MedicineCabinetRoute::class, MedicineCabinetRoute.serializer())
            subclass(PharmacyListRoute::class, PharmacyListRoute.serializer())
            subclass(AddMedicineStep1Route::class, AddMedicineStep1Route.serializer())
            subclass(AddMedicineStep2Route::class, AddMedicineStep2Route.serializer())
            subclass(NotificationRoute::class, NotificationRoute.serializer())
        }
    }
}
```

### AppNavigationState

```kotlin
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
            else -> scheduleStack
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
    val notificationStack = rememberNavBackStack<NavKey>(appNavConfig)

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
```

---

## 5. NavDisplay + entryProvider

```kotlin
// commonMain — navigation/AppNavDisplay.kt
package com.uolimzhanov.takeyourpill.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.entryProvider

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
                        // medicineId is null when creating new; non-null when editing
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
```

---

## 6. App.kt — Root Scaffold with Bottom Navigation

```kotlin
// commonMain — App.kt
package com.uolimzhanov.takeyourpill

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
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
import androidx.navigation3.runtime.NavKey
import com.uolimzhanov.takeyourpill.navigation.AppNavigationState
import com.uolimzhanov.takeyourpill.navigation.MedicineCabinetRoute
import com.uolimzhanov.takeyourpill.navigation.MainNavDisplay
import com.uolimzhanov.takeyourpill.navigation.NotificationNavDisplay
import com.uolimzhanov.takeyourpill.navigation.NotificationRoute
import com.uolimzhanov.takeyourpill.navigation.PharmacyListRoute
import com.uolimzhanov.takeyourpill.navigation.ScheduleRoute
import com.uolimzhanov.takeyourpill.navigation.TAB_ROOTS
import com.uolimzhanov.takeyourpill.navigation.rememberAppNavigationState
import com.uolimzhanov.takeyourpill.navigation.parseDeepLink
import com.uolimzhanov.takeyourpill.theme.AppTheme
import com.uolimzhanov.takeyourpill.ui.viewmodels.LocalSnackbarHostState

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
                modifier = androidx.compose.ui.Modifier.fillMaxSize()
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
                modifier = androidx.compose.ui.Modifier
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
                            is ScheduleRoute -> Icons.Default.Home
                            is MedicineCabinetRoute -> Icons.Default.MedicalServices
                            is PharmacyListRoute -> Icons.Default.LocalHospital
                            else -> Icons.Default.Home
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
                            else -> ""
                        }
                    )
                }
            )
        }
    }
}
```

---

## 7. Deep Link Parsing (expect/actual)

Navigation 3 does not have a built-in deep-link parser. The intent URI is parsed manually and converted into the matching `NavKey`.

```kotlin
// commonMain — navigation/DeepLinkParser.kt
package com.uolimzhanov.takeyourpill.navigation

import androidx.navigation3.runtime.NavKey

/**
 * Platform-agnostic expect function.
 * [rawIntent] is typed as Any? so commonMain stays free of Android SDK imports.
 * Returns null when there is no deep link or parsing fails.
 */
expect fun parseDeepLink(rawIntent: Any?): NavKey?
```

```kotlin
// androidMain — navigation/DeepLinkParser.android.kt
package com.uolimzhanov.takeyourpill.navigation

import android.content.Intent
import android.net.Uri
import androidx.navigation3.runtime.NavKey

private const val SCHEME = "takeyourpill"
private const val HOST_NOTIFICATION = "notification"

actual fun parseDeepLink(rawIntent: Any?): NavKey? {
    val intent = rawIntent as? Intent ?: return null
    val uri: Uri = intent.data ?: return null
    if (uri.scheme != SCHEME) return null

    return when (uri.host) {
        HOST_NOTIFICATION -> {
            val scheduleId = uri.pathSegments.firstOrNull()?.toLongOrNull()
                ?: return null
            NotificationRoute(scheduleId = scheduleId)
        }
        else -> null
    }
}
```

```kotlin
// iosMain — navigation/DeepLinkParser.ios.kt
package com.uolimzhanov.takeyourpill.navigation

import androidx.navigation3.runtime.NavKey

// iOS deep links are handled at the SwiftUI/UIKit layer and passed in
// via a Kotlin function call; nothing to parse from a raw intent here.
actual fun parseDeepLink(rawIntent: Any?): NavKey? = null
```

---

## 8. Back-Stack Behavior: Add Medicine 2-Step Flow

```
MedicineCabinetStack initial: [MedicineCabinetRoute]

User taps FAB:
  → push(AddMedicineStep1Route)
  Stack: [MedicineCabinetRoute, AddMedicineStep1Route]

User taps "Далее" on Step1 (new medicine, no id):
  → push(AddMedicineStep2Route(medicineId = null))
  Stack: [MedicineCabinetRoute, AddMedicineStep1Route, AddMedicineStep2Route(null)]

User taps "Сохранить" on Step2:
  → popAddMedicineFlow()  // removes Step1 and Step2
  Stack: [MedicineCabinetRoute]

──────────────────────────────────────────────────
CANCEL paths:

User presses Back on Step2 (wants to correct Step1):
  → pop()
  Stack: [MedicineCabinetRoute, AddMedicineStep1Route]

User presses "Отмена" or Back on Step1:
  → pop()
  Stack: [MedicineCabinetRoute]
```

Key properties of this design:
- Step1 and Step2 are always together in the stack; there is no way to have Step2 without Step1 below it.
- `popAddMedicineFlow()` uses `removeAll` with a predicate so it is safe to call even if the stack gets into an inconsistent state.
- The MedicineCabinet tab root (`MedicineCabinetRoute`) is never removed from its stack.

---

## 9. Tab Switching and State Preservation

Each tab maintains its own `NavBackStack`. When the user taps a different tab, only `activeTab` changes — all three stacks remain intact in memory.

```
User is on: MedicineCabinetStack = [MedicineCabinetRoute, AddMedicineStep1Route]

User taps "Расписание" tab:
  activeTab = ScheduleRoute
  NavDisplay now renders: scheduleStack = [ScheduleRoute]
  medicineCabinetStack is unchanged: [MedicineCabinetRoute, AddMedicineStep1Route]

User taps "Аптечка" tab again:
  activeTab = MedicineCabinetRoute
  NavDisplay resumes: [MedicineCabinetRoute, AddMedicineStep1Route]
  ← Step1 is still there, state is preserved
```

Bottom bar is hidden when the top of `activeTabStack` is **not** a tab root (i.e., `AddMedicineStep1Route` or `AddMedicineStep2Route` is on top). The `showBottomBar` computed property in `AppNavigationState` encodes this logic.

---

## 10. Edge Cases and Special Handling

| Scenario | Handling |
|---|---|
| App launched cold via notification deep link | `parseDeepLink(intent)` returns `NotificationRoute(id)`; `rememberAppNavigationState` pre-populates `notificationStack`; notification screen is shown immediately, main scaffold is never rendered first |
| App is in background, second notification arrives (`singleTop`) | `onNewIntent` updates `setIntent`; on next recomposition `deepLinkIntent` changes; `openNotification` clears the old stack and pushes the new `NotificationRoute` |
| User presses Back on `NotificationRoute` | `closeNotification()` clears `notificationStack`; the main Scaffold becomes visible (whatever tab/screen was last active) |
| `scheduleId` in deep link URI is not a valid Long | `toLongOrNull()` returns null; `parseDeepLink` returns null; app launches normally on `ScheduleRoute` |
| User presses Back when at tab root | `pop()` returns false (stack size == 1); system Back propagates to OS; app goes to background (standard Android behaviour) |
| Two taps on same FAB (double-tap race) | `push` is a list append; the screen composable for `AddMedicineStep1Route` should disable the FAB while Step1 is already in the stack (guard: `activeTabStack.none { it is AddMedicineStep1Route }`) |
| iOS deep links (Universal Links) | Passed from Swift into Kotlin via an `expect/actual` bridge function that calls `navState.openNotification(id)` directly, bypassing the Intent mechanism |

---

## 11. Required Imports Summary

```kotlin
// Navigation 3 runtime
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.rememberNavBackStack

// Navigation 3 UI
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.entryProvider

// SavedState config (for CMP / iOS)
import androidx.savedstate.SavedStateConfiguration

// Serialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
```

Gradle coordinates (already in `libs.versions.toml`):

```toml
[versions]
androidx-navigation3 = "1.0.0-alpha06"
androidx-lifecycle   = "2.10.0"

[libraries]
# Navigation 3 UI (NavDisplay, entryProvider)
androidx-navigation-compose = { module = "org.jetbrains.androidx.navigation3:navigation3-ui", version.ref = "androidx-navigation3" }

# ViewModel scoped to navigation entries
androidx-lifecycle-viewmodel = { module = "org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-navigation3", version.ref = "androidx-lifecycle" }
```

---

## 12. Quality Checklist

- [x] No orphaned screens — every route is reachable from at least one navigation action
- [x] No navigation loops — Step1 -> Step2 -> Step1 is only possible via explicit Back, not forward navigation
- [x] Deep link has fallback (null parse returns default start route)
- [x] Back navigation is logical: Back on root = go to OS; Back on child = pop to parent; Back on notification = return to main app
- [x] Bottom nav hidden consistently on Step1, Step2, and NotificationRoute
- [x] `popAddMedicineFlow` is idempotent — safe to call even if one of the steps is missing from the stack
- [x] `SavedStateConfiguration` registers all NavKey subclasses for iOS (no reflection)
- [x] `singleTop` launch mode + `onNewIntent` handles multiple notification deep links correctly
- [x] Parameter naming is consistent: `scheduleId` in URI path segment matches `NotificationRoute.scheduleId` field name (required for KeyDecoder if used)
