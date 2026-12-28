package com.needora.app.data.model

enum class NotificationCategory(val label: String) {
    STATUS_CHANGE("Status Change"),
    ACTIVITY_REMINDER("Activity Reminder"),
    IMPORTANT_INFO("Important Information")
}

data class NotificationItem(
    val id: String,
    val category: NotificationCategory,
    val title: String,
    val body: String,
    val createdAt: String,
    val targetRoute: String? = null,
    val isRead: Boolean = false
)

data class DerivedReminder(
    val id: String,
    val title: String,
    val body: String,
    val targetRoute: String
)
