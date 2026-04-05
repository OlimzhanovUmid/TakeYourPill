package com.uolimzhanov.takeyourpill.core.presentation

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

sealed interface TextSource {
    data class Plain(val text: String) : TextSource
    data class Resource(val id: StringResource) : TextSource
}

fun String.asTextSource(): TextSource = TextSource.Plain(this)

/**
 * Resolves a [TextSource] to a display string.
 * Use this in composables (screens, previews) for correct localized output.
 */
@Composable
fun TextSource.resolve(): String = when (this) {
    is TextSource.Plain -> text
    is TextSource.Resource -> stringResource(id)
}
