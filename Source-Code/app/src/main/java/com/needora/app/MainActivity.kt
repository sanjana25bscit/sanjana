package com.needora.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.needora.app.data.repository.AuthMode
import com.needora.app.ui.navigation.NeedoraNavHost
import com.needora.app.ui.screens.AuthScreen
import com.needora.app.ui.screens.OnboardingScreen
import com.needora.app.ui.screens.SplashScreen
import com.needora.app.ui.theme.NeedoraTheme
import com.needora.app.viewmodel.NeedoraViewModel

private enum class LaunchDestination {
    SPLASH,
    ONBOARDING,
    AUTH,
    MAIN
}

class MainActivity : ComponentActivity() {

    private val viewModel: NeedoraViewModel by viewModels {
        val app = application as NeedoraApp
        NeedoraViewModel.factory(
            needRepository = app.needRepository,
            preferencesRepository = app.userPreferencesRepository,
            savedProgressRepository = app.savedProgressRepository,
            notificationRepository = app.notificationRepository,
            connectivityObserver = app.connectivityObserver
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = uiState.darkThemeOverride ?: isSystemInDarkTheme()
            var showSplash by rememberSaveable { mutableStateOf(true) }

            val destination = when {
                showSplash || !uiState.preferencesLoaded -> LaunchDestination.SPLASH
                !uiState.hasCompletedOnboarding -> LaunchDestination.ONBOARDING
                uiState.sessionInfo.mode == AuthMode.SIGNED_OUT -> LaunchDestination.AUTH
                else -> LaunchDestination.MAIN
            }

            LaunchedEffect(destination, darkTheme) {
                val barStyle = if (destination == LaunchDestination.SPLASH || darkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }

            NeedoraTheme(darkTheme = darkTheme) {
                AnimatedContent(
                    targetState = destination,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(420, easing = FastOutSlowInEasing)) +
                            scaleIn(
                                initialScale = 0.96f,
                                animationSpec = tween(420, easing = FastOutSlowInEasing)
                            ))
                            .togetherWith(
                                fadeOut(animationSpec = tween(360, easing = FastOutSlowInEasing)) +
                                    scaleOut(
                                        targetScale = 1.04f,
                                        animationSpec = tween(360, easing = FastOutSlowInEasing)
                                    )
                            )
                    },
                    label = "launchTransition"
                ) { target ->
                    when (target) {
                        LaunchDestination.SPLASH -> {
                            SplashScreen(onFinished = { showSplash = false })
                        }

                        LaunchDestination.ONBOARDING -> {
                            OnboardingScreen(
                                onComplete = { viewModel.setOnboardingCompleted(true) }
                            )
                        }

                        LaunchDestination.AUTH -> {
                            AuthScreen(
                                onDemoSignIn = viewModel::signInDemo,
                                onContinueAsGuest = viewModel::continueAsGuest
                            )
                        }

                        LaunchDestination.MAIN -> {
                            NeedoraNavHost(
                                uiState = uiState,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onSelectCategory = viewModel::selectCategory,
                                onToggleUrgentOnly = viewModel::setUrgentOnly,
                                onBoardSearchQueryChange = viewModel::updateBoardSearchQuery,
                                onBoardSelectCategory = viewModel::selectBoardCategory,
                                onBoardSelectPriority = viewModel::selectBoardPriority,
                                onBoardSelectSort = viewModel::selectBoardSort,
                                onBoardSetIncludeCompleted = viewModel::setBoardIncludeCompleted,
                                onBoardClearFilters = viewModel::clearBoardFilters,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onToggleComplete = { id -> viewModel.toggleComplete(id) },
                                onUpdateRequestStatus = viewModel::updateRequestStatus,
                                onUpdatePriorityCriteria = viewModel::updatePriorityCriteria,
                                onResetPriorityCriteria = viewModel::resetPriorityCriteria,
                                onRecordHumanReview = viewModel::recordHumanReview,
                                onAddNeed = viewModel::addNeed,
                                onSetDarkTheme = viewModel::setDarkTheme,
                                onReplayOnboarding = { viewModel.setOnboardingCompleted(false) },
                                onSignOut = viewModel::signOut,
                                lastQuizAttempt = uiState.lastQuizAttempt,
                                onSaveQuizAttempt = viewModel::saveQuizAttempt,
                                onClearQuizAttempt = viewModel::clearQuizAttempt,
                                onSaveChecklist = viewModel::saveChecklistProgress,
                                onMarkNotificationRead = viewModel::markNotificationRead,
                                onMarkAllNotificationsRead = viewModel::markAllNotificationsRead,
                                onDismissNotification = viewModel::dismissNotification,
                                onClearNotifications = viewModel::clearNotifications,
                                onUpdateProfile = viewModel::updateProfile,
                                onCheckConnectivity = viewModel::refreshConnectivity
                            )
                        }
                    }
                }
            }
        }
    }
}
