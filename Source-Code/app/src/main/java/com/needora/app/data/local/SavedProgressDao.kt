package com.needora.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedProgressDao {

    @Query("SELECT * FROM user_activities ORDER BY createdAt DESC LIMIT 40")
    fun observeActivities(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: ActivityLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivities(activities: List<ActivityLogEntity>)

    @Query("DELETE FROM user_activities")
    suspend fun clearActivities()

    @Query("SELECT * FROM quiz_results ORDER BY savedAt DESC LIMIT 30")
    fun observeQuizResults(): Flow<List<QuizResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizResult(result: QuizResultEntity)

    @Query("DELETE FROM quiz_results")
    suspend fun clearQuizResults()

    @Query("SELECT * FROM bookmarked_requests ORDER BY savedAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkedRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkedRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmarks(bookmarks: List<BookmarkedRequestEntity>)

    @Query("DELETE FROM bookmarked_requests WHERE requestId = :requestId")
    suspend fun deleteBookmark(requestId: String)

    @Query("DELETE FROM bookmarked_requests")
    suspend fun clearBookmarks()

    @Query("SELECT * FROM progress_entries")
    fun observeProgress(): Flow<List<ProgressEntity>>

    @Query("SELECT value FROM progress_entries WHERE key = :key")
    suspend fun getProgressValue(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(entry: ProgressEntity)

    @Query("DELETE FROM progress_entries WHERE key = :key")
    suspend fun deleteProgress(key: String)

    @Query("SELECT * FROM notifications ORDER BY savedAt DESC LIMIT 60")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: String)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteNotification(id: String)

    @Query("DELETE FROM notifications")
    suspend fun clearNotifications()

    @Query("SELECT * FROM cached_requests ORDER BY updatedAt DESC")
    fun observeCachedRequests(): Flow<List<CachedRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedRequest(request: CachedRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedRequests(requests: List<CachedRequestEntity>)
}
