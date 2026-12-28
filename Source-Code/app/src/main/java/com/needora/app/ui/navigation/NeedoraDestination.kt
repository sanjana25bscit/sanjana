package com.needora.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.ui.graphics.vector.ImageVector

enum class NeedoraDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val showInBottomBar: Boolean = true
) {
    HOME("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    REQUESTS("requests", "Requests", Icons.AutoMirrored.Rounded.ListAlt, Icons.AutoMirrored.Outlined.ListAlt),
    ACTIVITY(
        route = "activity",
        label = "Activities",
        selectedIcon = Icons.Rounded.CheckCircle,
        unselectedIcon = Icons.Outlined.CheckCircle,
        showInBottomBar = true
    ),
    SAVED(
        route = "saved",
        label = "Saved",
        selectedIcon = Icons.Rounded.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        showInBottomBar = true
    ),
    PROFILE("profile", "Profile", Icons.Rounded.Person, Icons.Outlined.Person),
    BOARD(
        route = "board",
        label = "Board",
        selectedIcon = Icons.Rounded.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        showInBottomBar = false
    ),
    EXPLORE(
        route = "explore",
        label = "Explore",
        selectedIcon = Icons.Rounded.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        showInBottomBar = false
    ),
    MANAGE(
        route = "manage",
        label = "Manage",
        selectedIcon = Icons.AutoMirrored.Rounded.FactCheck,
        unselectedIcon = Icons.AutoMirrored.Outlined.FactCheck,
        showInBottomBar = false
    ),
    LEARN(
        route = "learn",
        label = "Learning & Safety",
        selectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        showInBottomBar = false
    ),
    NOTIFICATIONS(
        route = "notifications",
        label = "Notification Center",
        selectedIcon = Icons.Rounded.Notifications,
        unselectedIcon = Icons.Outlined.Notifications,
        showInBottomBar = false
    )
}
