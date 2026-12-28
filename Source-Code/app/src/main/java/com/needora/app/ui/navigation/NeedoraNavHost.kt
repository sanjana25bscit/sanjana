package com.needora.app.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.needora.app.data.model.ActivityLibrary
import com.needora.app.data.model.NeedCategory
import com.needora.app.data.model.NeedPriorityFilter
import com.needora.app.data.model.NeedSortOption
import com.needora.app.data.model.NeedUrgency
import com.needora.app.data.model.PriorityCriteriaConfig
import com.needora.app.data.model.QuizAttempt
import com.needora.app.data.model.RequestStatus
import com.needora.app.data.model.UserProfile
import com.needora.app.data.repository.AuthMode
import com.needora.app.ui.components.OfflineStatusBanner
import com.needora.app.ui.components.StatusConfirmationDialog
import com.needora.app.ui.screens.ExploreScreen
import com.needora.app.ui.screens.HomeScreen
import com.needora.app.ui.screens.InteractiveActivityScreen
import com.needora.app.ui.screens.LearningAwarenessScreen
import com.needora.app.ui.screens.NotificationCenterScreen
import com.needora.app.ui.screens.PriorityBoardScreen
import com.needora.app.ui.screens.QuizResultScreen
import com.needora.app.ui.screens.PriorityCriteriaScreen
import com.needora.app.ui.screens.ProfileScreen
import com.needora.app.ui.screens.RequestDetailsScreen
import com.needora.app.ui.screens.RequestManagementScreen
import com.needora.app.ui.screens.RequestsScreen
import com.needora.app.ui.screens.SavedScreen
import com.needora.app.ui.screens.SubmitRequestScreen
import com.needora.app.viewmodel.NeedoraUiState
import kotlinx.coroutines.launch

private const val SUBMIT_REQUEST_ROUTE = "submit_request"
private const val PRIORITY_CRITERIA_ROUTE = "priority_criteria"
private const val REQUEST_DETAILS_ROUTE = "request_details/{requestId}"
private const val QUIZ_RESULT_ROUTE = "quiz_result"
private fun requestDetailsRoute(requestId: String) = "request_details/$requestId"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeedoraNavHost(
    uiState: NeedoraUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (NeedCategory) -> Unit,
    onToggleUrgentOnly: (Boolean) -> Unit,
    onBoardSearchQueryChange: (String) -> Unit,
    onBoardSelectCategory: (NeedCategory) -> Unit,
    onBoardSelectPriority: (NeedPriorityFilter) -> Unit,
    onBoardSelectSort: (NeedSortOption) -> Unit,
    onBoardSetIncludeCompleted: (Boolean) -> Unit,
    onBoardClearFilters: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleComplete: (String) -> Unit,
    onUpdateRequestStatus: (String, RequestStatus, String, String) -> Unit = { _, _, _, _ -> },
    onUpdatePriorityCriteria: (PriorityCriteriaConfig) -> Unit = {},
    onResetPriorityCriteria: () -> Unit = {},
    onRecordHumanReview: (String, NeedUrgency, NeedUrgency, String, String) -> Unit = { _, _, _, _, _ -> },
    onAddNeed: (String, String, NeedCategory, String, String, NeedUrgency, String) -> Unit,
    onSetDarkTheme: (Boolean?) -> Unit,
    onReplayOnboarding: () -> Unit = {},
    onSignOut: () -> Unit = {},
    lastQuizAttempt: QuizAttempt? = null,
    onSaveQuizAttempt: (QuizAttempt) -> Unit = {},
    onClearQuizAttempt: () -> Unit = {},
    onSaveChecklist: (String, Set<String>) -> Unit = { _, _ -> },
    onMarkNotificationRead: (String) -> Unit = {},
    onMarkAllNotificationsRead: () -> Unit = {},
    onDismissNotification: (String) -> Unit = {},
    onClearNotifications: () -> Unit = {},
    onUpdateProfile: (UserProfile) -> Unit = {},
    onCheckConnectivity: () -> Boolean = { true }
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: NeedoraDestination.HOME.route
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var pendingQuickChangeId by remember { mutableStateOf<String?>(null) }
    var selectedQuizAttempt by remember { mutableStateOf<QuizAttempt?>(null) }
    val reviewerName = if (uiState.sessionInfo.mode == AuthMode.LOCAL_MEMBER) {
        uiState.userProfile.displayName.ifBlank { uiState.sessionInfo.displayName.ifBlank { "Coordinator" } }
    } else {
        "Coordinator"
    }
    val pendingQuickChangeItem = pendingQuickChangeId?.let { id ->
        uiState.allNeeds.firstOrNull { it.id == id }
    }
    val pendingQuickTarget = pendingQuickChangeItem?.let { item ->
        if (item.isCompleted) RequestStatus.PENDING else RequestStatus.COMPLETED
    }

    fun requestQuickToggleComplete(id: String) {
        pendingQuickChangeId = id
    }

    fun navigateTo(destination: NeedoraDestination) {
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openSubmitRequest() {
        navController.navigate(SUBMIT_REQUEST_ROUTE) {
            launchSingleTop = true
        }
    }

    fun openRequestDetails(requestId: String) {
        val cleanId = requestId.trim()
        if (cleanId.isEmpty()) return
        navController.navigate(requestDetailsRoute(cleanId)) {
            launchSingleTop = true
        }
    }

    fun openPriorityCriteria() {
        navController.navigate(PRIORITY_CRITERIA_ROUTE) {
            launchSingleTop = true
        }
    }

    fun openQuizResult(attempt: QuizAttempt? = null) {
        selectedQuizAttempt = attempt
        navController.navigate(QUIZ_RESULT_ROUTE) {
            launchSingleTop = true
        }
    }

    fun openNotificationTarget(route: String) {
        when {
            route == PRIORITY_CRITERIA_ROUTE -> openPriorityCriteria()
            route == QUIZ_RESULT_ROUTE -> openQuizResult()
            route.startsWith("request_details/") -> {
                openRequestDetails(route.removePrefix("request_details/"))
            }
            else -> NeedoraDestination.entries.firstOrNull { it.route == route }
                ?.let { navigateTo(it) }
        }
    }

    val isSubmitRoute = currentRoute == SUBMIT_REQUEST_ROUTE
    val isDetailsRoute = currentRoute == REQUEST_DETAILS_ROUTE
    val isCriteriaRoute = currentRoute == PRIORITY_CRITERIA_ROUTE
    val isQuizResultRoute = currentRoute == QUIZ_RESULT_ROUTE
    val isNotificationsRoute = currentRoute == NeedoraDestination.NOTIFICATIONS.route
    val isSubScreen = isSubmitRoute || isDetailsRoute || isCriteriaRoute ||
        isQuizResultRoute || isNotificationsRoute
    val detailRequestId = if (isDetailsRoute) {
        backStackEntry?.arguments?.getString("requestId")
    } else {
        null
    }
    val detailItem = detailRequestId?.let { id -> uiState.allNeeds.firstOrNull { it.id == id } }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !isSubScreen,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Needora",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (uiState.sessionInfo.mode == AuthMode.LOCAL_MEMBER) {
                            "${uiState.userProfile.displayName} • ${uiState.userProfile.role.label}"
                        } else {
                            "Guest mode • Relief & Support"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                NeedoraDestination.entries.forEach { destination ->
                    val selected = currentRoute == destination.route
                    NavigationDrawerItem(
                        label = {
                            Text(
                                when (destination) {
                                    NeedoraDestination.HOME -> "Dashboard"
                                    NeedoraDestination.BOARD -> "Prioritization Board"
                                    NeedoraDestination.LEARN -> "Learning & Awareness"
                                    NeedoraDestination.ACTIVITY -> if (lastQuizAttempt?.isFinalized == true) {
                                        "Activities • Completed"
                                    } else {
                                        "Activities & Quiz"
                                    }
                                    NeedoraDestination.SAVED -> if (uiState.bookmarkedCount > 0) {
                                        "Saved (${uiState.bookmarkedCount})"
                                    } else {
                                        "Saved"
                                    }
                                    NeedoraDestination.NOTIFICATIONS -> if (uiState.unreadNotificationsCount > 0) {
                                        "Notification Center (${uiState.unreadNotificationsCount})"
                                    } else {
                                        destination.label
                                    }
                                    else -> destination.label
                                }
                            )
                        },
                        selected = selected,
                        icon = {
                            Icon(
                                imageVector = if (selected) {
                                    destination.selectedIcon
                                } else {
                                    destination.unselectedIcon
                                },
                                contentDescription = destination.label
                            )
                        },
                        onClick = {
                            scope.launch { drawerState.close() }
                            navigateTo(destination)
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }

                NavigationDrawerItem(
                    label = { Text("Submit Relief Request") },
                    selected = isSubmitRoute,
                    icon = { Icon(Icons.Rounded.AddCircleOutline, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        openSubmitRequest()
                    },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Assessment Criteria") },
                    selected = isCriteriaRoute,
                    icon = { Icon(Icons.Outlined.Balance, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        openPriorityCriteria()
                    },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                NavigationDrawerItem(
                    label = { Text("Replay Onboarding") },
                    selected = false,
                    icon = { Icon(Icons.Rounded.Replay, contentDescription = null) },
                    onClick = {
                        scope.launch { drawerState.close() }
                        onReplayOnboarding()
                    },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
                NavigationDrawerItem(
                    label = {
                        Text(
                            if (uiState.sessionInfo.mode == AuthMode.GUEST) {
                                "Sign In / Register"
                            } else {
                                "Sign Out"
                            }
                        )
                    },
                    selected = false,
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null
                        )
                    },
                    onClick = {
                        scope.launch { drawerState.close() }
                        onSignOut()
                    },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                when (currentRoute) {
                    NeedoraDestination.HOME.route -> {
                        TopAppBar(
                            title = {
                                Text(
                                    text = "Needora",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            },
                            navigationIcon = {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Menu,
                                        contentDescription = "Open navigation menu"
                                    )
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { navigateTo(NeedoraDestination.NOTIFICATIONS) }
                                ) {
                                    BadgedBox(
                                        badge = {
                                            if (uiState.unreadNotificationsCount > 0) {
                                                Badge {
                                                    Text("${uiState.unreadNotificationsCount}")
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Notifications,
                                            contentDescription = "Open notification center"
                                        )
                                    }
                                }
                                IconButton(onClick = { navigateTo(NeedoraDestination.PROFILE) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = "Open profile"
                                    )
                                }
                            }
                        )
                    }

                    NeedoraDestination.LEARN.route,
                    NeedoraDestination.ACTIVITY.route,
                    NeedoraDestination.SAVED.route -> {
                        TopAppBar(
                            title = {
                                Text(
                                    text = when (currentRoute) {
                                        NeedoraDestination.ACTIVITY.route -> "Activities"
                                        NeedoraDestination.SAVED.route -> "Saved"
                                        else -> "Learning & Awareness"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            },
                            navigationIcon = {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Menu,
                                        contentDescription = "Open navigation menu"
                                    )
                                }
                            }
                        )
                    }

                    SUBMIT_REQUEST_ROUTE -> {
                        TopAppBar(
                            title = { Text("Submit Relief Request") },
                            navigationIcon = {
                                IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back"
                                    )
                                }
                            }
                        )
                    }

                    PRIORITY_CRITERIA_ROUTE -> {
                        TopAppBar(
                            title = { Text("Assessment Criteria") },
                            navigationIcon = {
                                IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back"
                                    )
                                }
                            }
                        )
                    }

                    QUIZ_RESULT_ROUTE -> {
                        TopAppBar(
                            title = { Text("Activity Result") },
                            navigationIcon = {
                                IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back"
                                    )
                                }
                            }
                        )
                    }

                    NeedoraDestination.NOTIFICATIONS.route -> {
                        TopAppBar(
                            title = { Text("Notification Center") },
                            navigationIcon = {
                                IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back"
                                    )
                                }
                            }
                        )
                    }

                    REQUEST_DETAILS_ROUTE -> {
                        TopAppBar(
                            title = { Text("Request Details") },
                            navigationIcon = {
                                IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back"
                                    )
                                }
                            },
                            actions = {
                                if (detailItem != null) {
                                    IconButton(onClick = { onToggleBookmark(detailItem.id) }) {
                                        Icon(
                                            imageVector = if (detailItem.isBookmarked) {
                                                Icons.Rounded.Bookmark
                                            } else {
                                                Icons.Outlined.BookmarkBorder
                                            },
                                            contentDescription = if (detailItem.isBookmarked) {
                                                "Remove bookmark"
                                            } else {
                                                "Bookmark request"
                                            }
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
            },
            bottomBar = {
                if (!isSubScreen) {
                    NavigationBar {
                        NeedoraDestination.entries
                            .filter { it.showInBottomBar }
                            .forEach { destination ->
                            val selected = currentRoute == destination.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) {
                                            destination.selectedIcon
                                        } else {
                                            destination.unselectedIcon
                                        },
                                        contentDescription = destination.label
                                    )
                                },
                                label = { Text(destination.label) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(modifier = Modifier.padding(innerPadding)) {
                AnimatedVisibility(
                    visible = !uiState.isOnline,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    OfflineStatusBanner(
                        onRetry = {
                            val online = onCheckConnectivity()
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (online) {
                                        "Back online — local Room database is up to date"
                                    } else {
                                        "Still offline — viewing saved Room data"
                                    }
                                )
                            }
                        }
                    )
                }
                NavHost(
                    navController = navController,
                    startDestination = NeedoraDestination.HOME.route,
                    modifier = Modifier.weight(1f),
                    enterTransition = {
                        fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                            scaleIn(initialScale = 0.98f, animationSpec = tween(240, easing = FastOutSlowInEasing))
                    },
                    exitTransition = {
                        fadeOut(tween(180, easing = FastOutSlowInEasing))
                    },
                    popEnterTransition = {
                        fadeIn(tween(220, easing = FastOutSlowInEasing))
                    },
                    popExitTransition = {
                        fadeOut(tween(180, easing = FastOutSlowInEasing))
                    }
                ) {
                composable(NeedoraDestination.HOME.route) {
                    HomeScreen(
                        uiState = uiState,
                        onSearchQueryChange = onSearchQueryChange,
                        onSelectCategory = onSelectCategory,
                        onToggleUrgentOnly = onToggleUrgentOnly,
                        onToggleBookmark = onToggleBookmark,
                        onQuickPostNeed = { openSubmitRequest() },
                        onQuickExplore = {
                            onBoardSelectPriority(NeedPriorityFilter.ALL)
                            navigateTo(NeedoraDestination.BOARD)
                        },
                        onQuickRequests = { navigateTo(NeedoraDestination.REQUESTS) },
                        onQuickSaved = { navigateTo(NeedoraDestination.SAVED) },
                        onQuickUrgentBoard = {
                            onBoardSelectPriority(NeedPriorityFilter.HIGH)
                            navigateTo(NeedoraDestination.BOARD)
                        },
                        onQuickManage = { navigateTo(NeedoraDestination.MANAGE) },
                        onQuickLearn = { navigateTo(NeedoraDestination.LEARN) },
                        onQuickActivity = { navigateTo(NeedoraDestination.ACTIVITY) },
                        quizCompleted = lastQuizAttempt?.isFinalized == true,
                        onOpenRequestDetails = { id -> openRequestDetails(id) }
                    )
                }
                composable(NeedoraDestination.BOARD.route) {
                    PriorityBoardScreen(
                        uiState = uiState,
                        onSearchQueryChange = onBoardSearchQueryChange,
                        onSelectCategory = onBoardSelectCategory,
                        onSelectPriority = onBoardSelectPriority,
                        onSelectSort = onBoardSelectSort,
                        onSetIncludeCompleted = onBoardSetIncludeCompleted,
                        onClearFilters = onBoardClearFilters,
                        onToggleBookmark = onToggleBookmark,
                        onToggleComplete = { id -> requestQuickToggleComplete(id) },
                        onOpenSubmitScreen = { openSubmitRequest() },
                        onOpenRequestDetails = { id -> openRequestDetails(id) },
                        onOpenCriteriaSettings = { openPriorityCriteria() }
                    )
                }
                composable(PRIORITY_CRITERIA_ROUTE) {
                    PriorityCriteriaScreen(
                        config = uiState.priorityCriteria,
                        sampleRequests = uiState.allNeeds,
                        onUpdateConfig = onUpdatePriorityCriteria,
                        onResetConfig = onResetPriorityCriteria,
                        onOpenRequestDetails = { id -> openRequestDetails(id) }
                    )
                }
                composable(NeedoraDestination.EXPLORE.route) {
                    ExploreScreen(
                        uiState = uiState,
                        onSelectCategory = { category ->
                            onSelectCategory(category)
                            onToggleUrgentOnly(false)
                            navigateTo(NeedoraDestination.HOME)
                        },
                        onOpenLearning = { navigateTo(NeedoraDestination.LEARN) },
                        onOpenActivity = { navigateTo(NeedoraDestination.ACTIVITY) }
                    )
                }
                composable(NeedoraDestination.REQUESTS.route) {
                    RequestsScreen(
                        activeNeeds = uiState.activeMyNeeds,
                        completedNeeds = uiState.completedMyNeeds,
                        onToggleComplete = { id -> requestQuickToggleComplete(id) },
                        onToggleBookmark = onToggleBookmark,
                        onAddNeed = { title, desc, cat, area, budget, urgency ->
                            onAddNeed(title, desc, cat, area, budget, urgency, "You")
                        },
                        onOpenSubmitScreen = { openSubmitRequest() },
                        onOpenRequestDetails = { id -> openRequestDetails(id) }
                    )
                }
                composable(NeedoraDestination.MANAGE.route) {
                    RequestManagementScreen(
                        allNeeds = uiState.allNeeds,
                        reviewerName = reviewerName,
                        onUpdateStatus = { id, status, note, changedBy ->
                            onUpdateRequestStatus(id, status, note, changedBy)
                            scope.launch {
                                snackbarHostState.showSnackbar("Status updated to ${status.label} • History saved")
                            }
                        },
                        onOpenRequestDetails = { id -> openRequestDetails(id) }
                    )
                }
                composable(
                    route = REQUEST_DETAILS_ROUTE,
                    arguments = listOf(navArgument("requestId") { type = NavType.StringType })
                ) { entry ->
                    val requestId = entry.arguments?.getString("requestId")
                    val item = uiState.allNeeds.firstOrNull { it.id == requestId }
                    RequestDetailsScreen(
                        item = item,
                        criteriaConfig = uiState.priorityCriteria,
                        defaultReviewerName = if (uiState.sessionInfo.mode == AuthMode.LOCAL_MEMBER) {
                            uiState.userProfile.displayName
                        } else {
                            ""
                        },
                        onUpdateStatus = { id, status, note ->
                            onUpdateRequestStatus(id, status, note, reviewerName)
                            scope.launch {
                                snackbarHostState.showSnackbar("Status updated to ${status.label} • History saved")
                            }
                        },
                        onRecordHumanReview = { id, finalUrgency, suggested, reviewer, note ->
                            onRecordHumanReview(id, finalUrgency, suggested, reviewer, note)
                            scope.launch {
                                snackbarHostState.showSnackbar("Human review saved: ${finalUrgency.priorityLabel} Priority")
                            }
                        },
                        onOpenCriteriaSettings = { openPriorityCriteria() }
                    )
                }
                composable(SUBMIT_REQUEST_ROUTE) {
                    val defaultRequester = if (uiState.sessionInfo.mode == AuthMode.LOCAL_MEMBER) {
                        uiState.userProfile.displayName
                    } else {
                        ""
                    }
                    SubmitRequestScreen(
                        initialRequesterName = defaultRequester,
                        onSubmitRequest = { requesterName, title, desc, cat, location, budget, urgency ->
                            onAddNeed(title, desc, cat, location, budget, urgency, requesterName)
                            scope.launch {
                                snackbarHostState.showSnackbar("Relief request submitted")
                            }
                            navigateTo(NeedoraDestination.REQUESTS)
                        }
                    )
                }
                composable(NeedoraDestination.LEARN.route) {
                    LearningAwarenessScreen(
                        checklistProgress = uiState.checklistProgress,
                        onSaveChecklist = onSaveChecklist,
                        onOpenSubmitRequest = { openSubmitRequest() },
                        onOpenActivity = { navigateTo(NeedoraDestination.ACTIVITY) }
                    )
                }
                composable(NeedoraDestination.ACTIVITY.route) {
                    InteractiveActivityScreen(
                        lastAttempt = lastQuizAttempt,
                        onFinish = { attempt ->
                            onSaveQuizAttempt(attempt)
                            openQuizResult(attempt)
                        },
                        onViewResults = { openQuizResult(lastQuizAttempt) },
                        onOpenLearning = { navigateTo(NeedoraDestination.LEARN) }
                    )
                }
                composable(NeedoraDestination.SAVED.route) {
                    SavedScreen(
                        uiState = uiState,
                        onToggleBookmark = onToggleBookmark,
                        onOpenRequestDetails = { id -> openRequestDetails(id) },
                        onOpenBoard = { navigateTo(NeedoraDestination.BOARD) },
                        onOpenActivity = { navigateTo(NeedoraDestination.ACTIVITY) },
                        onOpenQuizResult = { openQuizResult(lastQuizAttempt) },
                        onOpenSavedQuiz = { attempt -> openQuizResult(attempt) },
                        onOpenLearning = { navigateTo(NeedoraDestination.LEARN) },
                        onCheckConnectivity = {
                            val online = onCheckConnectivity()
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (online) {
                                        "Online — no remote backend connected; local Room data is ready"
                                    } else {
                                        "Offline — viewing locally cached Room data"
                                    }
                                )
                            }
                        }
                    )
                }
                composable(QUIZ_RESULT_ROUTE) {
                    QuizResultScreen(
                        attempt = selectedQuizAttempt
                            ?: lastQuizAttempt
                            ?: ActivityLibrary.buildAttempt(emptyMap(), isFinalized = false),
                        onRetake = {
                            selectedQuizAttempt = null
                            onClearQuizAttempt()
                            navigateTo(NeedoraDestination.ACTIVITY)
                        },
                        onOpenLearning = { navigateTo(NeedoraDestination.LEARN) },
                        onOpenActivity = { navigateTo(NeedoraDestination.ACTIVITY) }
                    )
                }
                composable(NeedoraDestination.PROFILE.route) {
                    ProfileScreen(
                        uiState = uiState,
                        onSetDarkTheme = onSetDarkTheme,
                        onReplayOnboarding = onReplayOnboarding,
                        onSignOut = onSignOut,
                        savedProgress = uiState.savedProgress,
                        onUpdateProfile = { updated ->
                            onUpdateProfile(updated)
                            scope.launch {
                                snackbarHostState.showSnackbar("Profile saved locally")
                            }
                        },
                        onOpenRequests = { navigateTo(NeedoraDestination.REQUESTS) },
                        onOpenLearning = { navigateTo(NeedoraDestination.LEARN) },
                        onOpenActivity = { navigateTo(NeedoraDestination.ACTIVITY) },
                        onOpenQuizResult = { openQuizResult(lastQuizAttempt) },
                        onOpenSavedQuiz = { attempt -> openQuizResult(attempt) }
                    )
                }
                composable(NeedoraDestination.NOTIFICATIONS.route) {
                    NotificationCenterScreen(
                        notifications = uiState.notifications,
                        reminders = uiState.derivedReminders,
                        onMarkRead = onMarkNotificationRead,
                        onMarkAllRead = onMarkAllNotificationsRead,
                        onDismiss = onDismissNotification,
                        onClearAll = onClearNotifications,
                        onOpenTarget = { route -> openNotificationTarget(route) }
                    )
                }
            }
            }
        }
    }

    if (pendingQuickChangeItem != null && pendingQuickTarget != null) {
        StatusConfirmationDialog(
            requestTitle = pendingQuickChangeItem.title,
            currentStatus = pendingQuickChangeItem.status,
            targetStatus = pendingQuickTarget,
            onDismiss = { pendingQuickChangeId = null },
            onConfirm = { note ->
                onUpdateRequestStatus(
                    pendingQuickChangeItem.id,
                    pendingQuickTarget,
                    note,
                    reviewerName
                )
                pendingQuickChangeId = null
                scope.launch {
                    snackbarHostState.showSnackbar(
                        "Status updated to ${pendingQuickTarget.label} • History saved"
                    )
                }
            }
        )
    }
}
