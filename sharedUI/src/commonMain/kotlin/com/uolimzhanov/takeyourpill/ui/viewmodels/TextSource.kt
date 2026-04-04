package com.uolimzhanov.takeyourpill.ui.viewmodels

sealed interface TextSource {
    data class Plain(val text: String) : TextSource
}

fun String.asTextSource(): TextSource = TextSource.Plain(this)
