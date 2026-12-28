package com.needora.app.data.repository

import com.needora.app.data.local.NotificationEntity
import com.needora.app.data.local.SavedProgressDao
import com.needora.app.data.model.ActivityLibrary
import com.needora.app.data.model.DerivedReminder
import com.needora.app.data.model.NotificationCategory
import com.needora.app.data.model.NotificationItem
import com.needora.app.data.model.NeedUrgency
import com.needora.app.data.model.QuizAttempt
import com.needora.app.data.model.RequestStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class NotificationRepository(private val dao: SavedProgressDao) {

    val notifications: Flow<List<NotificationItem>> = dao.observeNotifications().map { rows ->
        rows.map { row ->
            NotificationItem(
                id = row.id,
                category = runCatching { NotificationCategory.valueOf(row.category) }
                    .getOrDefault(NotificationCategory.IMPORTANT_INFO),
                title = row.title,
                body = row.body,
                createdAt = row.createdAt,
                targetRoute = row.targetRoute,
                isRead = row.isRead
            )
        }
    }

    suspend fun recordStatusChange(
        requestId: String,
        requestTitle: String,
        previousStatus: RequestStatus?,
        newStatus: RequestStatus,
        note: String = "",
        actor: String = "Coordinator"
    ) {
        val transition = if (previousStatus == null) {
            "Status is now ${newStatus.label}."
        } else {
            "Status changed from ${previousStatus.label} to ${newStatus.label}."
        }
        val detail = buildString {
            append(transition)
            if (note.isNotBlank()) append(" Note: ${note.trim()}")
            append(" Updated by $actor.")
        }
        insert(
            category = NotificationCategory.STATUS_CHANGE,
            title = "${newStatus.label}: $requestTitle",
            body = detail,
            targetRoute = "request_details/$requestId"
        )
    }

    suspend fun recordRequestSubmitted(
        requestId: String,
        requestTitle: String,
        urgency: NeedUrgency
    ) {
        insert(
            category = NotificationCategory.STATUS_CHANGE,
            title = "Request submitted: $requestTitle",
            body = "Your request was saved with ${urgency.priorityLabel} urgency and is now Pending.",
            targetRoute = "request_details/$requestId"
        )
    }

    suspend fun recordHumanReview(
        requestId: String,
        requestTitle: String,
        finalUrgency: NeedUrgency,
        reviewer: String,
        note: String
    ) {
        val detail = buildString {
            append("$reviewer confirmed ${finalUrgency.priorityLabel} priority for $requestTitle.")
            if (note.isNotBlank()) append(" Reason: ${note.trim()}")
        }
        insert(
            category = NotificationCategory.IMPORTANT_INFO,
            title = "Human review recorded",
            body = detail,
            targetRoute = "request_details/$requestId"
        )
    }

    suspend fun recordCriteriaUpdate(summary: String) {
        insert(
            category = NotificationCategory.IMPORTANT_INFO,
            title = "Priority criteria updated",
            body = summary,
            targetRoute = "priority_criteria"
        )
    }

    suspend fun recordQuizResult(attempt: QuizAttempt) {
        if (!attempt.isFinalized) return
        insert(
            category = NotificationCategory.ACTIVITY_REMINDER,
            title = "Activity completed • ${attempt.result.percentage}%",
            body = "${attempt.result.correctCount} of ${attempt.result.totalQuestions} correct. ${attempt.result.headline}",
            targetRoute = "quiz_result"
        )
    }

    suspend fun recordChecklistMilestone(topicLabel: String, itemsDone: Int) {
        insert(
            category = NotificationCategory.ACTIVITY_REMINDER,
            title = "Checklist complete: $topicLabel",
            body = "You checked all $itemsDone steps in your saved learning checklist.",
            targetRoute = "learn"
        )
    }

    suspend fun markRead(id: String) = dao.markNotificationRead(id)

    suspend fun markAllRead() = dao.markAllNotificationsRead()

    suspend fun dismiss(id: String) = dao.deleteNotification(id)

    suspend fun clearAll() = dao.clearNotifications()

    private suspend fun insert(
        category: NotificationCategory,
        title: String,
        body: String,
        targetRoute: String?
    ) {
        val now = System.currentTimeMillis()
        dao.insertNotification(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                category = category.name,
                title = title,
                body = body,
                createdAt = SIMPLE_FORMAT.format(Date(now)),
                targetRoute = targetRoute,
                isRead = false,
                savedAt = now
            )
        )
    }

    companion object {
        private val SIMPLE_FORMAT = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

        fun deriveReminders(
            pendingRequests: Int,
            lastQuizAttempt: QuizAttempt?,
            checklistProgress: Map<String, String>,
            bookmarkedCount: Int
        ): List<DerivedReminder> {
            val reminders = mutableListOf<DerivedReminder>()
            if (pendingRequests > 0) {
                reminders += DerivedReminder(
                    id = "reminder_pending",
                    title = "$pendingRequests request${if (pendingRequests == 1) "" else "s"} awaiting status review",
                    body = "Pending and Under Review requests are waiting for a coordinator decision.",
                    targetRoute = "manage"
                )
            }
            checklistProgress.forEach { (key, raw) ->
                val done = SavedProgressRepository.decodeChecklist(raw).size
                if (done > 0 && done < 5) {
                    val topic = key.removePrefix(SavedProgressRepository.CHECKLIST_PREFIX)
                        .replace('_', ' ')
                        .lowercase()
                        .replaceFirstChar { it.uppercase() }
                    reminders += DerivedReminder(
                        id = "reminder_checklist_$key",
                        title = "Checklist in progress: $topic",
                        body = "$done of 5 steps checked. Saved locally on this device.",
                        targetRoute = "learn"
                    )
                }
            }
            if (lastQuizAttempt != null && lastQuizAttempt.isFinalized && !lastQuizAttempt.result.passed) {
                reminders += DerivedReminder(
                    id = "reminder_quiz_practice",
                    title = "Quiz practice helps",
                    body = "Your last score was ${lastQuizAttempt.result.percentage}%. Pass mark is ${ActivityLibrary.PASS_MARK_PERCENT}%.",
                    targetRoute = "activity"
                )
            }
            if (bookmarkedCount > 0) {
                reminders += DerivedReminder(
                    id = "reminder_bookmarks",
                    title = "$bookmarkedCount bookmarked request${if (bookmarkedCount == 1) "" else "s"} saved",
                    body = "Your bookmarks are stored locally and restored when you reopen the app.",
                    targetRoute = "requests"
                )
            }
            return reminders
        }
    }
}
