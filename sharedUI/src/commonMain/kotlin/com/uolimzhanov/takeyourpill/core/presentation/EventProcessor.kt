package com.uolimzhanov.takeyourpill.core.presentation

interface EventProcessor<E : UiEvent> {
    fun processEvent(event: E)
}
