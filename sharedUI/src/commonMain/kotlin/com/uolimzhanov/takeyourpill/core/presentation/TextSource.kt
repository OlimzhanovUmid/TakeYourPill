package com.uolimzhanov.takeyourpill.core.presentation

sealed interface TextSource {
    data class Plain(val text: String) : TextSource
}

fun String.asTextSource(): TextSource = TextSource.Plain(this)
