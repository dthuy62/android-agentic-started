package com.example.agenticstarter.domain.session

/**
 * Anything that keeps a user's data outside the user database: a cache in memory, files, an SDK given the user id.
 * Bind each one with `@Binds @IntoSet` (a Konsist test checks it); [SessionManager] clears them all when the user
 * id changes and waits for them before the next user can sign in. Tables in AppDatabase need nothing: the whole
 * database is user data and is cleared as one store.
 */
interface UserDataStore {
    suspend fun clearUserData()
}
