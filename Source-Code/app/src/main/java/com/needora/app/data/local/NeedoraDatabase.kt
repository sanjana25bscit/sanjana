package com.needora.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ActivityLogEntity::class,
        QuizResultEntity::class,
        BookmarkedRequestEntity::class,
        ProgressEntity::class,
        NotificationEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class NeedoraDatabase : RoomDatabase() {

    abstract fun savedProgressDao(): SavedProgressDao

    companion object {
        @Volatile
        private var INSTANCE: NeedoraDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS notifications (
                        id TEXT NOT NULL PRIMARY KEY,
                        category TEXT NOT NULL,
                        title TEXT NOT NULL,
                        body TEXT NOT NULL,
                        createdAt TEXT NOT NULL,
                        targetRoute TEXT,
                        isRead INTEGER NOT NULL,
                        savedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): NeedoraDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NeedoraDatabase::class.java,
                    "needora_saved_progress.db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
    }
}
