package com.example.agenticstarter.core.database

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.agenticstarter.core.database.dao.ChatMessageDao
import com.example.agenticstarter.core.database.entity.ChatMessageEntity

@Database(entities = [ChatMessageEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun chatMessageDao(): ChatMessageDao
}
