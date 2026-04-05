package com.uolimzhanov.takeyourpill.core.presentation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface StateHolder<S : UiState> {
    val state: StateFlow<S>
    val mState: S
    fun setState(reducer: S.() -> S)
}

class StateHolderImpl<S : UiState>(initialState: S) : StateHolder<S> {
    private val _state = MutableStateFlow(initialState)
    override val state: StateFlow<S> = _state.asStateFlow()
    override val mState: S get() = _state.value
    override fun setState(reducer: S.() -> S) = _state.update(reducer)
}
