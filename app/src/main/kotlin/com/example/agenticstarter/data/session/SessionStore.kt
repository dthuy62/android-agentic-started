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

    suspend fun clearSession()

    suspend fun readDataOwner(): String?

    suspend fun writeDataOwner(userId: String)

    suspend fun clearDataOwner()
}

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SessionPreferences

/**
 * The session is encrypted with a key kept in the Android Keystore (Tink). A session that cannot be decrypted, such
 * as after a restore to another device, throws: SessionManager then removes it and treats the user as signed out.
 */
class EncryptedSessionStore @Inject constructor(
    @param:SessionPreferences private val preferences: DataStore<Preferences>,
    // Lazy: building the key touches the Keystore, which must not happen on the main thread.
    private val aead: dagger.Lazy<Aead>,
    private val json: Json,
) : SessionStore {
    override suspend fun readSession(): StoredSession? =
        preferences.data.first()[Keys.ENCRYPTED_SESSION]?.let { encoded ->
            val plain = aead.get().decrypt(Base64.getDecoder().decode(encoded), SESSION_ENCRYPTION_CONTEXT)
            json.decodeFromString(StoredSession.serializer(), plain.decodeToString())
        }

    override suspend fun saveSession(session: StoredSession) {
        val plain = json.encodeToString(StoredSession.serializer(), session).encodeToByteArray()
        val encoded = Base64.getEncoder().encodeToString(aead.get().encrypt(plain, SESSION_ENCRYPTION_CONTEXT))
        preferences.edit { it[Keys.ENCRYPTED_SESSION] = encoded }
    }

    override suspend fun clearSession() {
        preferences.edit { it.remove(Keys.ENCRYPTED_SESSION) }
    }

    override suspend fun readDataOwner(): String? = preferences.data.first()[Keys.DATA_OWNER_USER_ID]

    override suspend fun writeDataOwner(userId: String) {
        preferences.edit { it[Keys.DATA_OWNER_USER_ID] = userId }
    }

    override suspend fun clearDataOwner() {
        preferences.edit { it.remove(Keys.DATA_OWNER_USER_ID) }
    }

    /** The two entries of the session file. Their names are stored on disk: renaming one signs everyone out. */
    private object Keys {
        /** The session, encrypted: it holds the access token. */
        val ENCRYPTED_SESSION = stringPreferencesKey("session")

        /** The id of the user the local data belongs to, in plain text. Outlives the session (see [SessionStore]). */
        val DATA_OWNER_USER_ID = stringPreferencesKey("data_owner")
    }

    private companion object {
        /**
         * AEAD associated data: a label checked on decryption, never stored. A value encrypted with the same key for
         * another purpose fails to decrypt here, so it cannot be passed off as a session.
         */
        val SESSION_ENCRYPTION_CONTEXT = "session".encodeToByteArray()
    }
}
