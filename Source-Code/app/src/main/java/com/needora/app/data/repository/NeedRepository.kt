package com.needora.app.data.repository

import com.needora.app.data.model.ActivityItem
import com.needora.app.data.model.ActivityType
import com.needora.app.data.model.NeedCategory
import com.needora.app.data.model.NeedItem
import com.needora.app.data.model.NeedUrgency
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class NeedRepository {

    private val _needs = MutableStateFlow(seedNeeds())
    val needs: StateFlow<List<NeedItem>> = _needs.asStateFlow()

    private val _activities = MutableStateFlow(seedActivities())
    val activities: StateFlow<List<ActivityItem>> = _activities.asStateFlow()

    fun toggleBookmark(id: String) {
        var toggledTitle: String? = null
        var nowBookmarked = false
        _needs.update { list ->
            list.map { item ->
                if (item.id == id) {
                    toggledTitle = item.title
                    nowBookmarked = !item.isBookmarked
                    item.copy(isBookmarked = nowBookmarked)
                } else {
                    item
                }
            }
        }
        toggledTitle?.let { title ->
            prependActivity(
                title = if (nowBookmarked) "Bookmarked request" else "Removed bookmark",
                subtitle = title,
                type = ActivityType.SAVED
            )
        }
    }

    fun toggleComplete(id: String) {
        var toggledTitle: String? = null
        var nowCompleted = false
        _needs.update { list ->
            list.map { item ->
                if (item.id == id) {
                    toggledTitle = item.title
                    nowCompleted = !item.isCompleted
                    item.copy(isCompleted = nowCompleted)
                } else {
                    item
                }
            }
        }
        toggledTitle?.let { title ->
            prependActivity(
                title = if (nowCompleted) "Marked request completed" else "Reopened request",
                subtitle = title,
                type = if (nowCompleted) ActivityType.COMPLETED else ActivityType.UPDATE
            )
        }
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
        val cleanTitle = title.trim()
        val resolvedCategory = if (category == NeedCategory.ALL) NeedCategory.ERRANDS else category
        val cleanRequester = requesterName.trim().ifBlank { "You" }
        val newItem = NeedItem(
            id = UUID.randomUUID().toString(),
            title = cleanTitle,
            description = description.trim(),
            category = resolvedCategory,
            neighborhood = neighborhood.trim().ifBlank { "Nearby" },
            budgetLabel = budgetLabel.trim().ifBlank { "Volunteer" },
            urgency = urgency,
            postedBy = cleanRequester,
            isMine = true
        )
        _needs.update { list -> listOf(newItem) + list }
        prependActivity(
            title = if (urgency == NeedUrgency.URGENT) "Posted urgent request" else "Posted new request",
            subtitle = "$cleanTitle • ${newItem.neighborhood} ($cleanRequester)",
            type = if (urgency == NeedUrgency.URGENT) ActivityType.URGENT else ActivityType.POSTED
        )
    }

    private fun prependActivity(title: String, subtitle: String, type: ActivityType) {
        val entry = ActivityItem(
            id = UUID.randomUUID().toString(),
            title = title,
            subtitle = subtitle,
            timeLabel = "Just now",
            type = type
        )
        _activities.update { list -> (listOf(entry) + list).take(20) }
    }

    companion object {
        fun seedNeeds(): List<NeedItem> = listOf(
            NeedItem(
                id = "need-1",
                title = "Fix Wi-Fi router dead zone",
                description = "Need help configuring a mesh repeater in a 2-bedroom apartment.",
                category = NeedCategory.TECH,
                neighborhood = "Indiranagar",
                budgetLabel = "₹600",
                urgency = NeedUrgency.TODAY,
                isBookmarked = true,
                postedBy = "Ananya R."
            ),
            NeedItem(
                id = "need-2",
                title = "Assemble flat-pack study desk",
                description = "Standard wooden desk with two drawers. Tools available on site.",
                category = NeedCategory.HOME,
                neighborhood = "Koramangala",
                budgetLabel = "₹850",
                urgency = NeedUrgency.FLEXIBLE,
                postedBy = "Rohan M."
            ),
            NeedItem(
                id = "need-3",
                title = "Weekend Python tutoring session",
                description = "2-hour beginner session covering lists, dicts, and simple scripts.",
                category = NeedCategory.TUTORING,
                neighborhood = "HSR Layout",
                budgetLabel = "₹700/hr",
                urgency = NeedUrgency.FLEXIBLE,
                postedBy = "Meera K."
            ),
            NeedItem(
                id = "need-4",
                title = "Pick up urgent pharmacy parcel",
                description = "Collect prescription package from central clinic before 7 PM.",
                category = NeedCategory.ERRANDS,
                neighborhood = "Jayanagar",
                budgetLabel = "₹250",
                urgency = NeedUrgency.URGENT,
                postedBy = "Vikram S."
            ),
            NeedItem(
                id = "need-5",
                title = "Product photos for handmade candles",
                description = "Looking for clean daylight shots for 10 ceramic candle jars.",
                category = NeedCategory.CREATIVE,
                neighborhood = "Whitefield",
                budgetLabel = "₹1,500",
                urgency = NeedUrgency.FLEXIBLE,
                postedBy = "Nisha T."
            ),
            NeedItem(
                id = "need-6",
                title = "Morning yoga stretch guidance",
                description = "Beginner-friendly 45-minute mobility routine at home or park.",
                category = NeedCategory.WELLNESS,
                neighborhood = "JP Nagar",
                budgetLabel = "₹500",
                urgency = NeedUrgency.TODAY,
                postedBy = "You",
                isMine = true
            )
        )

        fun seedActivities(): List<ActivityItem> = listOf(
            ActivityItem(
                id = "act-1",
                title = "Urgent relief request posted",
                subtitle = "Pick up urgent pharmacy parcel • Jayanagar",
                timeLabel = "12m ago",
                type = ActivityType.URGENT
            ),
            ActivityItem(
                id = "act-2",
                title = "Bookmarked request",
                subtitle = "Fix Wi-Fi router dead zone • Indiranagar",
                timeLabel = "45m ago",
                type = ActivityType.SAVED
            ),
            ActivityItem(
                id = "act-3",
                title = "Your request is active",
                subtitle = "Morning yoga stretch guidance • JP Nagar",
                timeLabel = "2h ago",
                type = ActivityType.POSTED
            ),
            ActivityItem(
                id = "act-4",
                title = "Community update",
                subtitle = "3 helpers active in nearby neighborhoods",
                timeLabel = "Today",
                type = ActivityType.UPDATE
            )
        )
    }
}
