package com.needora.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.needora.app.BuildConfig
import com.needora.app.data.model.ActivityItem
import com.needora.app.data.model.ActivityType
import com.needora.app.data.model.MemberRole
import com.needora.app.data.model.ProfileValidation
import com.needora.app.data.model.QuizAttempt
import com.needora.app.data.model.SavedProgressSummary
import com.needora.app.data.model.UserProfile
import com.needora.app.data.repository.AuthMode
import com.needora.app.ui.theme.SplashGradientBottom
import com.needora.app.ui.theme.SplashGradientTop
import com.needora.app.viewmodel.NeedoraUiState

private enum class ProfileActivityFilter(val label: String, val type: ActivityType?) {
    ALL("All", null),
    POSTED("Posted", ActivityType.POSTED),
    SAVED("Saved", ActivityType.SAVED),
    COMPLETED("Completed", ActivityType.COMPLETED),
    UPDATES("Updates", ActivityType.UPDATE)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    uiState: NeedoraUiState,
    onSetDarkTheme: (Boolean?) -> Unit,
    onReplayOnboarding: () -> Unit = {},
    onSignOut: () -> Unit = {},
    savedProgress: SavedProgressSummary = SavedProgressSummary(),
    onUpdateProfile: (UserProfile) -> Unit = {},
    onOpenRequests: () -> Unit = {},
    onOpenLearning: () -> Unit = {},
    onOpenActivity: () -> Unit = {},
    onOpenQuizResult: () -> Unit = {},
    onOpenSavedQuiz: ((QuizAttempt) -> Unit)? = null
) {
    val session = uiState.sessionInfo
    val profile = uiState.userProfile
    val isGuest = session.mode == AuthMode.GUEST

    var showEditSheet by rememberSaveable { mutableStateOf(false) }
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    var activityFilter by rememberSaveable { mutableStateOf(ProfileActivityFilter.ALL) }
    var showAllActivities by rememberSaveable { mutableStateOf(false) }

    val filteredActivities = remember(uiState.recentActivities, activityFilter) {
        if (activityFilter.type == null) {
            uiState.recentActivities
        } else {
            uiState.recentActivities.filter { it.type == activityFilter.type }
        }
    }
    val visibleActivities = if (showAllActivities) filteredActivities else filteredActivities.take(5)

    val sessionSubtitle = when (session.mode) {
        AuthMode.GUEST -> "Guest mode • Browsing local device data."
        AuthMode.LOCAL_MEMBER -> "Local member profile • Stored on this device (no remote auth server)."
        AuthMode.SIGNED_OUT -> "Signed out"
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(
                    onClick = { showEditSheet = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit Profile")
                }
            }

            // Profile hero card with avatar, editable details & quick stats
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(SplashGradientTop, SplashGradientBottom)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
                            ) {
                                Text(
                                    text = profile.initials,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = profile.displayName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    color = Color.White.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = profile.role.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = sessionSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (profile.bio.isNotBlank()) {
                            Text(
                                text = profile.bio,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (profile.email.isNotBlank()) {
                            ProfileDetailLine(Icons.Outlined.Email, profile.email)
                        }
                        if (profile.phone.isNotBlank()) {
                            ProfileDetailLine(Icons.Outlined.Phone, profile.phone)
                        }
                        if (profile.neighborhood.isNotBlank()) {
                            ProfileDetailLine(Icons.Outlined.LocationOn, profile.neighborhood)
                        }
                        if (profile.bio.isBlank() && profile.email.isBlank() &&
                            profile.phone.isBlank() && profile.neighborhood.isBlank()
                        ) {
                            Text(
                                text = "Tap Edit Profile to add your contact info, neighborhood, role, and a short bio. Saved locally on this device.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatBlock(label = "Saved", value = uiState.bookmarkedCount.toString())
                            StatBlock(label = "Active", value = uiState.activeMyNeeds.size.toString())
                            StatBlock(label = "Completed", value = uiState.completedMyNeeds.size.toString())
                        }
                    }
                }
            }

            // Saved Progress (Local Room Database)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Saved Progress",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Your activities, quiz results, bookmarks, and learning checklists are persisted locally in Room.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBlock(label = "Activities", value = savedProgress.activityCount.toString())
                        StatBlock(label = "Quizzes", value = savedProgress.quizResultCount.toString())
                        StatBlock(label = "Bookmarks", value = savedProgress.bookmarkedCount.toString())
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBlock(label = "Checklists", value = savedProgress.checklistItemsDone.toString())
                        StatBlock(
                            label = "Best Quiz",
                            value = if (savedProgress.bestQuizPercent > 0) {
                                "${savedProgress.bestQuizPercent}%"
                            } else {
                                "—"
                            }
                        )
                        StatBlock(
                            label = "Last Quiz",
                            value = savedProgress.lastQuizPercent?.let { "$it%" } ?: "—"
                        )
                    }

                    // Checklist progress bar (5 items x 3 topics = 15 max reference)
                    val checklistMax = 15
                    val checklistFraction = (savedProgress.checklistItemsDone.toFloat() / checklistMax)
                        .coerceIn(0f, 1f)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Learning checklist progress",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${(checklistFraction * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { checklistFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                        )
                    }

                    if (uiState.recentQuizResults.isNotEmpty()) {
                        HorizontalDivider()
                        Text(
                            text = "Recent Quiz Attempts",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        uiState.recentQuizResults.take(3).forEach { attempt ->
                            QuizAttemptSummaryRow(
                                attempt = attempt,
                                onClick = {
                                    if (onOpenSavedQuiz != null) {
                                        onOpenSavedQuiz(attempt)
                                    } else {
                                        onOpenQuizResult()
                                    }
                                }
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            AssistChip(
                                onClick = onOpenRequests,
                                label = { Text("My Requests") }
                            )
                        }
                        item {
                            AssistChip(
                                onClick = onOpenLearning,
                                label = { Text("Study Guides") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.School,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                        item {
                            AssistChip(
                                onClick = {
                                    if (uiState.lastQuizAttempt?.isFinalized == true) {
                                        onOpenQuizResult()
                                    } else {
                                        onOpenActivity()
                                    }
                                },
                                label = {
                                    Text(
                                        if (uiState.lastQuizAttempt?.isFinalized == true) {
                                            "Last Result"
                                        } else {
                                            "Take Quiz"
                                        }
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Quiz,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Activity History card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Activity History (${filteredActivities.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ProfileActivityFilter.entries) { filter ->
                            FilterChip(
                                selected = activityFilter == filter,
                                onClick = { activityFilter = filter },
                                label = { Text(filter.label) }
                            )
                        }
                    }

                    if (visibleActivities.isEmpty()) {
                        Text(
                            text = "No activity entries match this filter yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            visibleActivities.forEach { activity ->
                                ProfileActivityRow(activity = activity)
                            }
                        }
                    }

                    if (filteredActivities.size > 5) {
                        TextButton(
                            onClick = { showAllActivities = !showAllActivities },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                if (showAllActivities) {
                                    "Show less"
                                } else {
                                    "View all ${filteredActivities.size} activities"
                                }
                            )
                        }
                    }
                }
            }

            // Appearance card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Appearance",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val options = listOf(
                        "System" to null,
                        "Light" to false,
                        "Dark" to true
                    )

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        options.forEachIndexed { index, (label, value) ->
                            SegmentedButton(
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = options.size
                                ),
                                selected = uiState.darkThemeOverride == value,
                                onClick = { onSetDarkTheme(value) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }

            // Account & About card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Account & App Info",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Needora v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) • ${BuildConfig.APPLICATION_ID}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Profile edits are stored locally on this device only (no backend auth server connected).",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = onReplayOnboarding,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Replay,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Replay Onboarding Tour")
                    }
                    Button(
                        onClick = { showLogoutDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = if (isGuest) {
                            ButtonDefaults.buttonColors()
                        } else {
                            ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isGuest) "Sign In / Register" else "Log Out")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showEditSheet) {
        EditProfileSheet(
            initialProfile = profile,
            onDismiss = { showEditSheet = false },
            onSave = { updated ->
                onUpdateProfile(updated)
                showEditSheet = false
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null
                )
            },
            title = {
                Text(if (isGuest) "Open Sign In / Register?" else "Log out of Needora?")
            },
            text = {
                Text(
                    if (isGuest) {
                        "You will leave Guest mode and return to the Sign In / Register screen. Your saved progress and bookmarks stay on this device."
                    } else {
                        "You will be returned to the Sign In screen. Your local Room activity history, quiz results, and bookmarks stay safely stored on this device."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onSignOut()
                    }
                ) {
                    Text(if (isGuest) "Continue" else "Log Out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileSheet(
    initialProfile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var name by rememberSaveable(initialProfile) { mutableStateOf(initialProfile.displayName) }
    var email by rememberSaveable(initialProfile) { mutableStateOf(initialProfile.email) }
    var phone by rememberSaveable(initialProfile) { mutableStateOf(initialProfile.phone) }
    var neighborhood by rememberSaveable(initialProfile) { mutableStateOf(initialProfile.neighborhood) }
    var bio by rememberSaveable(initialProfile) { mutableStateOf(initialProfile.bio) }
    var role by rememberSaveable(initialProfile) { mutableStateOf(initialProfile.role) }
    var submitted by remember { mutableStateOf(false) }

    val validation = ProfileValidation.validate(name, email, phone, bio)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Edit Profile Details",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Display name *") },
                leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                isError = submitted && validation.nameError != null,
                supportingText = if (submitted && validation.nameError != null) {
                    { Text(validation.nameError) }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email (optional)") },
                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                isError = submitted && validation.emailError != null,
                supportingText = if (submitted && validation.emailError != null) {
                    { Text(validation.emailError) }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone (optional)") },
                leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
                isError = submitted && validation.phoneError != null,
                supportingText = if (submitted && validation.phoneError != null) {
                    { Text(validation.phoneError) }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                ),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = neighborhood,
                onValueChange = { neighborhood = it },
                label = { Text("Neighborhood / Area") },
                leadingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null) },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Community Role",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MemberRole.entries) { option ->
                        FilterChip(
                            selected = role == option,
                            onClick = { role = option },
                            label = { Text(option.label) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = bio,
                onValueChange = { input ->
                    if (input.length <= ProfileValidation.MAX_BIO_LENGTH) {
                        bio = input
                    }
                },
                label = { Text("Short bio (optional)") },
                isError = submitted && validation.bioError != null,
                supportingText = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(validation.bioError ?: "How you like to help or connect")
                        Text("${bio.length}/${ProfileValidation.MAX_BIO_LENGTH}")
                    }
                },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        submitted = true
                        if (validation.isValid) {
                            onSave(
                                UserProfile(
                                    displayName = name.trim(),
                                    email = email.trim(),
                                    phone = phone.trim(),
                                    neighborhood = neighborhood.trim(),
                                    bio = bio.trim(),
                                    role = role
                                )
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Changes")
                }
            }
        }
    }
}

@Composable
private fun ProfileDetailLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuizAttemptSummaryRow(
    attempt: QuizAttempt,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = attempt.category?.label ?: "Mixed Relief Quiz",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = attempt.completedAt.ifBlank { "Saved locally" },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            color = if (attempt.result.passed) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.secondaryContainer
            },
            shape = RoundedCornerShape(999.dp)
        ) {
            Text(
                text = "${attempt.result.percentage}% (${attempt.result.correctCount}/${attempt.result.totalQuestions})",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (attempt.result.passed) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSecondaryContainer
                },
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun ProfileActivityRow(activity: ActivityItem) {
    val (icon, tint) = when (activity.type) {
        ActivityType.URGENT -> Icons.Rounded.PriorityHigh to MaterialTheme.colorScheme.secondary
        ActivityType.SAVED -> Icons.Outlined.BookmarkBorder to MaterialTheme.colorScheme.primary
        ActivityType.COMPLETED -> Icons.Rounded.CheckCircle to MaterialTheme.colorScheme.primary
        ActivityType.POSTED -> Icons.Rounded.AddCircleOutline to MaterialTheme.colorScheme.primary
        ActivityType.UPDATE -> Icons.Rounded.Notifications to MaterialTheme.colorScheme.tertiary
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .background(tint.copy(alpha = 0.14f), CircleShape)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = activity.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = activity.subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = activity.timeLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StatBlock(label: String, value: String) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
