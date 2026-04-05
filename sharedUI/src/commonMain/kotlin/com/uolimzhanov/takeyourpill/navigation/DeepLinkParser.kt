// commonMain — navigation/DeepLinkParser.kt
package com.uolimzhanov.takeyourpill.navigation

import androidx.navigation3.runtime.NavKey

/**
 * Platform-agnostic expect function.
 * [rawIntent] is typed as Any? so commonMain stays free of Android SDK imports.
 * Returns null when there is no deep link or parsing fails.
 */
expect fun parseDeepLink(rawIntent: Any?): NavKey?
