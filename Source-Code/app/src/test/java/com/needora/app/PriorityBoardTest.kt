package com.needora.app

import com.needora.app.data.model.NeedCategory
import com.needora.app.data.model.NeedPriorityFilter
import com.needora.app.data.model.NeedSortOption
import com.needora.app.data.model.NeedUrgency
import com.needora.app.data.repository.NeedRepository
import com.needora.app.viewmodel.NeedoraUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PriorityBoardTest {

    @Test
    fun urgencyLevels_mapToHighMediumLowPriorityLabels() {
        assertEquals("High", NeedUrgency.URGENT.priorityLabel)
        assertEquals("Medium", NeedUrgency.TODAY.priorityLabel)
        assertEquals("Low", NeedUrgency.FLEXIBLE.priorityLabel)
        assertTrue(NeedUrgency.URGENT.priorityRank > NeedUrgency.TODAY.priorityRank)
        assertTrue(NeedUrgency.TODAY.priorityRank > NeedUrgency.FLEXIBLE.priorityRank)
    }

    @Test
    fun boardNeeds_sortsHighToLowAndLowToHigh() {
        val base = NeedoraUiState(allNeeds = NeedRepository.seedNeeds())

        val highFirst = base.copy(boardSortOption = NeedSortOption.PRIORITY_HIGH_LOW).boardNeeds
        assertEquals(NeedUrgency.URGENT, highFirst.first().urgency)
        assertEquals(NeedUrgency.FLEXIBLE, highFirst.last().urgency)

        val lowFirst = base.copy(boardSortOption = NeedSortOption.PRIORITY_LOW_HIGH).boardNeeds
        assertEquals(NeedUrgency.FLEXIBLE, lowFirst.first().urgency)
        assertEquals(NeedUrgency.URGENT, lowFirst.last().urgency)
    }

    @Test
    fun boardNeeds_filtersByPriorityCategoryAndSearchQuery() {
        val needs = NeedRepository.seedNeeds()
        val highOnly = NeedoraUiState(
            allNeeds = needs,
            boardPriorityFilter = NeedPriorityFilter.HIGH
        )
        assertTrue(highOnly.boardNeeds.isNotEmpty())
        assertTrue(highOnly.boardNeeds.all { it.urgency == NeedUrgency.URGENT })

        val mediumTech = NeedoraUiState(
            allNeeds = needs,
            boardPriorityFilter = NeedPriorityFilter.MEDIUM,
            boardSelectedCategory = NeedCategory.TECH,
            boardSearchQuery = "indiranagar"
        )
        assertEquals(1, mediumTech.boardNeeds.size)
        assertEquals("need-1", mediumTech.boardNeeds.first().id)

        val byPriorityWord = NeedoraUiState(
            allNeeds = needs,
            boardSearchQuery = "high"
        )
        assertTrue(byPriorityWord.boardNeeds.isNotEmpty())
        assertTrue(byPriorityWord.boardNeeds.all { it.urgency == NeedUrgency.URGENT })
    }

    @Test
    fun boardNeeds_sortsByTitleAndLocationAndHidesCompletedByDefault() {
        val modified = NeedRepository.seedNeeds().map { item ->
            if (item.id == "need-4") item.copy(isCompleted = true) else item
        }
        val defaultBoard = NeedoraUiState(allNeeds = modified)
        assertTrue(defaultBoard.boardNeeds.none { it.id == "need-4" })
        assertEquals(0, defaultBoard.highPriorityCount)

        val withDone = defaultBoard.copy(boardIncludeCompleted = true)
        assertTrue(withDone.boardNeeds.any { it.id == "need-4" })

        val byTitle = withDone.copy(boardSortOption = NeedSortOption.TITLE_AZ).boardNeeds
            .filter { !it.isCompleted }
        assertEquals(byTitle.sortedBy { it.title.lowercase() }, byTitle)

        val byLocation = withDone.copy(boardSortOption = NeedSortOption.LOCATION_AZ).boardNeeds
            .filter { !it.isCompleted }
        assertEquals(byLocation.sortedBy { it.neighborhood.lowercase() }, byLocation)
    }
}
