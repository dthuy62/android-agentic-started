package com.example.agenticstarter.feature.chat.impl

import androidx.lifecycle.viewModelScope
import com.example.agenticstarter.core.domain.repository.ChatRepository
import com.example.agenticstarter.core.domain.usecase.ObserveMessagesUseCase
import com.example.agenticstarter.core.domain.usecase.ReplyProgress
import com.example.agenticstarter.core.domain.usecase.SendMessageUseCase
import com.example.agenticstarter.core.ui.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel
class ChatViewModel @Inject constructor(
    observeMessages: ObserveMessagesUseCase,
    private val sendMessage: SendMessageUseCase,
    // A plain repository call earns no use case (level 1 still injects the repository for pass-throughs).
    private val repository: ChatRepository,
) : MviViewModel<ChatState, ChatIntent>(ChatState()) {
    private var sendJob: Job? = null

    init {
        observeMessages()
            .onEach { result ->
                result.fold(
                    ifLeft = { setState { copy(error = it) } },
                    ifRight = { messages -> setState { copy(messages = messages.toImmutableList()) } },
                )
            }
            .launchIn(viewModelScope)
        viewModelScope.launch {
            repository.refresh().onLeft { setState { copy(error = it) } }
        }
    }

    override fun handleIntent(intent: ChatIntent) {
        when (intent) {
            is ChatIntent.InputChanged -> setState { copy(input = intent.text) }
            ChatIntent.SendClicked -> send()
            ChatIntent.ErrorDismissed -> setState { copy(error = null) }
        }
    }

    private fun send() {
        val text = state.value.input.trim()
        if (text.isEmpty() || state.value.isStreaming) return
        setState { copy(input = "", streamingText = "", error = null) }
        sendJob?.cancel()
        sendJob =
            viewModelScope.launch {
                sendMessage(text).collect { progress ->
                    when (progress) {
                        is ReplyProgress.Streaming -> setState { copy(streamingText = progress.text) }
                        ReplyProgress.Done -> setState { copy(streamingText = null) }
                        is ReplyProgress.Failed -> setState { copy(streamingText = null, error = progress.error) }
                    }
                }
            }
    }
}
