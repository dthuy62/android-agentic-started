package com.example.agenticstarter.core.data.repository

import arrow.core.Either
import com.example.agenticstarter.core.common.ApplicationScope
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.data.error.ErrorHandler
import com.example.agenticstarter.core.data.error.NetworkErrorMapper
import com.example.agenticstarter.core.database.dao.ChatMessageDao
import com.example.agenticstarter.core.database.entity.ChatMessageEntity
import com.example.agenticstarter.core.domain.repository.ChatRepository
import com.example.agenticstarter.core.model.ChatMessage
import com.example.agenticstarter.core.model.ChatRole
import com.example.agenticstarter.core.network.ChatNetworkDataSource
import com.example.agenticstarter.core.network.NetworkChatMessage
import javax.inject.Inject
import kotlin.time.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Offline-first: Room is the source of truth and the UI only ever reads Room. The backend is a copy:
 * every write is pushed after it is stored, and [refresh] restores from it only when the device has nothing.
 */
class ChatRepositoryImpl @Inject constructor(
    private val dao: ChatMessageDao,
    private val network: ChatNetworkDataSource,
    private val clock: Clock,
    private val errors: ErrorHandler,
    @param:ApplicationScope private val appScope: CoroutineScope,
) : ChatRepository {
    override fun observeMessages(): Flow<Either<DataSourceError, List<ChatMessage>>> =
        errors.runCatchingStream(dao.observeAll().map { list -> list.map { it.toDomain() } })

    override suspend fun append(role: ChatRole, text: String): Either<DataSourceError, Unit> = errors.runCatching {
        val now = clock.now().toEpochMilliseconds()
        dao.insert(ChatMessageEntity(role = role.name, text = text, createdAtMillis = now))
    }.map { pushToNetwork() }

    override suspend fun refresh(): Either<DataSourceError, Unit> = errors.runCatching(NetworkErrorMapper) {
        if (dao.count() == 0) dao.insertAll(network.loadMessages().mapNotNull { it.toEntityOrNull() })
    }

    // Runs in the app scope so leaving the screen does not cancel it. A failed push is retried by the next write,
    // which sends the whole snapshot again; the local copy is never at risk.
    private fun pushToNetwork() {
        appScope.launch {
            errors.runCatching(NetworkErrorMapper) { network.saveMessages(dao.getAll().map { it.toNetwork() }) }
                .onLeft { Timber.w("Chat sync failed: %s", it.code) }
        }
    }
}

private fun ChatMessageEntity.toDomain() =
    ChatMessage(id = id, role = ChatRole.valueOf(role), text = text, createdAtMillis = createdAtMillis)

private fun ChatMessageEntity.toNetwork() =
    NetworkChatMessage(role = role, text = text, createdAtMillis = createdAtMillis)

// Server data is untrusted: an unknown role would crash ChatRole.valueOf when Room is read, so drop that row here.
private fun NetworkChatMessage.toEntityOrNull() = ChatRole.entries.firstOrNull { it.name == role }
    ?.let { ChatMessageEntity(role = it.name, text = text, createdAtMillis = createdAtMillis) }
