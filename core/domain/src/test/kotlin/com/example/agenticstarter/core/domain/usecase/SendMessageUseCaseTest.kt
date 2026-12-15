package com.example.agenticstarter.core.domain.usecase

import arrow.core.Either
import com.example.agenticstarter.core.common.error.CoreError
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.domain.engine.ChatEngine
import com.example.agenticstarter.core.model.ChatMessage
import com.example.agenticstarter.core.testing.FakeChatEngine
import com.example.agenticstarter.core.testing.FakeChatRepository
import com.example.agenticstarter.core.testing.TestDispatchers
import com.example.agenticstarter.core.testing.storageFull
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SendMessageUseCaseTest {
    private val repository = FakeChatRepository()
    private val dispatchers = TestDispatchers(UnconfinedTestDispatcher())

    private fun texts() = repository.observeMessages()

    @Test
    fun `streams the reply and stores both turns`() = runTest {
        val useCase = SendMessageUseCase(repository, FakeChatEngine(listOf("Hi", " there")), dispatchers)

        val progress = useCase("hello").toList()

        assertEquals(
            listOf(ReplyProgress.Streaming("Hi"), ReplyProgress.Streaming("Hi there"), ReplyProgress.Done),
            progress,
        )
        assertEquals(listOf("hello", "Hi there"), texts().first().getOrNull()?.map { it.text })
    }

    @Test
    fun `storage failure stops before the engine runs`() = runTest {
        repository.appendError = storageFull
        var engineCalled = false
        val engine = object : ChatEngine {
            override fun streamReply(history: List<ChatMessage>): Flow<Either<DataSourceError, String>> =
                flow { engineCalled = true }
        }

        val progress = SendMessageUseCase(repository, engine, dispatchers)("hello").toList()

        assertEquals(listOf(ReplyProgress.Failed(storageFull)), progress)
        assertFalse(engineCalled)
    }

    @Test
    fun `engine failure after some tokens fails without storing a partial reply`() = runTest {
        val offline = CoreError.NetworkUnavailable()
        val engine = FakeChatEngine(listOf("Hi"), error = offline)

        val progress = SendMessageUseCase(repository, engine, dispatchers)("hello").toList()

        assertEquals(listOf(ReplyProgress.Streaming("Hi"), ReplyProgress.Failed(offline)), progress)
        assertEquals(listOf("hello"), texts().first().getOrNull()?.map { it.text })
    }
}
