package com.example.agenticstarter.data.session

import com.example.agenticstarter.data.error.ErrorHandler
import com.example.agenticstarter.data.network.AuthGateway
import com.example.agenticstarter.data.network.NetworkSession
import com.example.agenticstarter.domain.session.SessionState
import com.example.agenticstarter.domain.session.UserDataStore
import com.example.agenticstarter.domain.session.UserId
import com.example.agenticstarter.testing.FakeErrorReporter
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionManagerImplTest {
    private val store = FakeSessionStore()
    private val database = RecordingStore()
    private val cache = RecordingStore()
    private val gateway = FakeGateway()

    private fun TestScope.manager(stores: Set<UserDataStore> = setOf(database, cache)): SessionManagerImpl {
        val userScope = CoroutineScope(SupervisorJob() + StandardTestDispatcher(testScheduler))
        this@SessionManagerImplTest.userScope = userScope
        return SessionManagerImpl(gateway, store, stores, userScope, backgroundScope, ErrorHandler(FakeErrorReporter()))
            .also { runCurrent() }
    }

    private lateinit var userScope: CoroutineScope

    @Test
    fun `restores the stored session at start`() = runTest {
        store.session = StoredSession("user-alice", "token")
        store.owner = "user-alice"

        assertEquals(SessionState.Active(UserId("user-alice")), manager().state.value)
        assertEquals(0, database.clears)
    }

    @Test
    fun `starts signed out when nothing is stored`() = runTest {
        assertEquals(SessionState.SignedOut(), manager().state.value)
    }

    @Test
    fun `signing in stores the session and owns the local data`() = runTest {
        val manager = manager()

        assertTrue(manager.signIn("alice").isRight())

        assertEquals(SessionState.Active(UserId("user-alice")), manager.state.value)
        assertEquals("user-alice", store.session?.userId)
        assertEquals("user-alice", store.owner)
    }

    @Test
    fun `signing out clears every store and the session`() = runTest {
        val manager = manager()
        manager.signIn("alice")
        database.clears = 0
        cache.clears = 0

        manager.signOut()

        assertEquals(SessionState.SignedOut(expired = false), manager.state.value)
        assertEquals(1, database.clears)
        assertEquals(1, cache.clears)
        assertNull(store.session)
        assertNull(store.owner)
    }

    @Test
    fun `an expired session clears like a sign-out and says it expired`() = runTest {
        val manager = manager()
        manager.signIn("alice")
        database.clears = 0

        manager.expire()

        assertEquals(SessionState.SignedOut(expired = true), manager.state.value)
        assertEquals(1, database.clears)
    }

    @Test
    fun `signing in as the user who owns the data keeps it`() = runTest {
        store.owner = "user-alice"
        val manager = manager()

        manager.signIn("alice")

        assertEquals(0, database.clears)
    }

    @Test
    fun `signing in as someone else clears the previous user's data`() = runTest {
        store.owner = "user-alice"
        val manager = manager()

        manager.signIn("bob")

        assertEquals(1, database.clears)
        assertEquals("user-bob", store.owner)
    }

    @Test
    fun `a failing store does not stop the others, and the next user clears again`() = runTest {
        val manager = manager()
        manager.signIn("alice")
        database.clears = 0
        cache.failing = true

        manager.signOut()

        assertEquals(SessionState.SignedOut(expired = false), manager.state.value)
        assertEquals(1, database.clears)
        assertEquals("user-alice", store.owner)

        cache.failing = false
        manager.signIn("bob")
        assertEquals(2, database.clears)
    }

    @Test
    fun `signing out cancels work in the user scope`() = runTest {
        val manager = manager()
        manager.signIn("alice")
        val work = userScope.launch { awaitCancellation() }
        runCurrent()

        manager.signOut()

        assertTrue(work.isCancelled)
    }

    @Test
    fun `a failed sign-in stays signed out and keeps the local data`() = runTest {
        store.owner = "user-alice"
        gateway.failing = true
        val manager = manager()

        assertTrue(manager.signIn("bob").isLeft())

        assertEquals(SessionState.SignedOut(), manager.state.value)
        assertEquals(0, database.clears)
    }

    @Test
    fun `a sign-in waits for a sign-out that is still clearing`() = runTest {
        val manager = manager()
        manager.signIn("alice")
        database.gate = CompletableDeferred()

        launch { manager.signOut() }
        val signIn = launch { manager.signIn("bob") }
        runCurrent()
        assertEquals(SessionState.Active(UserId("user-alice")), manager.state.value)
        assertTrue(signIn.isActive)

        database.gate?.complete(Unit)
        signIn.join()
        assertEquals(SessionState.Active(UserId("user-bob")), manager.state.value)
    }
}

private class FakeSessionStore : SessionStore {
    var session: StoredSession? = null
    var owner: String? = null

    override suspend fun read() = session

    override suspend fun save(session: StoredSession) {
        this.session = session
    }

    override suspend fun clear() {
        session = null
    }

    override suspend fun dataOwner() = owner

    override suspend fun setDataOwner(userId: String?) {
        owner = userId
    }
}

private class RecordingStore : UserDataStore {
    var clears = 0
    var failing = false
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun clearUserData() {
        gate?.await()
        if (failing) throw IOException("disk")
        clears++
    }
}

private class FakeGateway : AuthGateway {
    var failing = false

    override suspend fun signIn(username: String): NetworkSession {
        if (failing) throw IOException("offline")
        return NetworkSession("user-$username", "token-$username")
    }
}
