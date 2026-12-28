package com.needora.app

import com.needora.app.data.model.NeedCategory
import com.needora.app.data.repository.NeedRepository
import com.needora.app.viewmodel.NeedoraUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NeedoraUiStateTest {

    @Test
    fun defaultUiState_startsWithOnboardingIncomplete() {
        val state = NeedoraUiState()
        assertFalse(state.hasCompletedOnboarding)
        assertFalse(state.preferencesLoaded)
    }

    @Test
    fun filteredNeeds_filtersByCategoryAndSearchQuery() {
        val needs = NeedRepository.seedNeeds()
        val state = NeedoraUiState(
            allNeeds = needs,
            searchQuery = "wifi",
            selectedCategory = NeedCategory.TECH
        )
        assertEquals(0, state.filteredNeeds.size)

        val matched = state.copy(searchQuery = "wi-fi")
        assertEquals(1, matched.filteredNeeds.size)
        assertEquals("need-1", matched.filteredNeeds.first().id)
    }

    @Test
    fun counts_reflectBookmarkedAndActiveMyNeeds() {
        val state = NeedoraUiState(allNeeds = NeedRepository.seedNeeds())
        assertTrue(state.bookmarkedCount >= 1)
        assertTrue(state.activeMyNeeds.isNotEmpty())
        assertTrue(state.completedMyNeeds.isNotEmpty())
        assertEquals(state.allNeeds.size - 1, state.openRequestsCount)
        assertTrue(state.urgentRequestsCount >= 1)
        assertEquals(3, state.pendingCount)
        assertEquals(1, state.underReviewCount)
        assertEquals(1, state.approvedCount)
    }

    @Test
    fun urgentOnlyFilter_returnsOnlyUrgentNeeds() {
        val state = NeedoraUiState(
            allNeeds = NeedRepository.seedNeeds(),
            urgentOnlyFilter = true
        )
        assertTrue(state.filteredNeeds.isNotEmpty())
        assertTrue(state.filteredNeeds.all { it.urgency.name == "URGENT" })
    }
}
