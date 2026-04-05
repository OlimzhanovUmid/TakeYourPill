// iosMain — navigation/DeepLinkParser.ios.kt
package com.uolimzhanov.takeyourpill.navigation

import androidx.navigation3.runtime.NavKey

// iOS deep links are handled at the SwiftUI/UIKit layer and passed in
// via a Kotlin function call; nothing to parse from a raw intent here.
actual fun parseDeepLink(rawIntent: Any?): NavKey? = null
