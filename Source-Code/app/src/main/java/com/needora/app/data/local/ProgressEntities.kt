package com.needora.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_activities")
data class ActivityLogEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val timeLabel: String,
    val type: String,
    val createdAt: Long
)

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String?,
    val completedAt: String,
    val answers: String,
    val percentage: Int,
    val correctCount: Int,
    val totalQuestions: Int,
    val passed: Boolean,
    val status: String,
    val savedAt: Long
)

@Entity(tableName = "bookmarked_requests")
data class BookmarkedRequestEntity(
    @PrimaryKey val requestId: String,
    val savedAt: Long
)

@Entity(tableName = "progress_entries")
data class ProgressEntity(
    @PrimaryKey val key: String,
    val value: String,
    val updatedAt: Long
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val category: String,
    val title: String,
    val body: String,
    val createdAt: String,
    val targetRoute: String?,
    val isRead: Boolean,
    val savedAt: Long
)

@Entity(tableName = "cached_requests")
data class CachedRequestEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val neighborhood: String,
    val budgetLabel: String,
    val urgency: String,
    val isBookmarked: Boolean,
    val isCompleted: Boolean,
    val postedBy: String,
    val isMine: Boolean,
    val status: String,
    val priorityReason: String,
    val submittedDateLabel: String,
    val statusHistoryEncoded: String,
    val reviewStatus: String,
    val reviewedBy: String,
    val reviewNote: String,
    val updatedAt: Long
)
