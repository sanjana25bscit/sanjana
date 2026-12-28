package com.needora.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.needora.app.data.model.ActivityItem
import com.needora.app.data.model.NeedCategory
import com.needora.app.data.model.NeedItem
import com.needora.app.data.model.NeedUrgency
import com.needora.app.data.repository.AuthMode
import com.needora.app.data.repository.NeedRepository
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
    val darkThemeOverride: Boolean? = null,
    val hasCompletedOnboarding: Boolean = false,
    val sessionInfo: SessionInfo = SessionInfo(mode = AuthMode.SIGNED_OUT),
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
                item.category.label.lowercase().contains(q)
            matchesCategory && matchesUrgency && matchesQuery
        }

    val openRequestsCount: Int
        get() = allNeeds.count { !it.isCompleted }

    val urgentRequestsCount: Int
        get() = allNeeds.count { !it.isCompleted && it.urgency == NeedUrgency.URGENT }

    val bookmarkedCount: Int
        get() = allNeeds.count { it.isBookmarked }

    val activeMyNeeds: List<NeedItem>
        get() = allNeeds.filter { it.isMine && !it.isCompleted }

    val completedMyNeeds: List<NeedItem>
        get() = allNeeds.filter { it.isMine && it.isCompleted }
}

class NeedoraViewModel(
    private val needRepository: NeedRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow(NeedCategory.ALL)
    private val urgentOnlyFilter = MutableStateFlow(false)

    val uiState: StateFlow<NeedoraUiState> = combine(
        needRepository.needs,
        needRepository.activities,
        searchQuery,
        selectedCategory,
        urgentOnlyFilter,
        preferencesRepository.darkThemeOverride,
        preferencesRepository.onboardingCompleted,
        preferencesRepository.sessionInfo
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        NeedoraUiState(
            allNeeds = values[0] as List<NeedItem>,
            recentActivities = values[1] as List<ActivityItem>,
            searchQuery = values[2] as String,
            selectedCategory = values[3] as NeedCategory,
            urgentOnlyFilter = values[4] as Boolean,
            darkThemeOverride = values[5] as Boolean?,
            hasCompletedOnboarding = values[6] as Boolean,
            sessionInfo = values[7] as SessionInfo,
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

    fun toggleBookmark(id: String) {
        needRepository.toggleBookmark(id)
    }

    fun toggleComplete(id: String) {
        needRepository.toggleComplete(id)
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

    fun signOut() {
        viewModelScope.launch {
            preferencesRepository.signOut()
        }
    }

    companion object {
        fun factory(
            needRepository: NeedRepository,
            preferencesRepository: UserPreferencesRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NeedoraViewModel(needRepository, preferencesRepository) as T
            }
        }
    }
}
