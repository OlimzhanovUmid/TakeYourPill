package com.uolimzhanov.takeyourpill.core.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

interface EffectProducer<E : UiEffect> {
    val effectChannel: Channel<E>
    suspend fun produceEffect(effect: E)
}

class UiEffectProducer<E : UiEffect> : EffectProducer<E> {
    override val effectChannel = Channel<E>(Channel.BUFFERED)
    override suspend fun produceEffect(effect: E) = effectChannel.send(effect)
}

@Composable
fun <E : UiEffect> UiEffect(effectChannel: Channel<E>, onEffect: suspend (E) -> Unit) {
    LaunchedEffect(effectChannel) {
        effectChannel.receiveAsFlow().collect(onEffect)
    }
}
