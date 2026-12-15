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
    // So a token cannot reach a log by accident.
    override fun toString(): String = "StoredSession(userId=$userId)"
}

/**
 * The only copy of the session on the device, and the data owner: the id of the user the local data belongs to. The
 * owner outlives the session, so a sign-out whose clean-up failed is cleared again by the next user's sign-in.
 */
interface SessionStore {
    suspend fun readSession(): StoredSession?

    suspend fun saveSession(session: StoredSession)

    /** Removes the session, and the data owner when [forgetDataOwner], in one write: both or neither. */
    suspend fun clearSession(forgetDataOwner: Boolean)

    suspend fun readDataOwner(): String?

    suspend fun writeDataOwner(userId: String)
}

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SessionPreferences

/**
 * The session is encrypted with a key kept in the Android Keystore (Tink). A session that cannot be decrypted, such
 * as after a restore to another device, throws: SessionManager then treats the user as signed out.
 */
class EncryptedSessionStore @Inject constructor(
    @param:SessionPreferences private val preferences: DataStore<Preferences>,
    // Lazy: building the key touches the Keystore, which must not happen on the main thread.
    private val aead: dagger.Lazy<Aead>,
    private val json: Json,
) : SessionStore {
    override suspend fun readSession(): StoredSession? = preferences.data.first()[SESSION]?.let { encoded ->
        val plain = aead.get().decrypt(Base64.getDecoder().decode(encoded), ASSOCIATED_DATA)
        json.decodeFromString(StoredSession.serializer(), plain.decodeToString())
    }

    override suspend fun saveSession(session: StoredSession) {
        val plain = json.encodeToString(StoredSession.serializer(), session).encodeToByteArray()
        val encoded = Base64.getEncoder().encodeToString(aead.get().encrypt(plain, ASSOCIATED_DATA))
        preferences.edit { it[SESSION] = encoded }
    }

    override suspend fun clearSession(forgetDataOwner: Boolean) {
        preferences.edit {
            it.remove(SESSION)
            if (forgetDataOwner) it.remove(DATA_OWNER)
        }
    }

    override suspend fun readDataOwner(): String? = preferences.data.first()[DATA_OWNER]

    override suspend fun writeDataOwner(userId: String) {
        preferences.edit { it[DATA_OWNER] = userId }
    }

    private companion object {
        val SESSION = stringPreferencesKey("session")
        val DATA_OWNER = stringPreferencesKey("data_owner")

        // Binds the ciphertext to this use, so it cannot be swapped with another value encrypted by the same key.
        val ASSOCIATED_DATA = "session".encodeToByteArray()
    }
}
