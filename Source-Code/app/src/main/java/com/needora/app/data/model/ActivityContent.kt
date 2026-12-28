package com.needora.app.data.model

enum class ActivityCategory(val label: String, val shortLabel: String) {
    PRIORITIZATION("Relief Prioritization", "Prioritize"),
    PREPAREDNESS("Preparedness", "Prepare"),
    RESPONSIBLE_DECISIONS("Responsible Decision-Making", "Decide Wisely")
}

data class QuizQuestion(
    val id: String,
    val category: ActivityCategory,
    val prompt: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String
)

data class CategoryScore(
    val correct: Int,
    val total: Int
) {
    val percentage: Int
        get() = if (total == 0) 0 else (correct * 100) / total
}

data class QuizResult(
    val correctCount: Int,
    val totalQuestions: Int,
    val categoryScores: Map<ActivityCategory, CategoryScore>
) {
    val percentage: Int
        get() = if (totalQuestions == 0) 0 else (correctCount * 100) / totalQuestions

    val passed: Boolean
        get() = totalQuestions > 0 && percentage >= 70

    val headline: String
        get() = when {
            totalQuestions == 0 -> "No questions yet"
            percentage >= 90 -> "Excellent! You are ready to help wisely."
            percentage >= 70 -> "Well done! You know the key steps."
            percentage >= 50 -> "Good start. Review the guides and try again."
            else -> "Keep learning. Small steps make safer help."
        }
}

enum class ActivityCompletionStatus(val label: String) {
    NOT_STARTED("Not Started"),
    IN_PROGRESS("In Progress"),
    COMPLETED_PASSED("Completed • Passed"),
    COMPLETED_PRACTICE("Completed • Keep Practicing")
}

data class QuizAnswerReview(
    val question: QuizQuestion,
    val selectedOptionIndex: Int?,
    val isCorrect: Boolean
) {
    val selectedAnswer: String?
        get() = selectedOptionIndex?.let { question.options.getOrNull(it) }

    val correctAnswer: String
        get() = question.options[question.correctOptionIndex]
}

data class QuizAttempt(
    val category: ActivityCategory? = null,
    val answers: Map<String, Int> = emptyMap(),
    val completedAt: String = "",
    val reviews: List<QuizAnswerReview> = emptyList(),
    val result: QuizResult = QuizResult(0, 0, emptyMap()),
    val isFinalized: Boolean = false
) {
    val completionStatus: ActivityCompletionStatus
        get() = when {
            !isFinalized && answers.isEmpty() -> ActivityCompletionStatus.NOT_STARTED
            !isFinalized -> ActivityCompletionStatus.IN_PROGRESS
            result.passed -> ActivityCompletionStatus.COMPLETED_PASSED
            else -> ActivityCompletionStatus.COMPLETED_PRACTICE
        }
}

object ActivityLibrary {

    const val PASS_MARK_PERCENT = 70

    val questions: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q1",
            category = ActivityCategory.PRIORITIZATION,
            prompt = "Two requests need help today: a new cushion and an elderly neighbor without drinking water. Which should be reviewed first?",
            options = listOf(
                "The cushion request",
                "The one with the longest title",
                "The neighbor without drinking water",
                "The one posted first"
            ),
            correctOptionIndex = 2,
            explanation = "Water is a basic need and the neighbor faces immediate harm. Critical needs come before comfort items."
        ),
        QuizQuestion(
            id = "q2",
            category = ActivityCategory.PRIORITIZATION,
            prompt = "A request only says 'Need help' with no area or details. What is the best next step?",
            options = listOf(
                "Mark it Urgent right away",
                "Mark it Completed to clear the list",
                "Ignore it forever",
                "Ask the requester for the area and what is needed"
            ),
            correctOptionIndex = 3,
            explanation = "A helper needs a clear location and need description before support can be arranged."
        ),
        QuizQuestion(
            id = "q3",
            category = ActivityCategory.PRIORITIZATION,
            prompt = "The priority board says a score is advisory. What does that mean?",
            options = listOf(
                "A person reviews the details before deciding",
                "The score automatically denies help",
                "Only high scores may post requests",
                "The score approves help without a check"
            ),
            correctOptionIndex = 0,
            explanation = "Scores guide attention, but a human coordinator checks real details before any decision."
        ),
        QuizQuestion(
            id = "q4",
            category = ActivityCategory.PRIORITIZATION,
            prompt = "In the four-step request flow, which status comes right after Approved?",
            options = listOf("Pending", "Under Review", "Completed", "Cancelled"),
            correctOptionIndex = 2,
            explanation = "The flow is Pending → Under Review → Approved → Completed."
        ),
        QuizQuestion(
            id = "q5",
            category = ActivityCategory.PREPAREDNESS,
            prompt = "What belongs in a basic emergency go-bag?",
            options = listOf(
                "Water, medicine, a flashlight, and paper copies",
                "Only holiday clothes",
                "Just a phone charger",
                "Nothing; help always arrives instantly"
            ),
            correctOptionIndex = 0,
            explanation = "Water, needed medicines, light, and copies of papers cover the first hours when services may be slow."
        ),
        QuizQuestion(
            id = "q6",
            category = ActivityCategory.PREPAREDNESS,
            prompt = "Why pick a family meeting place before a disaster?",
            options = listOf(
                "To shop together",
                "To skip official alerts",
                "To avoid packing water",
                "So everyone knows where to meet if phones fail"
            ),
            correctOptionIndex = 3,
            explanation = "Phones may lose signal or battery. A planned meeting spot helps everyone regroup safely."
        ),
        QuizQuestion(
            id = "q7",
            category = ActivityCategory.PREPAREDNESS,
            prompt = "How often should you check and refresh your go-bag?",
            options = listOf(
                "Only after a disaster",
                "Every three months",
                "Once every few years",
                "Never"
            ),
            correctOptionIndex = 1,
            explanation = "A quick check every three months keeps food, water, batteries, and medicines usable."
        ),
        QuizQuestion(
            id = "q8",
            category = ActivityCategory.PREPAREDNESS,
            prompt = "Which alert habit is safest during bad weather?",
            options = listOf(
                "Share social media rumors",
                "Wait until neighbors shout",
                "Turn on official phone alerts and listen to local updates",
                "Switch off every phone"
            ),
            correctOptionIndex = 2,
            explanation = "Official alerts and local updates give trusted, timely safety instructions."
        ),
        QuizQuestion(
            id = "q9",
            category = ActivityCategory.RESPONSIBLE_DECISIONS,
            prompt = "A forwarded flood message has no official source. What should you do?",
            options = listOf(
                "Forward it to everyone",
                "Check official news before sharing",
                "Add a scary title and share it",
                "Delete your emergency contacts"
            ),
            correctOptionIndex = 1,
            explanation = "Rumors cause panic and block real help. Verify with official news first."
        ),
        QuizQuestion(
            id = "q10",
            category = ActivityCategory.RESPONSIBLE_DECISIONS,
            prompt = "You want to photograph a neighbor in need to ask for help online. What is right?",
            options = listOf(
                "Post the photo right away",
                "Share their phone number with the group",
                "Take the photo secretly",
                "Ask permission first and protect their address"
            ),
            correctOptionIndex = 3,
            explanation = "Ask consent and keep private details safe. Dignity matters during relief."
        ),
        QuizQuestion(
            id = "q11",
            category = ActivityCategory.RESPONSIBLE_DECISIONS,
            prompt = "Your repair is finished, but your request is still Approved. What should you do?",
            options = listOf(
                "Mark it Completed so others can get help",
                "Leave it open so it stays visible",
                "Post a second Urgent request",
                "Change the title to Urgent"
            ),
            correctOptionIndex = 0,
            explanation = "Closing finished requests frees helpers to support the next neighbor."
        ),
        QuizQuestion(
            id = "q12",
            category = ActivityCategory.RESPONSIBLE_DECISIONS,
            prompt = "Which choice keeps relief support fair for everyone?",
            options = listOf(
                "Mark every request Urgent",
                "Collect extra supplies to resell",
                "Ask only for what you truly need",
                "Skip confirming completed help"
            ),
            correctOptionIndex = 2,
            explanation = "Honest, modest requests and closing them on time keep support fair and trustworthy."
        )
    )

    fun questionsFor(category: ActivityCategory?): List<QuizQuestion> =
        if (category == null) questions else questions.filter { it.category == category }

    fun score(answers: Map<String, Int>, category: ActivityCategory? = null): QuizResult {
        val active = questionsFor(category)
        val categoryScores = ActivityCategory.entries.associateWith { cat ->
            val catQuestions = active.filter { it.category == cat }
            CategoryScore(
                correct = catQuestions.count { answers[it.id] == it.correctOptionIndex },
                total = catQuestions.size
            )
        }
        return QuizResult(
            correctCount = active.count { answers[it.id] == it.correctOptionIndex },
            totalQuestions = active.size,
            categoryScores = categoryScores
        )
    }

    fun buildAttempt(
        answers: Map<String, Int>,
        category: ActivityCategory? = null,
        completedAt: String = "",
        isFinalized: Boolean = true
    ): QuizAttempt {
        val active = questionsFor(category)
        val reviews = active.map { question ->
            val selected = answers[question.id]
            QuizAnswerReview(
                question = question,
                selectedOptionIndex = selected,
                isCorrect = selected == question.correctOptionIndex
            )
        }
        return QuizAttempt(
            category = category,
            answers = answers.filterKeys { id -> active.any { it.id == id } },
            completedAt = completedAt,
            reviews = reviews,
            result = score(answers, category),
            isFinalized = isFinalized
        )
    }

    fun encodeAnswers(answers: Map<String, Int>): String =
        answers.entries
            .sortedBy { it.key }
            .joinToString("|") { "${it.key}:${it.value}" }

    fun decodeAnswers(raw: String): Map<String, Int> =
        raw.split("|")
            .filter { it.isNotBlank() }
            .mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) {
                    val index = parts[1].toIntOrNull()
                    if (index != null) parts[0] to index else null
                } else {
                    null
                }
            }
            .toMap()
}
