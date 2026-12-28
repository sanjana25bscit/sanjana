package com.needora.app.data.model

enum class ActivityType {
    POSTED,
    URGENT,
    SAVED,
    COMPLETED,
    UPDATE
}

data class ActivityItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val timeLabel: String,
    val type: ActivityType
)
