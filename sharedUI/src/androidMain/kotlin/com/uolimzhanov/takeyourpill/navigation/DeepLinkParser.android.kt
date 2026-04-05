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
