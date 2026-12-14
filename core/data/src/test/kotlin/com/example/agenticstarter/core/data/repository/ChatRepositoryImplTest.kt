package com.example.agenticstarter.core.data.repository

import arrow.core.left
import arrow.core.right
import com.example.agenticstarter.core.common.error.CoreError
import com.example.agenticstarter.core.data.error.ErrorHandler
import com.example.agenticstarter.core.data.error.FakeErrorReporter
import com.example.agenticstarter.core.database.dao.ChatMessageDao
import com.example.agenticstarter.core.database.entity.ChatMessageEntity
import com.example.agenticstarter.core.model.ChatRole
import com.example.agenticstarter.core.network.ChatNetworkDataSource
import com.example.agenticstarter.core.network.NetworkChatMessage
import java.io.IOException
import java.net.ConnectException
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ChatRepositoryImplTest {
    private val dao = FakeChatMessageDao()
    private val network = FakeNetwork()
    private val clock = object : Clock {
        override fun now() = Instant.fromEpochMilliseconds(NOW)
    }

    private val reporter = FakeErrorReporter()

    private fun TestScope.repository() =
        ChatRepositoryImpl(dao, network, clock, ErrorHandler(reporter), appScope = backgroundScope)

    @Test
    fun `append stores locally with the clock time and pushes the snapshot`() = runTest {
        val repository = repository()

        repository.append(ChatRole.User, "hello")
        runCurrent()

        assertEquals(listOf("hello"), repository.observeMessages().first().getOrNull()?.map { it.text })
        assertEquals(NOW, dao.getAll().single().createdAtMillis)
        assertEquals(listOf(NetworkChatMessage("User", "hello", NOW)), network.saved)
    }

    @Test
    fun `failed push keeps the local message`() = runTest {
        network.failure = ConnectException("offline")
        val repository = repository()

        val result = repository.append(ChatRole.User, "hello")
        runCurrent()

        assertEquals(Unit.right(), result)
        assertEquals(1, dao.count())
    }

    @Test
    fun `refresh restores from the backend when the device is empty`() = runTest {
        network.saved = listOf(NetworkChatMessage("Assistant", "from backup", 1L))

        repository().refresh()

        assertEquals(listOf("from backup"), dao.getAll().map { it.text })
    }

    @Test
    fun `refresh drops backend rows with an unknown role`() = runTest {
        network.saved = listOf(NetworkChatMessage("Admin", "bad", 1L), NetworkChatMessage("User", "good", 2L))

        repository().refresh()

        assertEquals(listOf("good"), dao.getAll().map { it.text })
    }

    @Test
    fun `refresh never overwrites local messages`() = runTest {
        dao.insert(ChatMessageEntity(role = "User", text = "local", createdAtMillis = 1L))
        network.saved = listOf(NetworkChatMessage("Assistant", "remote", 2L))

        repository().refresh()

        assertEquals(listOf("local"), dao.getAll().map { it.text })
    }

    @Test
    fun `refresh maps any IO failure of the network call to NetworkUnavailable without reporting it`() = runTest {
        network.failure = IOException("unexpected end of stream")

        val result = repository().refresh()

        assertEquals(CoreError.NetworkUnavailable(network.failure).left(), result)
        assertEquals(emptyList<Throwable>(), reporter.reported)
    }

    @Test
    fun `a bug in the network call is Unexpected and reported`() = runTest {
        network.failure = IllegalStateException("bug")

        val result = repository().refresh()

        assertEquals(CoreError.Unexpected(network.failure).left(), result)
        assertEquals(listOf(network.failure), reporter.reported)
    }

    private class FakeChatMessageDao : ChatMessageDao {
        private val rows = MutableStateFlow<List<ChatMessageEntity>>(emptyList())

        override fun observeAll(): Flow<List<ChatMessageEntity>> = rows

        override suspend fun getAll() = rows.value

        override suspend fun count() = rows.value.size

        override suspend fun insert(message: ChatMessageEntity): Long {
            val id = rows.value.size + 1L
            rows.value += message.copy(id = id)
            return id
        }

        override suspend fun insertAll(messages: List<ChatMessageEntity>) = messages.forEach { insert(it) }

        override suspend fun clear() {
            rows.value = emptyList()
        }
    }

    private class FakeNetwork : ChatNetworkDataSource {
        var saved = emptyList<NetworkChatMessage>()
        var failure: Exception? = null

        override suspend fun loadMessages(): List<NetworkChatMessage> {
            failure?.let { throw it }
            return saved
        }

        override suspend fun saveMessages(messages: List<NetworkChatMessage>) {
            failure?.let { throw it }
            saved = messages
        }
    }

    private companion object {
        const val NOW = 1_700_000_000_000L
    }
}
