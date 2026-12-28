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

enum class RequestStatus(val label: String) {
    OPEN("Open"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed")
}

data class StatusHistoryEntry(
    val status: RequestStatus,
    val timestampLabel: String,
    val note: String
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
    val status: RequestStatus = if (isCompleted) RequestStatus.COMPLETED else RequestStatus.OPEN,
    val priorityReason: String = "",
    val submittedDateLabel: String = "",
    val statusHistory: List<StatusHistoryEntry> = emptyList(),
    val reviewStatus: ReviewStatus = ReviewStatus.PENDING_REVIEW,
    val reviewedBy: String = "",
    val reviewNote: String = ""
)
