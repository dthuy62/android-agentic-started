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
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

@OptIn(ExperimentalCoroutinesApi::class)
class SessionManagerImplTest {
    private val sessionStore = InMemorySessionStore()
    private val database = RecordingUserDataStore()
    private val cache = RecordingUserDataStore()
    private val gateway = ScriptedAuthGateway()

    private fun TestScope.manager(
        stores: Set<UserDataStore> = setOf(database, cache),
        restored: Boolean = true,
    ): SessionManagerImpl {
        val userScope = CoroutineScope(SupervisorJob() + StandardTestDispatcher(testScheduler))
        this@SessionManagerImplTest.userScope = userScope
        val errors = ErrorHandler(FakeErrorReporter())
        return SessionManagerImpl(gateway, sessionStore, stores, userScope, backgroundScope, errors)
            .also { if (restored) runCurrent() }
    }

    private lateinit var userScope: CoroutineScope

    @Test
    fun `restores the stored session at start`() = runTest {
        sessionStore.session = StoredSession("user-alice", "token")
        sessionStore.dataOwner = "user-alice"

        assertEquals(SessionState.Active(UserId("user-alice")), manager().state.value)
        assertEquals(0, database.clears)
    }

    @Test
    fun `a sign-out asked for before the restore ends the restored session`() = runTest {
        sessionStore.session = StoredSession("user-alice", "token")
        sessionStore.dataOwner = "user-alice"
        val manager = manager(restored = false)

        manager.signOut()

        assertEquals(SessionState.SignedOut(expired = false), manager.state.value)
        assertNull(sessionStore.session)
        assertEquals(1, database.clears)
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
        assertEquals("user-alice", sessionStore.session?.userId)
        assertEquals("user-alice", sessionStore.dataOwner)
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
        assertNull(sessionStore.session)
        assertNull(sessionStore.dataOwner)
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
        sessionStore.dataOwner = "user-alice"
        val manager = manager()

        manager.signIn("alice")

        assertEquals(0, database.clears)
    }

    @Test
    fun `signing in as someone else clears the previous user's data`() = runTest {
        sessionStore.dataOwner = "user-alice"
        val manager = manager()

        manager.signIn("bob")

        assertEquals(1, database.clears)
        assertEquals("user-bob", sessionStore.dataOwner)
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
        assertEquals("user-alice", sessionStore.dataOwner)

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
        sessionStore.dataOwner = "user-alice"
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

private class InMemorySessionStore : SessionStore {
    var session: StoredSession? = null
    var dataOwner: String? = null

    override suspend fun readSession() = session

    override suspend fun saveSession(session: StoredSession) {
        this.session = session
    }

    override suspend fun clearSession(forgetDataOwner: Boolean) {
        session = null
        if (forgetDataOwner) dataOwner = null
    }

    override suspend fun readDataOwner() = dataOwner

    override suspend fun writeDataOwner(userId: String) {
        dataOwner = userId
    }
}

private class RecordingUserDataStore : UserDataStore {
    var clears = 0
    var failing = false
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun clearUserData() {
        gate?.await()
        if (failing) throw IOException("disk")
        clears++
    }
}

private class ScriptedAuthGateway : AuthGateway {
    var failing = false

    override suspend fun signIn(username: String): NetworkSession {
        if (failing) throw IOException("offline")
        return NetworkSession("user-$username", "token-$username")
    }
}
