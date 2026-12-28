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

enum class NeedUrgency(val label: String) {
    FLEXIBLE("Flexible"),
    TODAY("Today"),
    URGENT("Urgent")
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
    val isMine: Boolean = false
)
