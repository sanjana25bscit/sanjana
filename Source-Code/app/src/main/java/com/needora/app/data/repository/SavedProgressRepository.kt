package com.needora.app.data.repository

import com.needora.app.data.local.ActivityLogEntity
import com.needora.app.data.local.BookmarkedRequestEntity
import com.needora.app.data.local.CachedRequestEntity
import com.needora.app.data.local.ProgressEntity
import com.needora.app.data.local.QuizResultEntity
import com.needora.app.data.local.SavedProgressDao
import com.needora.app.data.model.ActivityCategory
import com.needora.app.data.model.ActivityItem
import com.needora.app.data.model.ActivityLibrary
import com.needora.app.data.model.ActivityType
import com.needora.app.data.model.NeedCategory
import com.needora.app.data.model.NeedItem
import com.needora.app.data.model.NeedUrgency
import com.needora.app.data.model.QuizAttempt
import com.needora.app.data.model.RequestStatus
import com.needora.app.data.model.ReviewStatus
import com.needora.app.data.model.StatusHistoryEntry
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

    val observeCachedRequests: Flow<List<NeedItem>> = dao.observeCachedRequests().map { rows ->
        rows.map { it.toNeedItem() }
    }

    suspend fun saveCachedRequest(item: NeedItem) {
        dao.insertCachedRequest(item.toCachedEntity(System.currentTimeMillis()))
    }

    suspend fun saveCachedRequests(items: List<NeedItem>) {
        if (items.isEmpty()) return
        val baseTime = System.currentTimeMillis()
        dao.insertCachedRequests(
            items.mapIndexed { index, item ->
                // Preserve list ordering under ORDER BY updatedAt DESC
                item.toCachedEntity(baseTime - index)
            }
        )
    }

    suspend fun seedCachedRequestsIfNeeded(seedItems: List<NeedItem>) {
        if (dao.getProgressValue(REQUESTS_SEED_KEY) != null) return
        saveCachedRequests(seedItems)
        dao.insertProgress(ProgressEntity(REQUESTS_SEED_KEY, "true", System.currentTimeMillis()))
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
        const val REQUESTS_SEED_KEY = "room_requests_seed_v1"
        const val CHECKLIST_PREFIX = "learning_checklist_"
        private const val HISTORY_ROW_SEP = "\u001E"
        private const val HISTORY_COL_SEP = "\u001F"

        fun checklistKey(topicName: String) = CHECKLIST_PREFIX + topicName

        fun encodeChecklist(items: Set<String>): String = items.sorted().joinToString("|")

        fun decodeChecklist(raw: String): Set<String> =
            raw.split("|").filter { it.isNotBlank() }.toSet()

        fun encodeStatusHistory(entries: List<StatusHistoryEntry>): String =
            entries.joinToString(HISTORY_ROW_SEP) { entry ->
                listOf(
                    entry.status.name,
                    entry.timestampLabel.replace(HISTORY_COL_SEP, " ").replace(HISTORY_ROW_SEP, " "),
                    entry.note.replace(HISTORY_COL_SEP, " ").replace(HISTORY_ROW_SEP, " "),
                    entry.changedBy.replace(HISTORY_COL_SEP, " ").replace(HISTORY_ROW_SEP, " ")
                ).joinToString(HISTORY_COL_SEP)
            }

        fun decodeStatusHistory(raw: String): List<StatusHistoryEntry> {
            if (raw.isBlank()) return emptyList()
            return raw.split(HISTORY_ROW_SEP).mapNotNull { row ->
                val cols = row.split(HISTORY_COL_SEP)
                if (cols.size < 3) return@mapNotNull null
                val status = runCatching { RequestStatus.valueOf(cols[0]) }
                    .getOrDefault(RequestStatus.PENDING)
                StatusHistoryEntry(
                    status = status,
                    timestampLabel = cols[1],
                    note = cols[2],
                    changedBy = cols.getOrNull(3)?.ifBlank { "Coordinator" } ?: "Coordinator"
                )
            }
        }
    }
}

fun NeedItem.toCachedEntity(updatedAt: Long): CachedRequestEntity = CachedRequestEntity(
    id = id,
    title = title,
    description = description,
    category = category.name,
    neighborhood = neighborhood,
    budgetLabel = budgetLabel,
    urgency = urgency.name,
    isBookmarked = isBookmarked,
    isCompleted = isCompleted,
    postedBy = postedBy,
    isMine = isMine,
    status = status.name,
    priorityReason = priorityReason,
    submittedDateLabel = submittedDateLabel,
    statusHistoryEncoded = SavedProgressRepository.encodeStatusHistory(statusHistory),
    reviewStatus = reviewStatus.name,
    reviewedBy = reviewedBy,
    reviewNote = reviewNote,
    updatedAt = updatedAt
)

fun CachedRequestEntity.toNeedItem(): NeedItem = NeedItem(
    id = id,
    title = title,
    description = description,
    category = runCatching { NeedCategory.valueOf(category) }.getOrDefault(NeedCategory.ERRANDS),
    neighborhood = neighborhood,
    budgetLabel = budgetLabel,
    urgency = runCatching { NeedUrgency.valueOf(urgency) }.getOrDefault(NeedUrgency.FLEXIBLE),
    isBookmarked = isBookmarked,
    isCompleted = isCompleted,
    postedBy = postedBy,
    isMine = isMine,
    status = runCatching { RequestStatus.valueOf(status) }.getOrDefault(
        if (isCompleted) RequestStatus.COMPLETED else RequestStatus.PENDING
    ),
    priorityReason = priorityReason,
    submittedDateLabel = submittedDateLabel,
    statusHistory = SavedProgressRepository.decodeStatusHistory(statusHistoryEncoded),
    reviewStatus = runCatching { ReviewStatus.valueOf(reviewStatus) }
        .getOrDefault(ReviewStatus.PENDING_REVIEW),
    reviewedBy = reviewedBy,
    reviewNote = reviewNote
)

private fun ActivityItem.toEntity(now: Long): ActivityLogEntity = ActivityLogEntity(
    id = id,
    title = title,
    subtitle = subtitle,
    timeLabel = timeLabel,
    type = type.name,
    createdAt = now
)
