package com.needora.app.data.repository

import com.needora.app.data.local.ActivityLogEntity
import com.needora.app.data.local.BookmarkedRequestEntity
import com.needora.app.data.local.ProgressEntity
import com.needora.app.data.local.QuizResultEntity
import com.needora.app.data.local.SavedProgressDao
import com.needora.app.data.model.ActivityCategory
import com.needora.app.data.model.ActivityItem
import com.needora.app.data.model.ActivityLibrary
import com.needora.app.data.model.ActivityType
import com.needora.app.data.model.QuizAttempt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SavedProgressRepository(private val dao: SavedProgressDao) {

    val observeActivities: Flow<List<ActivityItem>> = dao.observeActivities().map { rows ->
        rows.map { row ->
            ActivityItem(
                id = row.id,
                title = row.title,
                subtitle = row.subtitle,
                timeLabel = row.timeLabel,
                type = runCatching { ActivityType.valueOf(row.type) }
                    .getOrDefault(ActivityType.UPDATE)
            )
        }
    }

    val observeQuizResults: Flow<List<QuizAttempt>> = dao.observeQuizResults().map { rows ->
        rows.map { row ->
            val category = runCatching {
                row.category?.let { ActivityCategory.valueOf(it) }
            }.getOrNull()
            ActivityLibrary.buildAttempt(
                answers = ActivityLibrary.decodeAnswers(row.answers),
                category = category,
                completedAt = row.completedAt,
                isFinalized = true
            )
        }
    }

    val observeBookmarkedIds: Flow<Set<String>> = dao.observeBookmarks().map { rows ->
        rows.map { it.requestId }.toSet()
    }

    val observeProgress: Flow<Map<String, String>> = dao.observeProgress().map { rows ->
        rows.associate { it.key to it.value }
    }

    suspend fun seedIfNeeded(activities: List<ActivityItem>, bookmarkedIds: List<String>) {
        if (dao.getProgressValue(SEED_KEY) != null) return
        val now = System.currentTimeMillis()
        if (activities.isNotEmpty()) {
            dao.insertActivities(activities.map { it.toEntity(now) })
        }
        if (bookmarkedIds.isNotEmpty()) {
            dao.insertBookmarks(bookmarkedIds.map { BookmarkedRequestEntity(it, now) })
        }
        dao.insertProgress(ProgressEntity(SEED_KEY, "true", now))
    }

    suspend fun saveActivity(item: ActivityItem) {
        dao.insertActivity(item.toEntity(System.currentTimeMillis()))
    }

    suspend fun saveQuizAttempt(attempt: QuizAttempt) {
        if (!attempt.isFinalized) return
        dao.insertQuizResult(
            QuizResultEntity(
                category = attempt.category?.name,
                completedAt = attempt.completedAt,
                answers = ActivityLibrary.encodeAnswers(attempt.answers),
                percentage = attempt.result.percentage,
                correctCount = attempt.result.correctCount,
                totalQuestions = attempt.result.totalQuestions,
                passed = attempt.result.passed,
                status = attempt.completionStatus.name,
                savedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun setBookmark(requestId: String, bookmarked: Boolean) {
        if (bookmarked) {
            dao.insertBookmark(BookmarkedRequestEntity(requestId, System.currentTimeMillis()))
        } else {
            dao.deleteBookmark(requestId)
        }
    }

    suspend fun saveProgress(key: String, value: String) {
        dao.insertProgress(ProgressEntity(key, value, System.currentTimeMillis()))
    }

    suspend fun clearProgress(key: String) {
        dao.deleteProgress(key)
    }

    companion object {
        const val SEED_KEY = "room_seed_v1"
        const val CHECKLIST_PREFIX = "learning_checklist_"

        fun checklistKey(topicName: String) = CHECKLIST_PREFIX + topicName

        fun encodeChecklist(items: Set<String>): String = items.sorted().joinToString("|")

        fun decodeChecklist(raw: String): Set<String> =
            raw.split("|").filter { it.isNotBlank() }.toSet()
    }
}

private fun ActivityItem.toEntity(now: Long): ActivityLogEntity = ActivityLogEntity(
    id = id,
    title = title,
    subtitle = subtitle,
    timeLabel = timeLabel,
    type = type.name,
    createdAt = now
)
