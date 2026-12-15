package com.example.agenticstarter.data.session

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.crypto.tink.Aead
import java.util.Base64
import javax.inject.Inject
import javax.inject.Qualifier
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class StoredSession(val userId: String, val accessToken: String) {
    override fun toString(): String = "StoredSession(userId=$userId)"
}

/** The only copy of the session on the device, and the id of the user the local data belongs to. */
interface SessionStore {
    suspend fun read(): StoredSession?

    suspend fun save(session: StoredSession)

    suspend fun clear()

    /** Kept after sign-out when clearing failed, so the next sign-in of someone else clears again. */
    suspend fun dataOwner(): String?

    suspend fun setDataOwner(userId: String?)
}

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SessionPreferences

/**
 * The session is encrypted with a key kept in the Android Keystore (Tink). A session that cannot be decrypted, such
 * as after a restore to another device, throws: SessionManager then treats the user as signed out.
 */
class EncryptedSessionStore @Inject constructor(
    @param:SessionPreferences private val store: DataStore<Preferences>,
    // Lazy: building the key touches the Keystore, which must not happen on the main thread.
    private val aead: dagger.Lazy<Aead>,
    private val json: Json,
) : SessionStore {
    override suspend fun read(): StoredSession? = store.data.first()[SESSION]?.let { encoded ->
        val plain = aead.get().decrypt(Base64.getDecoder().decode(encoded), ASSOCIATED_DATA)
        json.decodeFromString(StoredSession.serializer(), plain.decodeToString())
    }

    override suspend fun save(session: StoredSession) {
        val plain = json.encodeToString(StoredSession.serializer(), session).encodeToByteArray()
        val encoded = Base64.getEncoder().encodeToString(aead.get().encrypt(plain, ASSOCIATED_DATA))
        store.edit { it[SESSION] = encoded }
    }

    override suspend fun clear() {
        store.edit { it.remove(SESSION) }
    }

    override suspend fun dataOwner(): String? = store.data.first()[DATA_OWNER]

    override suspend fun setDataOwner(userId: String?) {
        store.edit { if (userId == null) it.remove(DATA_OWNER) else it[DATA_OWNER] = userId }
    }

    private companion object {
        val SESSION = stringPreferencesKey("session")
        val DATA_OWNER = stringPreferencesKey("data_owner")

        // Binds the ciphertext to this use, so it cannot be swapped with another value encrypted by the same key.
        val ASSOCIATED_DATA = "session".encodeToByteArray()
    }
}
