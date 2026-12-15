package com.example.agenticstarter.data.session

import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.emptyPreferences
import java.io.File
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreSessionStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val file by lazy { File(folder.root, "session.preferences_pb") }

    // The same corruption handler as the app's (SessionModule).
    private fun TestScope.store() = DataStoreSessionStore(
        PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            scope = backgroundScope,
        ) { file },
    )

    @Test
    fun `reads back the saved session`() = runTest {
        val store = store()
        val session = StoredSession("user-alice", "secret-token")

        store.saveSession(session)

        assertEquals(session, store.readSession())
    }

    @Test
    fun `clearing the session keeps the data owner`() = runTest {
        val store = store()
        store.saveSession(StoredSession("user-alice", "secret-token"))
        store.writeDataOwner("user-alice")

        store.clearSession()

        assertNull(store.readSession())
        assertEquals("user-alice", store.readDataOwner())
    }

    @Test
    fun `a corrupt file reads as signed out with no data owner`() = runTest {
        file.writeBytes(byteArrayOf(1, 2, 3, 4))
        val store = store()

        assertNull(store.readSession())
        assertNull(store.readDataOwner())
    }
}
