package com.needora.app.data.model

data class SavedProgressSummary(
    val activityCount: Int = 0,
    val quizResultCount: Int = 0,
    val bookmarkedCount: Int = 0,
    val checklistItemsDone: Int = 0,
    val bestQuizPercent: Int = 0,
    val lastQuizPercent: Int? = null
)
