package com.needora.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.needora.app.data.model.ActivityItem
import com.needora.app.data.model.QuizAttempt
import com.needora.app.data.model.NeedCategory
import com.needora.app.data.model.NeedItem
import com.needora.app.data.model.NeedPriorityFilter
import com.needora.app.data.model.NeedSortOption
import com.needora.app.data.model.NeedUrgency
import com.needora.app.data.model.PriorityCriteriaConfig
import com.needora.app.data.model.RequestStatus
import com.needora.app.data.model.SavedProgressSummary
import com.needora.app.data.repository.AuthMode
import com.needora.app.data.repository.NeedRepository
import com.needora.app.data.repository.SavedProgressRepository
import com.needora.app.data.repository.SessionInfo
import com.needora.app.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NeedoraUiState(
    val allNeeds: List<NeedItem> = emptyList(),
    val recentActivities: List<ActivityItem> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: NeedCategory = NeedCategory.ALL,
    val urgentOnlyFilter: Boolean = false,
    val boardSearchQuery: String = "",
    val boardSelectedCategory: NeedCategory = NeedCategory.ALL,
    val boardPriorityFilter: NeedPriorityFilter = NeedPriorityFilter.ALL,
    val boardSortOption: NeedSortOption = NeedSortOption.PRIORITY_HIGH_LOW,
    val boardIncludeCompleted: Boolean = false,
    val priorityCriteria: PriorityCriteriaConfig = PriorityCriteriaConfig.DEFAULT,
    val darkThemeOverride: Boolean? = null,
    val hasCompletedOnboarding: Boolean = false,
    val sessionInfo: SessionInfo = SessionInfo(mode = AuthMode.SIGNED_OUT),
    val lastQuizAttempt: QuizAttempt? = null,
    val savedProgress: SavedProgressSummary = SavedProgressSummary(),
    val checklistProgress: Map<String, String> = emptyMap(),
    val preferencesLoaded: Boolean = false
) {
    val filteredNeeds: List<NeedItem>
        get() = allNeeds.filter { item ->
            val matchesCategory = selectedCategory == NeedCategory.ALL ||
                item.category == selectedCategory
            val matchesUrgency = !urgentOnlyFilter || item.urgency == NeedUrgency.URGENT
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.description.lowercase().contains(q) ||
                item.neighborhood.lowercase().contains(q) ||
                item.category.label.lowercase().contains(q) ||
                item.postedBy.lowercase().contains(q) ||
                item.urgency.priorityLabel.lowercase().contains(q)
            matchesCategory && matchesUrgency && matchesQuery
        }

    val boardNeeds: List<NeedItem>
        get() {
            val q = boardSearchQuery.trim().lowercase()
            val filtered = allNeeds.filter { item ->
                val matchesCompletion = boardIncludeCompleted || !item.isCompleted
                val matchesCategory = boardSelectedCategory == NeedCategory.ALL ||
                    item.category == boardSelectedCategory
                val matchesPriority = when (boardPriorityFilter) {
                    NeedPriorityFilter.ALL -> true
                    NeedPriorityFilter.HIGH -> item.urgency == NeedUrgency.URGENT
                    NeedPriorityFilter.MEDIUM -> item.urgency == NeedUrgency.TODAY
                    NeedPriorityFilter.LOW -> item.urgency == NeedUrgency.FLEXIBLE
                }
                val matchesQuery = q.isEmpty() ||
                    item.title.lowercase().contains(q) ||
                    item.description.lowercase().contains(q) ||
                    item.neighborhood.lowercase().contains(q) ||
                    item.category.label.lowercase().contains(q) ||
                    item.postedBy.lowercase().contains(q) ||
                    item.urgency.priorityLabel.lowercase().contains(q)
                matchesCompletion && matchesCategory && matchesPriority && matchesQuery
            }

            return when (boardSortOption) {
                NeedSortOption.PRIORITY_HIGH_LOW -> filtered.sortedWith(
                    compareBy<NeedItem> { it.isCompleted }
                        .thenByDescending { it.urgency.priorityRank }
                        .thenBy { it.title.lowercase() }
                )
                NeedSortOption.PRIORITY_LOW_HIGH -> filtered.sortedWith(
                    compareBy<NeedItem> { it.isCompleted }
                        .thenBy { it.urgency.priorityRank }
                        .thenBy { it.title.lowercase() }
                )
                NeedSortOption.TITLE_AZ -> filtered.sortedWith(
                    compareBy<NeedItem> { it.isCompleted }
                        .thenBy { it.title.lowercase() }
                )
                NeedSortOption.CATEGORY_AZ -> filtered.sortedWith(
                    compareBy<NeedItem> { it.isCompleted }
                        .thenBy { it.category.label.lowercase() }
                        .thenByDescending { it.urgency.priorityRank }
                )
                NeedSortOption.LOCATION_AZ -> filtered.sortedWith(
                    compareBy<NeedItem> { it.isCompleted }
                        .thenBy { it.neighborhood.lowercase() }
                        .thenByDescending { it.urgency.priorityRank }
                )
            }
        }

    val openRequestsCount: Int
        get() = allNeeds.count { !it.isCompleted }

    val urgentRequestsCount: Int
        get() = allNeeds.count { !it.isCompleted && it.urgency == NeedUrgency.URGENT }

    val highPriorityCount: Int
        get() = allNeeds.count { !it.isCompleted && it.urgency == NeedUrgency.URGENT }

    val mediumPriorityCount: Int
        get() = allNeeds.count { !it.isCompleted && it.urgency == NeedUrgency.TODAY }

    val lowPriorityCount: Int
        get() = allNeeds.count { !it.isCompleted && it.urgency == NeedUrgency.FLEXIBLE }

    val bookmarkedCount: Int
        get() = allNeeds.count { it.isBookmarked }

    val pendingCount: Int
        get() = allNeeds.count { it.status == RequestStatus.PENDING }

    val underReviewCount: Int
        get() = allNeeds.count { it.status == RequestStatus.UNDER_REVIEW }

    val approvedCount: Int
        get() = allNeeds.count { it.status == RequestStatus.APPROVED }

    val activeMyNeeds: List<NeedItem>
        get() = allNeeds.filter { it.isMine && !it.isCompleted }

    val completedMyNeeds: List<NeedItem>
        get() = allNeeds.filter { it.isMine && it.isCompleted }
}

private data class BoardFilterState(
    val searchQuery: String = "",
    val selectedCategory: NeedCategory = NeedCategory.ALL,
    val priorityFilter: NeedPriorityFilter = NeedPriorityFilter.ALL,
    val sortOption: NeedSortOption = NeedSortOption.PRIORITY_HIGH_LOW,
    val includeCompleted: Boolean = false
)

class NeedoraViewModel(
    private val needRepository: NeedRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val savedProgressRepository: SavedProgressRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow(NeedCategory.ALL)
    private val urgentOnlyFilter = MutableStateFlow(false)
    private val boardFilter = MutableStateFlow(BoardFilterState())
    private val persistedActivityIds = mutableSetOf<String>()

    init {
        viewModelScope.launch {
            val seedActivities = needRepository.activities.value
            val seedBookmarks = needRepository.needs.value.filter { it.isBookmarked }.map { it.id }
            persistedActivityIds.addAll(seedActivities.map { it.id })
            savedProgressRepository.seedIfNeeded(seedActivities, seedBookmarks)

            needRepository.activities.collect { activities ->
                activities
                    .filter { it.id !in persistedActivityIds }
                    .forEach { item ->
                        persistedActivityIds.add(item.id)
                        savedProgressRepository.saveActivity(item)
                    }
            }
        }
        viewModelScope.launch {
            savedProgressRepository.observeBookmarkedIds.collect { ids ->
                needRepository.syncBookmarks(ids)
            }
        }
    }

    val uiState: StateFlow<NeedoraUiState> = combine(
        needRepository.needs,
        needRepository.activities,
        searchQuery,
        selectedCategory,
        urgentOnlyFilter,
        boardFilter,
        preferencesRepository.priorityCriteria,
        preferencesRepository.darkThemeOverride,
        preferencesRepository.onboardingCompleted,
        preferencesRepository.sessionInfo,
        preferencesRepository.lastQuizAttempt,
        savedProgressRepository.observeActivities,
        savedProgressRepository.observeQuizResults,
        savedProgressRepository.observeBookmarkedIds,
        savedProgressRepository.observeProgress
    ) { values ->
        val board = values[5] as BoardFilterState
        @Suppress("UNCHECKED_CAST") val storedActivities = values[11] as List<ActivityItem>
        @Suppress("UNCHECKED_CAST") val storedQuizResults = values[12] as List<QuizAttempt>
        @Suppress("UNCHECKED_CAST") val storedBookmarks = values[13] as Set<String>
        @Suppress("UNCHECKED_CAST") val storedProgress = values[14] as Map<String, String>
        val checklistProgress = storedProgress.filterKeys {
            it.startsWith(SavedProgressRepository.CHECKLIST_PREFIX)
        }
        val checklistItemsDone = checklistProgress.values.sumOf {
            SavedProgressRepository.decodeChecklist(it).size
        }
        @Suppress("UNCHECKED_CAST")
        NeedoraUiState(
            allNeeds = values[0] as List<NeedItem>,
            recentActivities = if (storedActivities.isNotEmpty()) {
                storedActivities
            } else {
                values[1] as List<ActivityItem>
            },
            searchQuery = values[2] as String,
            selectedCategory = values[3] as NeedCategory,
            urgentOnlyFilter = values[4] as Boolean,
            boardSearchQuery = board.searchQuery,
            boardSelectedCategory = board.selectedCategory,
            boardPriorityFilter = board.priorityFilter,
            boardSortOption = board.sortOption,
            boardIncludeCompleted = board.includeCompleted,
            priorityCriteria = values[6] as PriorityCriteriaConfig,
            darkThemeOverride = values[7] as Boolean?,
            hasCompletedOnboarding = values[8] as Boolean,
            sessionInfo = values[9] as SessionInfo,
            lastQuizAttempt = values[10] as QuizAttempt?,
            savedProgress = SavedProgressSummary(
                activityCount = storedActivities.size,
                quizResultCount = storedQuizResults.size,
                bookmarkedCount = storedBookmarks.size,
                checklistItemsDone = checklistItemsDone,
                bestQuizPercent = storedQuizResults.maxOfOrNull { it.result.percentage } ?: 0,
                lastQuizPercent = storedQuizResults.firstOrNull()?.result?.percentage
            ),
            checklistProgress = checklistProgress,
            preferencesLoaded = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NeedoraUiState(
            allNeeds = needRepository.needs.value,
            recentActivities = needRepository.activities.value
        )
    )

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun selectCategory(category: NeedCategory) {
        selectedCategory.value = category
    }

    fun setUrgentOnly(enabled: Boolean) {
        urgentOnlyFilter.value = enabled
    }

    fun updateBoardSearchQuery(query: String) {
        boardFilter.value = boardFilter.value.copy(searchQuery = query)
    }

    fun selectBoardCategory(category: NeedCategory) {
        boardFilter.value = boardFilter.value.copy(selectedCategory = category)
    }

    fun selectBoardPriority(priority: NeedPriorityFilter) {
        boardFilter.value = boardFilter.value.copy(priorityFilter = priority)
    }

    fun selectBoardSort(sortOption: NeedSortOption) {
        boardFilter.value = boardFilter.value.copy(sortOption = sortOption)
    }

    fun setBoardIncludeCompleted(include: Boolean) {
        boardFilter.value = boardFilter.value.copy(includeCompleted = include)
    }

    fun clearBoardFilters() {
        boardFilter.value = BoardFilterState()
    }

    fun toggleBookmark(id: String) {
        needRepository.toggleBookmark(id)
        val isBookmarked = needRepository.needs.value.firstOrNull { it.id == id }?.isBookmarked == true
        viewModelScope.launch {
            savedProgressRepository.setBookmark(id, isBookmarked)
        }
    }

    fun toggleComplete(id: String, changedBy: String = "Coordinator") {
        needRepository.toggleComplete(id, changedBy)
    }

    fun updateRequestStatus(
        id: String,
        status: RequestStatus,
        note: String = "",
        changedBy: String = "Coordinator"
    ) {
        needRepository.updateStatus(id, status, note, changedBy)
    }

    fun updatePriorityCriteria(config: PriorityCriteriaConfig) {
        viewModelScope.launch {
            preferencesRepository.setPriorityCriteria(config)
        }
    }

    fun resetPriorityCriteria() {
        viewModelScope.launch {
            preferencesRepository.setPriorityCriteria(PriorityCriteriaConfig.DEFAULT)
        }
    }

    fun recordHumanReview(
        id: String,
        finalUrgency: NeedUrgency,
        suggestedUrgency: NeedUrgency,
        reviewerName: String,
        note: String
    ) {
        needRepository.recordHumanReview(
            id = id,
            finalUrgency = finalUrgency,
            suggestedUrgency = suggestedUrgency,
            reviewerName = reviewerName,
            note = note
        )
    }

    fun addNeed(
        title: String,
        description: String,
        category: NeedCategory,
        neighborhood: String,
        budgetLabel: String,
        urgency: NeedUrgency,
        requesterName: String = "You"
    ) {
        if (title.isBlank()) return
        needRepository.addNeed(
            title = title,
            description = description,
            category = category,
            neighborhood = neighborhood,
            budgetLabel = budgetLabel,
            urgency = urgency,
            requesterName = requesterName
        )
    }

    fun setDarkTheme(enabled: Boolean?) {
        viewModelScope.launch {
            preferencesRepository.setDarkThemeOverride(enabled)
        }
    }

    fun setOnboardingCompleted(completed: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted(completed)
        }
    }

    fun signInDemo(displayName: String, email: String) {
        viewModelScope.launch {
            preferencesRepository.setDemoSession(displayName, email)
        }
    }

    fun continueAsGuest() {
        viewModelScope.launch {
            preferencesRepository.setGuestSession()
        }
    }

    fun saveQuizAttempt(attempt: QuizAttempt) {
        viewModelScope.launch {
            preferencesRepository.saveQuizAttempt(attempt)
            savedProgressRepository.saveQuizAttempt(attempt)
        }
    }

    fun saveChecklistProgress(topicName: String, checkedItems: Set<String>) {
        viewModelScope.launch {
            savedProgressRepository.saveProgress(
                SavedProgressRepository.checklistKey(topicName),
                SavedProgressRepository.encodeChecklist(checkedItems)
            )
        }
    }

    fun clearQuizAttempt() {
        viewModelScope.launch {
            preferencesRepository.clearQuizAttempt()
        }
    }

    fun signOut() {
        viewModelScope.launch {
            preferencesRepository.signOut()
        }
    }

    companion object {
        fun factory(
            needRepository: NeedRepository,
            preferencesRepository: UserPreferencesRepository,
            savedProgressRepository: SavedProgressRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NeedoraViewModel(
                    needRepository,
                    preferencesRepository,
                    savedProgressRepository
                ) as T
            }
        }
    }
}
