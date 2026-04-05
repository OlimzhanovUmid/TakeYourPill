package com.uolimzhanov.takeyourpill.core.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.compositionLocalOf

val LocalSnackbarHostState = compositionLocalOf<SnackbarHostState> {
    error("No SnackbarHostState provided. Wrap your composable in a CompositionLocalProvider.")
}
