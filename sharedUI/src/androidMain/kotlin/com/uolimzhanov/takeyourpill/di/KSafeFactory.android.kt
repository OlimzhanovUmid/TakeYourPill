package com.uolimzhanov.takeyourpill.di

import com.uolimzhanov.takeyourpill.core.AppContext
import eu.anifantakis.lib.ksafe.KSafe
import eu.anifantakis.lib.ksafe.KSafeMemoryPolicy

actual fun createKSafe(isPlain: Boolean): KSafe = if (isPlain) {
    KSafe(AppContext.get(), "plain", memoryPolicy = KSafeMemoryPolicy.PLAIN_TEXT)
} else {
    KSafe(AppContext.get(), "vault")
}

