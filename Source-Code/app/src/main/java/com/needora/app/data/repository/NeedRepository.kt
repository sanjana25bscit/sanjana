package com.needora.app.data.repository

import com.needora.app.data.model.ActivityItem
import com.needora.app.data.model.ActivityType
import com.needora.app.data.model.NeedCategory
import com.needora.app.data.model.NeedItem
import com.needora.app.data.model.NeedUrgency
import com.needora.app.data.model.RequestStatus
import com.needora.app.data.model.ReviewStatus
import com.needora.app.data.model.StatusHistoryEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

class NeedRepository {

    private val _needs = MutableStateFlow(seedNeeds())
    val needs: StateFlow<List<NeedItem>> = _needs.asStateFlow()

    private val _activities = MutableStateFlow(seedActivities())
    val activities: StateFlow<List<ActivityItem>> = _activities.asStateFlow()

    fun toggleBookmark(id: String) {
        var toggledTitle: String? = null
        var nowBookmarked = false
        _needs.update { list ->
            list.map { item ->
                if (item.id == id) {
                    toggledTitle = item.title
                    nowBookmarked = !item.isBookmarked
                    item.copy(isBookmarked = nowBookmarked)
                } else {
                    item
                }
            }
        }
        toggledTitle?.let { title ->
            prependActivity(
                title = if (nowBookmarked) "Bookmarked request" else "Removed bookmark",
                subtitle = title,
                type = ActivityType.SAVED
            )
        }
    }

    fun updateStatus(id: String, newStatus: RequestStatus, note: String = "") {
        var updatedTitle: String? = null
        val timestamp = formatNow()
        _needs.update { list ->
            list.map { item ->
                if (item.id == id && item.status != newStatus) {
                    updatedTitle = item.title
                    val resolvedNote = note.ifBlank {
                        when (newStatus) {
                            RequestStatus.OPEN -> "Request reopened and awaiting support."
                            RequestStatus.IN_PROGRESS -> "Marked in progress — helper coordination underway."
                            RequestStatus.COMPLETED -> "Request completed and closed."
                        }
                    }
                    val entry = StatusHistoryEntry(
                        status = newStatus,
                        timestampLabel = timestamp,
                        note = resolvedNote
                    )
                    item.copy(
                        status = newStatus,
                        isCompleted = newStatus == RequestStatus.COMPLETED,
                        statusHistory = listOf(entry) + item.statusHistory
                    )
                } else {
                    item
                }
            }
        }
        updatedTitle?.let { title ->
            val activityTitle = when (newStatus) {
                RequestStatus.OPEN -> "Reopened request"
                RequestStatus.IN_PROGRESS -> "Request marked in progress"
                RequestStatus.COMPLETED -> "Marked request completed"
            }
            prependActivity(
                title = activityTitle,
                subtitle = title,
                type = if (newStatus == RequestStatus.COMPLETED) {
                    ActivityType.COMPLETED
                } else {
                    ActivityType.UPDATE
                }
            )
        }
    }

    fun toggleComplete(id: String) {
        val current = _needs.value.firstOrNull { it.id == id } ?: return
        val nextStatus = if (current.isCompleted) RequestStatus.OPEN else RequestStatus.COMPLETED
        updateStatus(id, nextStatus)
    }

    fun recordHumanReview(
        id: String,
        finalUrgency: NeedUrgency,
        suggestedUrgency: NeedUrgency,
        reviewerName: String,
        note: String
    ) {
        val cleanReviewer = reviewerName.trim().ifBlank { "Authorized Reviewer" }
        val cleanNote = note.trim()
        val reviewStatus = if (finalUrgency == suggestedUrgency) {
            ReviewStatus.CONFIRMED
        } else {
            ReviewStatus.OVERRIDDEN
        }
        val timestamp = formatNow()
        var reviewedTitle: String? = null

        _needs.update { list ->
            list.map { item ->
                if (item.id == id) {
                    reviewedTitle = item.title
                    val decisionLabel = if (reviewStatus == ReviewStatus.CONFIRMED) {
                        "confirmed suggested ${finalUrgency.priorityLabel} Priority"
                    } else {
                        "adjusted priority from ${suggestedUrgency.priorityLabel} (suggested) to ${finalUrgency.priorityLabel}"
                    }
                    val noteSuffix = if (cleanNote.isNotBlank()) " Note: $cleanNote" else ""
                    val reasonSummary =
                        "Human review by $cleanReviewer $decisionLabel.$noteSuffix Final decisions never automatically deny or guarantee assistance."
                    val historyEntry = StatusHistoryEntry(
                        status = item.status,
                        timestampLabel = timestamp,
                        note = "Human review ($cleanReviewer): $decisionLabel.$noteSuffix"
                    )
                    item.copy(
                        urgency = finalUrgency,
                        reviewStatus = reviewStatus,
                        reviewedBy = cleanReviewer,
                        reviewNote = cleanNote,
                        priorityReason = reasonSummary,
                        statusHistory = listOf(historyEntry) + item.statusHistory
                    )
                } else {
                    item
                }
            }
        }

        reviewedTitle?.let { title ->
            prependActivity(
                title = "Human review recorded (${reviewStatus.label})",
                subtitle = "$title • ${finalUrgency.priorityLabel} Priority by $cleanReviewer",
                type = ActivityType.UPDATE
            )
        }
    }

    fun addNeed(
        title: String,
        description: String,
        category: NeedCategory,
        neighborhood: String,
        budgetLabel: String,
        urgency: NeedUrgency,
        requesterName: String = "You",
        priorityReason: String = ""
    ) {
        val cleanTitle = title.trim()
        val resolvedCategory = if (category == NeedCategory.ALL) NeedCategory.ERRANDS else category
        val cleanRequester = requesterName.trim().ifBlank { "You" }
        val submittedAt = formatNow()
        val resolvedReason = priorityReason.trim().ifBlank { defaultPriorityReason(urgency) }

        val newItem = NeedItem(
            id = UUID.randomUUID().toString(),
            title = cleanTitle,
            description = description.trim(),
            category = resolvedCategory,
            neighborhood = neighborhood.trim().ifBlank { "Nearby" },
            budgetLabel = budgetLabel.trim().ifBlank { "Volunteer" },
            urgency = urgency,
            postedBy = cleanRequester,
            isMine = true,
            status = RequestStatus.OPEN,
            priorityReason = resolvedReason,
            submittedDateLabel = submittedAt,
            statusHistory = listOf(
                StatusHistoryEntry(
                    status = RequestStatus.OPEN,
                    timestampLabel = submittedAt,
                    note = "Submitted by $cleanRequester (${urgency.priorityLabel} Priority)."
                )
            )
        )
        _needs.update { list -> listOf(newItem) + list }
        prependActivity(
            title = if (urgency == NeedUrgency.URGENT) "Posted urgent request" else "Posted new request",
            subtitle = "$cleanTitle • ${newItem.neighborhood} ($cleanRequester)",
            type = if (urgency == NeedUrgency.URGENT) ActivityType.URGENT else ActivityType.POSTED
        )
    }

    private fun prependActivity(title: String, subtitle: String, type: ActivityType) {
        val entry = ActivityItem(
            id = UUID.randomUUID().toString(),
            title = title,
            subtitle = subtitle,
            timeLabel = "Just now",
            type = type
        )
        _activities.update { list -> (listOf(entry) + list).take(20) }
    }

    companion object {
        private val timestampFormatter: DateTimeFormatter =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.getDefault())

        private fun formatNow(): String = LocalDateTime.now().format(timestampFormatter)

        fun defaultPriorityReason(urgency: NeedUrgency): String = when (urgency) {
            NeedUrgency.URGENT ->
                "Assigned High Priority — involves immediate relief, medical essentials, or a strict same-day deadline."
            NeedUrgency.TODAY ->
                "Assigned Medium Priority — best completed today to prevent disruption or follow-up delays."
            NeedUrgency.FLEXIBLE ->
                "Assigned Low Priority — helpful support with a flexible schedule over the coming days."
        }

        fun seedNeeds(): List<NeedItem> = listOf(
            NeedItem(
                id = "need-1",
                title = "Fix Wi-Fi router dead zone",
                description = "Need help configuring a mesh repeater in a 2-bedroom apartment so work-from-home calls stop dropping.",
                category = NeedCategory.TECH,
                neighborhood = "Indiranagar",
                budgetLabel = "₹600",
                urgency = NeedUrgency.TODAY,
                isBookmarked = true,
                postedBy = "Ananya R.",
                status = RequestStatus.IN_PROGRESS,
                priorityReason = "Same-day connectivity issue affecting remote work calls; assigned Medium Priority.",
                submittedDateLabel = "28 Dec 2026, 09:15 AM",
                statusHistory = listOf(
                    StatusHistoryEntry(
                        status = RequestStatus.IN_PROGRESS,
                        timestampLabel = "28 Dec 2026, 10:05 AM",
                        note = "Local tech helper confirmed availability for afternoon visit."
                    ),
                    StatusHistoryEntry(
                        status = RequestStatus.OPEN,
                        timestampLabel = "28 Dec 2026, 09:15 AM",
                        note = "Submitted by Ananya R. (Medium Priority)."
                    )
                )
            ),
            NeedItem(
                id = "need-2",
                title = "Assemble flat-pack study desk",
                description = "Standard wooden desk with two drawers. Allen key, screwdriver, and full assembly manual are available on site.",
                category = NeedCategory.HOME,
                neighborhood = "Koramangala",
                budgetLabel = "₹850",
                urgency = NeedUrgency.FLEXIBLE,
                postedBy = "Rohan M.",
                status = RequestStatus.OPEN,
                priorityReason = "Non-urgent home setup with flexible timing over the weekend; assigned Low Priority.",
                submittedDateLabel = "27 Dec 2026, 04:40 PM",
                statusHistory = listOf(
                    StatusHistoryEntry(
                        status = RequestStatus.OPEN,
                        timestampLabel = "27 Dec 2026, 04:40 PM",
                        note = "Submitted by Rohan M. (Low Priority)."
                    )
                )
            ),
            NeedItem(
                id = "need-3",
                title = "Weekend Python tutoring session",
                description = "2-hour beginner session covering lists, dictionaries, loops, and simple file-handling scripts with practice exercises.",
                category = NeedCategory.TUTORING,
                neighborhood = "HSR Layout",
                budgetLabel = "₹700/hr",
                urgency = NeedUrgency.FLEXIBLE,
                postedBy = "Meera K.",
                status = RequestStatus.OPEN,
                priorityReason = "Scheduled learning support requested for the weekend; assigned Low Priority.",
                submittedDateLabel = "26 Dec 2026, 06:20 PM",
                statusHistory = listOf(
                    StatusHistoryEntry(
                        status = RequestStatus.OPEN,
                        timestampLabel = "26 Dec 2026, 06:20 PM",
                        note = "Submitted by Meera K. (Low Priority)."
                    )
                )
            ),
            NeedItem(
                id = "need-4",
                title = "Pick up urgent pharmacy parcel",
                description = "Collect a sealed prescription package from Central Clinic Pharmacy and deliver it to 4th Block before 7 PM. Receipt copy is ready.",
                category = NeedCategory.ERRANDS,
                neighborhood = "Jayanagar",
                budgetLabel = "₹250",
                urgency = NeedUrgency.URGENT,
                postedBy = "Vikram S.",
                status = RequestStatus.OPEN,
                priorityReason = "Time-critical medical prescription pickup required before clinic closes at 7 PM; assigned High Priority.",
                submittedDateLabel = "28 Dec 2026, 11:30 AM",
                statusHistory = listOf(
                    StatusHistoryEntry(
                        status = RequestStatus.OPEN,
                        timestampLabel = "28 Dec 2026, 11:42 AM",
                        note = "Flagged as High Priority for nearby volunteer visibility."
                    ),
                    StatusHistoryEntry(
                        status = RequestStatus.OPEN,
                        timestampLabel = "28 Dec 2026, 11:30 AM",
                        note = "Submitted by Vikram S. (High Priority)."
                    )
                )
            ),
            NeedItem(
                id = "need-5",
                title = "Product photos for handmade candles",
                description = "Looking for clean natural daylight shots for 10 ceramic candle jars for a small neighborhood storefront listing.",
                category = NeedCategory.CREATIVE,
                neighborhood = "Whitefield",
                budgetLabel = "₹1,500",
                urgency = NeedUrgency.FLEXIBLE,
                postedBy = "Nisha T.",
                status = RequestStatus.OPEN,
                priorityReason = "Creative photography request with no immediate deadline; assigned Low Priority.",
                submittedDateLabel = "25 Dec 2026, 02:10 PM",
                statusHistory = listOf(
                    StatusHistoryEntry(
                        status = RequestStatus.OPEN,
                        timestampLabel = "25 Dec 2026, 02:10 PM",
                        note = "Submitted by Nisha T. (Low Priority)."
                    )
                )
            ),
            NeedItem(
                id = "need-6",
                title = "Morning yoga stretch guidance",
                description = "Beginner-friendly 45-minute mobility and breathing routine at home or the nearby neighborhood park.",
                category = NeedCategory.WELLNESS,
                neighborhood = "JP Nagar",
                budgetLabel = "₹500",
                urgency = NeedUrgency.TODAY,
                postedBy = "You",
                isMine = true,
                status = RequestStatus.OPEN,
                priorityReason = "Planned for today's morning wellness routine; assigned Medium Priority.",
                submittedDateLabel = "28 Dec 2026, 07:50 AM",
                statusHistory = listOf(
                    StatusHistoryEntry(
                        status = RequestStatus.OPEN,
                        timestampLabel = "28 Dec 2026, 07:50 AM",
                        note = "Submitted by You (Medium Priority)."
                    )
                )
            )
        )

        fun seedActivities(): List<ActivityItem> = listOf(
            ActivityItem(
                id = "act-1",
                title = "Urgent relief request posted",
                subtitle = "Pick up urgent pharmacy parcel • Jayanagar",
                timeLabel = "12m ago",
                type = ActivityType.URGENT
            ),
            ActivityItem(
                id = "act-2",
                title = "Bookmarked request",
                subtitle = "Fix Wi-Fi router dead zone • Indiranagar",
                timeLabel = "45m ago",
                type = ActivityType.SAVED
            ),
            ActivityItem(
                id = "act-3",
                title = "Your request is active",
                subtitle = "Morning yoga stretch guidance • JP Nagar",
                timeLabel = "2h ago",
                type = ActivityType.POSTED
            ),
            ActivityItem(
                id = "act-4",
                title = "Community update",
                subtitle = "3 helpers active in nearby neighborhoods",
                timeLabel = "Today",
                type = ActivityType.UPDATE
            )
        )
    }
}
