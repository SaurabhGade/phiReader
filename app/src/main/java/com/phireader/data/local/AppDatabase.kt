package com.phireader.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.phireader.data.local.dao.BookDao
import com.phireader.data.local.dao.PreferencesDao
import com.phireader.data.local.entity.BookEntity
import com.phireader.data.local.entity.UserPreferencesEntity

@Database(
    entities = [BookEntity::class, UserPreferencesEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun preferencesDao(): PreferencesDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "phireader_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
