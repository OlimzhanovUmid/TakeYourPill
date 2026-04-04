package com.uolimzhanov.takeyourpill.ui.viewmodels

interface EventProcessor<E : UiEvent> {
    fun processEvent(event: E)
}
