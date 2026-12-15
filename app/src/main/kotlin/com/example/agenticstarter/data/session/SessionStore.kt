package com.example.agenticstarter.data.session

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import javax.inject.Inject
import javax.inject.Qualifier
import kotlinx.coroutines.flow.first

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
 * The session in app-private storage, not encrypted: other apps cannot read it, and `data_extraction_rules.xml` keeps
 * it out of backups and device transfers. An app that must protect it on a rooted device encrypts it behind this
 * interface (docs/module-guides.md, "Encrypt the session"). A corrupt file reads as empty: signed out.
 */
class DataStoreSessionStore @Inject constructor(
    @param:SessionPreferences private val preferences: DataStore<Preferences>,
) : SessionStore {
    override suspend fun readSession(): StoredSession? {
        val stored = preferences.data.first()
        val userId = stored[Keys.USER_ID]
        val accessToken = stored[Keys.ACCESS_TOKEN]
        return if (userId != null && accessToken != null) StoredSession(userId, accessToken) else null
    }

    override suspend fun saveSession(session: StoredSession) {
        preferences.edit {
            it[Keys.USER_ID] = session.userId
            it[Keys.ACCESS_TOKEN] = session.accessToken
        }
    }

    override suspend fun clearSession() {
        preferences.edit {
            it.remove(Keys.USER_ID)
            it.remove(Keys.ACCESS_TOKEN)
        }
    }

    override suspend fun readDataOwner(): String? = preferences.data.first()[Keys.DATA_OWNER_USER_ID]

    override suspend fun writeDataOwner(userId: String) {
        preferences.edit { it[Keys.DATA_OWNER_USER_ID] = userId }
    }

    override suspend fun clearDataOwner() {
        preferences.edit { it.remove(Keys.DATA_OWNER_USER_ID) }
    }

    /** The entries of the session file. Their names are stored on disk: renaming one signs everyone out. */
    private object Keys {
        /** The signed-in user; with [ACCESS_TOKEN] it is the session. */
        val USER_ID = stringPreferencesKey("user_id")
        val ACCESS_TOKEN = stringPreferencesKey("access_token")

        /** The id of the user the local data belongs to. Outlives the session (see [SessionStore]). */
        val DATA_OWNER_USER_ID = stringPreferencesKey("data_owner")
    }
}
