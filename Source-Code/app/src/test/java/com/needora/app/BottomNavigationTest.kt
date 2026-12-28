package com.needora.app

import com.needora.app.data.repository.NeedRepository
import com.needora.app.ui.navigation.NeedoraDestination
import com.needora.app.viewmodel.NeedoraUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BottomNavigationTest {

    @Test
    fun bottomBar_containsExactlyHomeRequestsActivitiesSavedAndProfileInOrder() {
        val bottomTabs = NeedoraDestination.entries.filter { it.showInBottomBar }
        assertEquals(
            listOf(
                NeedoraDestination.HOME,
                NeedoraDestination.REQUESTS,
                NeedoraDestination.ACTIVITY,
                NeedoraDestination.SAVED,
                NeedoraDestination.PROFILE
            ),
            bottomTabs
        )
        assertEquals(
            listOf("Home", "Requests", "Activities", "Saved", "Profile"),
            bottomTabs.map { it.label }
        )
    }

    @Test
    fun secondaryDestinations_remainAccessibleViaDrawerAndRoutes() {
        val drawerOnly = NeedoraDestination.entries.filter { !it.showInBottomBar }
        assertTrue(drawerOnly.contains(NeedoraDestination.BOARD))
        assertTrue(drawerOnly.contains(NeedoraDestination.EXPLORE))
        assertTrue(drawerOnly.contains(NeedoraDestination.MANAGE))
        assertTrue(drawerOnly.contains(NeedoraDestination.LEARN))
        assertTrue(drawerOnly.contains(NeedoraDestination.NOTIFICATIONS))
    }

    @Test
    fun bookmarkedNeeds_matchesBookmarkedCountForSavedScreen() {
        val state = NeedoraUiState(allNeeds = NeedRepository.seedNeeds())
        assertEquals(state.bookmarkedCount, state.bookmarkedNeeds.size)
        assertTrue(state.bookmarkedNeeds.all { it.isBookmarked })
    }
}
