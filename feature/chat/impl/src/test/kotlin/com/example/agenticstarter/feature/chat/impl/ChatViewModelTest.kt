package com.example.agenticstarter.feature.chat.impl

import com.example.agenticstarter.core.common.error.CoreError
import com.example.agenticstarter.core.domain.usecase.ObserveMessagesUseCase
import com.example.agenticstarter.core.domain.usecase.SendMessageUseCase
import com.example.agenticstarter.core.testing.FakeChatEngine
import com.example.agenticstarter.core.testing.FakeChatRepository
import com.example.agenticstarter.core.testing.MainDispatcherRule
import com.example.agenticstarter.core.testing.TestDispatchers
import com.example.agenticstarter.core.testing.storageFull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = FakeChatRepository()

    private fun viewModel(tokens: List<String> = listOf("Hi", " there")) = ChatViewModel(
        observeMessages = ObserveMessagesUseCase(repository),
        sendMessage = SendMessageUseCase(repository, FakeChatEngine(tokens), TestDispatchers(mainRule.dispatcher)),
        repository = repository,
    )

    @Test
    fun `send stores the user turn and the streamed assistant turn`() = runTest {
        val vm = viewModel()

        vm.onIntent(ChatIntent.InputChanged("hello"))
        vm.onIntent(ChatIntent.SendClicked)

        val state = vm.state.value
        assertEquals(listOf("hello", "Hi there"), state.messages.map { it.text })
        assertEquals("", state.input)
        assertNull(state.streamingText)
        assertNull(state.error)
    }

    @Test
    fun `failed restore on open shows a network error`() = runTest {
        repository.refreshError = CoreError.NetworkUnavailable()

        assertEquals(CoreError.NetworkUnavailable(), viewModel().state.value.error)
    }

    @Test
    fun `blank input is ignored`() = runTest {
        val vm = viewModel()

        vm.onIntent(ChatIntent.InputChanged("   "))
        vm.onIntent(ChatIntent.SendClicked)

        assertTrue(vm.state.value.messages.isEmpty())
    }

    @Test
    fun `storage failure is surfaced as error and streaming stops`() = runTest {
        repository.appendError = storageFull
        val vm = viewModel()

        vm.onIntent(ChatIntent.InputChanged("hello"))
        vm.onIntent(ChatIntent.SendClicked)

        assertEquals(storageFull, vm.state.value.error)
        assertNull(vm.state.value.streamingText)
    }

    @Test
    fun `dismissing the error clears it`() = runTest {
        repository.appendError = storageFull
        val vm = viewModel()
        vm.onIntent(ChatIntent.InputChanged("hello"))
        vm.onIntent(ChatIntent.SendClicked)

        vm.onIntent(ChatIntent.ErrorDismissed)

        assertNull(vm.state.value.error)
    }
}
