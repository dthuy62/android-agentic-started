package com.example.agenticstarter.data.session

import com.example.agenticstarter.data.local.AppDatabase
import com.example.agenticstarter.domain.session.UserDataStore
import javax.inject.Inject

/** AppDatabase holds only user data, so every table, including ones added later, is cleared here. */
class AppDatabaseUserDataStore @Inject constructor(private val database: AppDatabase) : UserDataStore {
    override suspend fun clearUserData() = database.clearAllTables()
}
