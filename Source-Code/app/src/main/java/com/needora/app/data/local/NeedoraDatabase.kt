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
        NotificationEntity::class,
        CachedRequestEntity::class
    ],
    version = 3,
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

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cached_requests (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        category TEXT NOT NULL,
                        neighborhood TEXT NOT NULL,
                        budgetLabel TEXT NOT NULL,
                        urgency TEXT NOT NULL,
                        isBookmarked INTEGER NOT NULL,
                        isCompleted INTEGER NOT NULL,
                        postedBy TEXT NOT NULL,
                        isMine INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        priorityReason TEXT NOT NULL,
                        submittedDateLabel TEXT NOT NULL,
                        statusHistoryEncoded TEXT NOT NULL,
                        reviewStatus TEXT NOT NULL,
                        reviewedBy TEXT NOT NULL,
                        reviewNote TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL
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
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { INSTANCE = it }
            }
    }
}
