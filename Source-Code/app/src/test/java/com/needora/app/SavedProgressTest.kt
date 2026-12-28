package com.needora.app

import com.needora.app.data.local.ActivityLogEntity
import com.needora.app.data.local.BookmarkedRequestEntity
import com.needora.app.data.local.ProgressEntity
import com.needora.app.data.local.QuizResultEntity
import com.needora.app.data.local.SavedProgressDao
import com.needora.app.data.model.ActivityItem
import com.needora.app.data.model.ActivityLibrary
import com.needora.app.data.model.ActivityType
import com.needora.app.data.repository.NeedRepository
import com.needora.app.data.repository.SavedProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class SavedProgressTest {

    @Test
    fun checklistEncoding_roundTrips() {
        val items = setOf("My family knows the meeting place.", "Emergency numbers are saved in my phone.")
        val encoded = SavedProgressRepository.encodeChecklist(items)
        assertEquals(items, SavedProgressRepository.decodeChecklist(encoded))
        assertEquals(emptySet<String>(), SavedProgressRepository.decodeChecklist(""))
        assertEquals("learning_checklist_PREPAREDNESS", SavedProgressRepository.checklistKey("PREPAREDNESS"))
    }

    @Test
    fun needRepository_syncBookmarks_restoresSavedFlagsWithoutAddingActivity() {
        val repository = NeedRepository()
        val initialActivities = repository.activities.value.size
        repository.syncBookmarks(setOf("need-3", "need-6"))

        val needs = repository.needs.value
        assertEquals(setOf("need-3", "need-6"), needs.filter { it.isBookmarked }.map { it.id }.toSet())
        assertEquals(initialActivities, repository.activities.value.size)
    }

    @Test
    fun repository_seedsOnceAndPersistsActivitiesBookmarksQuizAndProgress() = runBlocking {
        val dao = FakeSavedProgressDao()
        val repository = SavedProgressRepository(dao)
        val seedActivity = ActivityItem("act-seed", "Bookmarked request", "Water kit", "Just now", ActivityType.SAVED)

        repository.seedIfNeeded(listOf(seedActivity), listOf("need-1", "need-3"))
        repository.seedIfNeeded(listOf(ActivityItem("act-other", "Ignored", "", "", ActivityType.UPDATE)), emptyList())

        assertEquals(1, repository.observeActivities.first().size)
        assertEquals("Bookmarked request", repository.observeActivities.first().first().title)
        assertEquals(ActivityType.SAVED, repository.observeActivities.first().first().type)
        assertEquals(setOf("need-1", "need-3"), repository.observeBookmarkedIds.first())

        repository.setBookmark("need-3", false)
        repository.setBookmark("need-9", true)
        assertEquals(setOf("need-1", "need-9"), repository.observeBookmarkedIds.first())

        val answers = ActivityLibrary.questions.associate { it.id to it.correctOptionIndex }
        val attempt = ActivityLibrary.buildAttempt(answers, completedAt = "2026-12-28 20:00")
        repository.saveQuizAttempt(attempt)
        assertEquals(1, repository.observeQuizResults.first().size)
        val restored = repository.observeQuizResults.first().first()
        assertEquals(100, restored.result.percentage)
        assertEquals(12, restored.reviews.size)
        assertEquals("2026-12-28 20:00", restored.completedAt)

        repository.saveProgress(SavedProgressRepository.checklistKey("PREPAREDNESS"), "Item A|Item B")
        assertEquals(
            setOf("Item A", "Item B"),
            SavedProgressRepository.decodeChecklist(
                repository.observeProgress.first()[SavedProgressRepository.checklistKey("PREPAREDNESS")]!!
            )
        )
    }

    private class FakeSavedProgressDao : SavedProgressDao {
        private val activities = MutableStateFlow<List<ActivityLogEntity>>(emptyList())
        private val quizResults = MutableStateFlow<List<QuizResultEntity>>(emptyList())
        private val bookmarks = MutableStateFlow<List<BookmarkedRequestEntity>>(emptyList())
        private val progress = MutableStateFlow<List<ProgressEntity>>(emptyList())

        override fun observeActivities(): Flow<List<ActivityLogEntity>> = activities
        override suspend fun insertActivity(activity: ActivityLogEntity) {
            activities.value = (activities.value.filterNot { it.id == activity.id } + activity)
                .sortedByDescending { it.createdAt }
        }
        override suspend fun insertActivities(activities: List<ActivityLogEntity>) {
            activities.forEach { insertActivity(it) }
        }
        override suspend fun clearActivities() {
            activities.value = emptyList()
        }

        override fun observeQuizResults(): Flow<List<QuizResultEntity>> = quizResults
        override suspend fun insertQuizResult(result: QuizResultEntity) {
            quizResults.value = listOf(result) + quizResults.value.filterNot { it.answers == result.answers }
        }
        override suspend fun clearQuizResults() {
            quizResults.value = emptyList()
        }

        override fun observeBookmarks(): Flow<List<BookmarkedRequestEntity>> = bookmarks
        override suspend fun insertBookmark(bookmark: BookmarkedRequestEntity) {
            bookmarks.value = (bookmarks.value.filterNot { it.requestId == bookmark.requestId } + bookmark)
                .sortedByDescending { it.savedAt }
        }
        override suspend fun insertBookmarks(bookmarks: List<BookmarkedRequestEntity>) {
            bookmarks.forEach { insertBookmark(it) }
        }
        override suspend fun deleteBookmark(requestId: String) {
            bookmarks.value = bookmarks.value.filterNot { it.requestId == requestId }
        }
        override suspend fun clearBookmarks() {
            bookmarks.value = emptyList()
        }

        override fun observeProgress(): Flow<List<ProgressEntity>> = progress
        override suspend fun getProgressValue(key: String): String? =
            progress.value.firstOrNull { it.key == key }?.value
        override suspend fun insertProgress(entry: ProgressEntity) {
            progress.value = (progress.value.filterNot { it.key == entry.key } + entry)
        }
        override suspend fun deleteProgress(key: String) {
            progress.value = progress.value.filterNot { it.key == key }
        }
    }
}
