package com.example.agenticstarter.data.session

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.PredefinedAeadParameters
import java.io.File
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class EncryptedSessionStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val file by lazy { File(folder.root, "session.preferences_pb") }

    private fun TestScope.preferences() = PreferenceDataStoreFactory.create(scope = backgroundScope) { file }

    private fun TestScope.store(aead: Aead = newAead()) = EncryptedSessionStore(preferences(), { aead }, Json)

    @Test
    fun `reads back the saved session`() = runTest {
        val store = store()
        val session = StoredSession("user-alice", "secret-token")

        store.saveSession(session)

        assertEquals(session, store.readSession())
    }

    @Test
    fun `never writes the token in plain text`() = runTest {
        store().saveSession(StoredSession("user-alice", "secret-token"))

        assertFalse("secret-token" in file.readBytes().decodeToString())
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
    fun `a session saved with another key cannot be read`() = runTest {
        // One DataStore per file, as in the app; only the key differs.
        val preferences = preferences()
        EncryptedSessionStore(preferences, { newAead() }, Json).saveSession(StoredSession("user-alice", "secret-token"))

        val error = runCatching {
            EncryptedSessionStore(preferences, { newAead() }, Json).readSession()
        }.exceptionOrNull()

        assertTrue(SessionErrorMapper.map(error!!) is SessionError.Unreadable)
    }

    private fun newAead(): Aead {
        AeadConfig.register()
        return KeysetHandle.newBuilder()
            .addEntry(
                KeysetHandle.generateEntryFromParameters(
                    PredefinedAeadParameters.AES256_GCM,
                ).withRandomId().makePrimary(),
            )
            .build()
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }
}
