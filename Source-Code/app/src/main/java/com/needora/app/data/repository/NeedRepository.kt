package com.needora.app.data.repository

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

    fun toggleBookmark(id: String) {
        _needs.update { list ->
            list.map { item ->
                if (item.id == id) item.copy(isBookmarked = !item.isBookmarked) else item
            }
        }
    }

    fun toggleComplete(id: String) {
        _needs.update { list ->
            list.map { item ->
                if (item.id == id) item.copy(isCompleted = !item.isCompleted) else item
            }
        }
    }

    fun addNeed(
        title: String,
        description: String,
        category: NeedCategory,
        neighborhood: String,
        budgetLabel: String,
        urgency: NeedUrgency
    ) {
        val newItem = NeedItem(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            description = description.trim(),
            category = if (category == NeedCategory.ALL) NeedCategory.ERRANDS else category,
            neighborhood = neighborhood.trim().ifBlank { "Nearby" },
            budgetLabel = budgetLabel.trim().ifBlank { "Negotiable" },
            urgency = urgency,
            postedBy = "You",
            isMine = true
        )
        _needs.update { list -> listOf(newItem) + list }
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
    }
}
