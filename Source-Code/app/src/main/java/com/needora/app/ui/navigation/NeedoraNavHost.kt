package com.needora.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.needora.app.data.model.NeedCategory
import com.needora.app.data.model.NeedUrgency
import com.needora.app.ui.screens.ExploreScreen
import com.needora.app.ui.screens.HomeScreen
import com.needora.app.ui.screens.ProfileScreen
import com.needora.app.ui.screens.RequestsScreen
import com.needora.app.viewmodel.NeedoraUiState

@Composable
fun NeedoraNavHost(
    uiState: NeedoraUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (NeedCategory) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleComplete: (String) -> Unit,
    onAddNeed: (String, String, NeedCategory, String, String, NeedUrgency) -> Unit,
    onSetDarkTheme: (Boolean?) -> Unit,
    onReplayOnboarding: () -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: NeedoraDestination.HOME.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                NeedoraDestination.entries.forEach { destination ->
                    val selected = currentRoute == destination.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                contentDescription = destination.label
                            )
                        },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NeedoraDestination.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NeedoraDestination.HOME.route) {
                HomeScreen(
                    uiState = uiState,
                    onSearchQueryChange = onSearchQueryChange,
                    onSelectCategory = onSelectCategory,
                    onToggleBookmark = onToggleBookmark
                )
            }
            composable(NeedoraDestination.EXPLORE.route) {
                ExploreScreen(
                    uiState = uiState,
                    onSelectCategory = { category ->
                        onSelectCategory(category)
                        navController.navigate(NeedoraDestination.HOME.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(NeedoraDestination.REQUESTS.route) {
                RequestsScreen(
                    activeNeeds = uiState.activeMyNeeds,
                    completedNeeds = uiState.completedMyNeeds,
                    onToggleComplete = onToggleComplete,
                    onToggleBookmark = onToggleBookmark,
                    onAddNeed = onAddNeed
                )
            }
            composable(NeedoraDestination.PROFILE.route) {
                ProfileScreen(
                    uiState = uiState,
                    onSetDarkTheme = onSetDarkTheme,
                    onReplayOnboarding = onReplayOnboarding,
                    onSignOut = onSignOut
                )
            }
        }
    }
}
