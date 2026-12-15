package com.example.agenticstarter.core.testing

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import com.example.agenticstarter.core.common.error.CoreError
import com.example.agenticstarter.core.common.error.DataSourceError
import com.example.agenticstarter.core.domain.engine.ChatEngine
import com.example.agenticstarter.core.domain.repository.ChatRepository
import com.example.agenticstarter.core.domain.repository.PaymentRepository
import com.example.agenticstarter.core.domain.repository.SettingsRepository
import com.example.agenticstarter.core.model.ChatMessage
import com.example.agenticstarter.core.model.ChatRole
import com.example.agenticstarter.core.model.Checkout
import com.example.agenticstarter.core.model.PaymentMethod
import com.example.agenticstarter.core.model.PaymentReceipt
import com.example.agenticstarter.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.map

// Fakes of domain ports, shared by every feature's tests.
// They beat mocks: real implementations, so tests read like usage.

class FakeChatRepository : ChatRepository {
    private val messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    var appendError: DataSourceError? = null
    var refreshError: DataSourceError? = null

    override fun observeMessages(): Flow<Either<DataSourceError, List<ChatMessage>>> = messages.map { it.right() }

    override suspend fun append(role: ChatRole, text: String): Either<DataSourceError, Unit> {
        appendError?.let { return it.left() }
        messages.value += ChatMessage(id = messages.value.size + 1L, role = role, text = text, createdAtMillis = 0L)
        return Unit.right()
    }

    override suspend fun refresh(): Either<DataSourceError, Unit> = refreshError?.left() ?: Unit.right()
}

/** Emits [tokens], then [error] as a final `Left` when set, like a real engine wrapped by ErrorHandler. */
class FakeChatEngine(private val tokens: List<String>, private val error: DataSourceError? = null) : ChatEngine {
    override fun streamReply(history: List<ChatMessage>): Flow<Either<DataSourceError, String>> =
        (tokens.map { it.right() } + listOfNotNull(error?.left())).asFlow()
}

class FakeSettingsRepository : SettingsRepository {
    private val mode = MutableStateFlow(ThemeMode.System)
    override val themeMode: Flow<ThemeMode> = mode
    var saveError: DataSourceError? = null

    override suspend fun setThemeMode(mode: ThemeMode): Either<DataSourceError, Unit> {
        saveError?.let { return it.left() }
        this.mode.value = mode
        return Unit.right()
    }
}

class FakePaymentRepository : PaymentRepository {
    var amountMinor = 49_000L
    var checkoutError: DataSourceError? = null
    var payError: DataSourceError? = null

    override suspend fun checkout(orderId: String): Either<DataSourceError, Checkout> = checkoutError?.left()
        ?: Checkout(orderId, amountMinor, "VND", listOf(PaymentMethod.Card, PaymentMethod.EWallet)).right()

    override suspend fun pay(orderId: String, method: PaymentMethod): Either<DataSourceError, PaymentReceipt> =
        payError?.left() ?: PaymentReceipt(orderId, "txn-$orderId").right()
}

val storageFull = CoreError.StorageFull()
