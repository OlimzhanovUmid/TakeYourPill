package com.uolimzhanov.takeyourpill.di

import android.content.Context
import eu.anifantakis.lib.ksafe.KSafe
import eu.anifantakis.lib.ksafe.KSafeMemoryPolicy

private lateinit var appContext: Context

fun initKSafe(context: Context) {
    appContext = context
}

actual fun createKSafe(isPlain: Boolean): KSafe = if (isPlain) {
    KSafe(appContext, "plain", memoryPolicy = KSafeMemoryPolicy.PLAIN_TEXT)
} else {
    KSafe(appContext, "vault")
}

