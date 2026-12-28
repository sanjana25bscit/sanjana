package com.needora.app.data.model

enum class NeedCategory(val label: String) {
    ALL("All"),
    HOME("Home"),
    TECH("Tech"),
    TUTORING("Tutoring"),
    ERRANDS("Errands"),
    WELLNESS("Wellness"),
    CREATIVE("Creative")
}

enum class NeedUrgency(
    val label: String,
    val priorityLabel: String,
    val priorityRank: Int
) {
    FLEXIBLE(label = "Flexible", priorityLabel = "Low", priorityRank = 1),
    TODAY(label = "Today", priorityLabel = "Medium", priorityRank = 2),
    URGENT(label = "Urgent", priorityLabel = "High", priorityRank = 3)
}

enum class RequestStatus(
    val label: String,
    val step: Int,
    val guidance: String
) {
    PENDING(
        label = "Pending",
        step = 1,
        guidance = "Submitted and waiting to be picked up for review."
    ),
    UNDER_REVIEW(
        label = "Under Review",
        step = 2,
        guidance = "A coordinator is checking details, priority, and assigned support."
    ),
    APPROVED(
        label = "Approved",
        step = 3,
        guidance = "Approved for support and ready for helper coordination."
    ),
    COMPLETED(
        label = "Completed",
        step = 4,
        guidance = "Support delivered and the request is closed."
    )
}

object RequestStatusFlow {
    fun nextStatus(current: RequestStatus): RequestStatus? = when (current) {
        RequestStatus.PENDING -> RequestStatus.UNDER_REVIEW
        RequestStatus.UNDER_REVIEW -> RequestStatus.APPROVED
        RequestStatus.APPROVED -> RequestStatus.COMPLETED
        RequestStatus.COMPLETED -> null
    }

    fun actionLabel(target: RequestStatus): String = when (target) {
        RequestStatus.PENDING -> "Reopen as Pending"
        RequestStatus.UNDER_REVIEW -> "Start Review"
        RequestStatus.APPROVED -> "Approve Request"
        RequestStatus.COMPLETED -> "Mark Completed"
    }

    fun counts(items: List<NeedItem>): Map<RequestStatus, Int> =
        RequestStatus.entries.associateWith { status -> items.count { it.status == status } }
}

data class StatusHistoryEntry(
    val status: RequestStatus,
    val timestampLabel: String,
    val note: String,
    val changedBy: String = "Coordinator"
)

enum class NeedPriorityFilter(val label: String) {
    ALL("All Priorities"),
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low")
}

enum class NeedSortOption(val label: String) {
    PRIORITY_HIGH_LOW("Priority: High → Low"),
    PRIORITY_LOW_HIGH("Priority: Low → High"),
    TITLE_AZ("Title: A → Z"),
    CATEGORY_AZ("Category: A → Z"),
    LOCATION_AZ("Location: A → Z")
}

data class NeedItem(
    val id: String,
    val title: String,
    val description: String,
    val category: NeedCategory,
    val neighborhood: String,
    val budgetLabel: String,
    val urgency: NeedUrgency = NeedUrgency.FLEXIBLE,
    val isBookmarked: Boolean = false,
    val isCompleted: Boolean = false,
    val postedBy: String = "You",
    val isMine: Boolean = false,
    val status: RequestStatus = if (isCompleted) RequestStatus.COMPLETED else RequestStatus.PENDING,
    val priorityReason: String = "",
    val submittedDateLabel: String = "",
    val statusHistory: List<StatusHistoryEntry> = emptyList(),
    val reviewStatus: ReviewStatus = ReviewStatus.PENDING_REVIEW,
    val reviewedBy: String = "",
    val reviewNote: String = ""
)
