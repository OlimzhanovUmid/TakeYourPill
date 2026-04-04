package com.uolimzhanov.takeyourpill.di

import eu.anifantakis.lib.ksafe.KSafe
import eu.anifantakis.lib.ksafe.KSafeMemoryPolicy

actual fun createKSafe(isPlain: Boolean): KSafe = if (isPlain) {
    KSafe("plain", memoryPolicy = KSafeMemoryPolicy.PLAIN_TEXT)
} else {
    KSafe("vault")
}
