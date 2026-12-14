package com.example.agenticstarter.data.repository.impl

import com.example.agenticstarter.core.common.AppError
import com.example.agenticstarter.core.common.Outcome
import com.example.agenticstarter.data.local.dao.ChatMessageDao
import com.example.agenticstarter.data.local.entity.ChatMessageEntity
import com.example.agenticstarter.data.network.ChatNetworkDataSource
import com.example.agenticstarter.data.network.NetworkChatMessage
import com.example.agenticstarter.domain.model.ChatRole
import java.io.IOException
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

    private fun TestScope.repository() = ChatRepositoryImpl(dao, network, clock, appScope = backgroundScope)

    @Test
    fun `append stores locally with the clock time and pushes the snapshot`() = runTest {
        val repository = repository()

        repository.append(ChatRole.User, "hello")
        runCurrent()

        assertEquals(listOf("hello"), repository.observeMessages().first().map { it.text })
        assertEquals(NOW, dao.getAll().single().createdAtMillis)
        assertEquals(listOf(NetworkChatMessage("User", "hello", NOW)), network.saved)
    }

    @Test
    fun `failed push keeps the local message`() = runTest {
        network.fail = true
        val repository = repository()

        val result = repository.append(ChatRole.User, "hello")
        runCurrent()

        assertEquals(Outcome.Success(Unit), result)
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
    fun `refresh maps an IO failure to a network error`() = runTest {
        network.fail = true

        assertEquals(Outcome.Failure(AppError.Network), repository().refresh())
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
        var fail = false

        override suspend fun loadMessages(): List<NetworkChatMessage> {
            if (fail) throw IOException("offline")
            return saved
        }

        override suspend fun saveMessages(messages: List<NetworkChatMessage>) {
            if (fail) throw IOException("offline")
            saved = messages
        }
    }

    private companion object {
        const val NOW = 1_700_000_000_000L
    }
}
