package com.needora.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ActivityLogEntity::class,
        QuizResultEntity::class,
        BookmarkedRequestEntity::class,
        ProgressEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NeedoraDatabase : RoomDatabase() {

    abstract fun savedProgressDao(): SavedProgressDao

    companion object {
        @Volatile
        private var INSTANCE: NeedoraDatabase? = null

        fun getInstance(context: Context): NeedoraDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NeedoraDatabase::class.java,
                    "needora_saved_progress.db"
                ).build().also { INSTANCE = it }
            }
    }
}
