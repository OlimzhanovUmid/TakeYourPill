package com.uolimzhanov.takeyourpill.core.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

val LocalSnackbarHostState = compositionLocalOf { SnackbarHostState() }

interface MessageSender {
    val messageChannel: Channel<TextSource>
    suspend fun sendMessage(message: TextSource)
}

class UiMessageSender : MessageSender {
    override val messageChannel = Channel<TextSource>(Channel.BUFFERED)
    override suspend fun sendMessage(message: TextSource) = messageChannel.send(message)
}

@Composable
fun ObserveMessage(messageChannel: Channel<TextSource>) {
    val snackbarHostState = LocalSnackbarHostState.current
    LaunchedEffect(messageChannel) {
        messageChannel.receiveAsFlow().collect { source ->
            val text = when (source) {
                is TextSource.Plain -> source.text
            }
            snackbarHostState.showSnackbar(text)
        }
    }
}
