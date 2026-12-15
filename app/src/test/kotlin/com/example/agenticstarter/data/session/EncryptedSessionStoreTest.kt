package com.example.agenticstarter.data.session

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import java.io.File
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class EncryptedSessionStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val file by lazy { File(folder.root, "session.preferences_pb") }

    private fun TestScope.store(aead: Aead = newAead()) = EncryptedSessionStore(
        PreferenceDataStoreFactory.create(scope = backgroundScope) { file },
        { aead },
        Json,
    )

    @Test
    fun `reads back the saved session`() = runTest {
        val store = store()
        val session = StoredSession("user-alice", "secret-token")

        store.save(session)

        assertEquals(session, store.read())
    }

    @Test
    fun `never writes the token in plain text`() = runTest {
        store().save(StoredSession("user-alice", "secret-token"))

        assertFalse("secret-token" in file.readBytes().decodeToString())
    }

    @Test
    fun `clearing removes the session but keeps the data owner`() = runTest {
        val store = store()
        store.save(StoredSession("user-alice", "secret-token"))
        store.setDataOwner("user-alice")

        store.clear()

        assertNull(store.read())
        assertEquals("user-alice", store.dataOwner())
    }

    private fun newAead(): Aead {
        AeadConfig.register()
        return KeysetHandle.generateNew(KeyTemplates.get("AES256_GCM"))
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }
}
