package com.needora.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.needora.app.data.model.NeedCategory
import com.needora.app.data.model.NeedUrgency

@Composable
fun SubmitRequestScreen(
    initialRequesterName: String,
    onSubmitRequest: (
        requesterName: String,
        title: String,
        description: String,
        category: NeedCategory,
        location: String,
        budgetLabel: String,
        urgency: NeedUrgency
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var requesterName by rememberSaveable { mutableStateOf(initialRequesterName) }
    var location by rememberSaveable { mutableStateOf("") }
    var shortTitle by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var budgetLabel by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(NeedCategory.HOME) }
    var selectedUrgency by rememberSaveable { mutableStateOf(NeedUrgency.TODAY) }
    var submitted by remember { mutableStateOf(false) }

    val validation = RequestValidation.validate(
        requesterName = requesterName,
        location = location,
        category = selectedCategory,
        description = description
    )

    fun resetForm() {
        requesterName = initialRequesterName
        location = ""
        shortTitle = ""
        description = ""
        budgetLabel = ""
        selectedCategory = NeedCategory.HOME
        selectedUrgency = NeedUrgency.TODAY
        submitted = false
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Intro banner
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Request local relief support",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Share clear details and urgency so nearby helpers can prioritize and respond quickly.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Requester name
            OutlinedTextField(
                value = requesterName,
                onValueChange = { requesterName = it },
                label = { Text("Requester name *") },
                placeholder = { Text("e.g., Sanjana R.") },
                leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                isError = submitted && validation.requesterNameError != null,
                supportingText = if (submitted && validation.requesterNameError != null) {
                    { Text(validation.requesterNameError) }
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

            // Location
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location / neighborhood *") },
                placeholder = { Text("e.g., Indiranagar, Near Metro Station") },
                leadingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null) },
                isError = submitted && validation.locationError != null,
                supportingText = if (submitted && validation.locationError != null) {
                    { Text(validation.locationError) }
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

            // Optional short headline & budget
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = shortTitle,
                    onValueChange = { shortTitle = it },
                    label = { Text("Short title (optional)") },
                    leadingIcon = { Icon(Icons.Outlined.Title, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1.4f)
                )
                OutlinedTextField(
                    value = budgetLabel,
                    onValueChange = { budgetLabel = it },
                    label = { Text("Budget") },
                    placeholder = { Text("Volunteer") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            // Request category chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Request category *",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(NeedCategory.entries.filter { it != NeedCategory.ALL }) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category.label) }
                        )
                    }
                }
                if (submitted && validation.categoryError != null) {
                    Text(
                        text = validation.categoryError,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Description
            OutlinedTextField(
                value = description,
                onValueChange = { input ->
                    if (input.length <= RequestValidation.MAX_DESCRIPTION_LENGTH) {
                        description = input
                    }
                },
                label = { Text("Description *") },
                placeholder = { Text("Describe what help is needed, any supplies required, and timing details.") },
                leadingIcon = { Icon(Icons.Outlined.Description, contentDescription = null) },
                isError = submitted && validation.descriptionError != null,
                supportingText = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (submitted && validation.descriptionError != null) {
                                validation.descriptionError
                            } else {
                                "Minimum 10 characters"
                            }
                        )
                        Text("${description.length}/${RequestValidation.MAX_DESCRIPTION_LENGTH}")
                    }
                },
                minLines = 3,
                maxLines = 5,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Urgency information selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Urgency level *",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                NeedUrgency.entries.forEach { urgency ->
                    UrgencyOptionCard(
                        urgency = urgency,
                        selected = selectedUrgency == urgency,
                        onSelect = { selectedUrgency = urgency }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Submit and Reset actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { resetForm() },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Reset")
                }

                Button(
                    onClick = {
                        submitted = true
                        if (validation.isValid) {
                            val resolvedTitle = shortTitle.trim().ifBlank {
                                description.trim().lineSequence().first().take(42)
                            }
                            onSubmitRequest(
                                requesterName.trim(),
                                resolvedTitle,
                                description.trim(),
                                selectedCategory,
                                location.trim(),
                                budgetLabel.trim().ifBlank { "Volunteer" },
                                selectedUrgency
                            )
                            resetForm()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.6f)
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "Submit Request",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun UrgencyOptionCard(
    urgency: NeedUrgency,
    selected: Boolean,
    onSelect: () -> Unit
) {
    val (description, icon) = urgencyDetails(urgency)
    val isUrgent = urgency == NeedUrgency.URGENT

    val containerColor = when {
        selected && isUrgent -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
        selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }
    val accentColor = when {
        isUrgent -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.primary
    }
    val borderColor = if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(width = if (selected) 1.5.dp else 1.dp, color = borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RadioButton(selected = selected, onClick = onSelect)
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${urgency.label} • ${urgency.priorityLabel} Priority",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun urgencyDetails(urgency: NeedUrgency): Pair<String, ImageVector> = when (urgency) {
    NeedUrgency.URGENT ->
        "Immediate relief — medical, safety, or time-critical essentials." to Icons.Rounded.PriorityHigh
    NeedUrgency.TODAY ->
        "Needed before the end of today by a nearby helper." to Icons.Outlined.Schedule
    NeedUrgency.FLEXIBLE ->
        "Can be scheduled anytime over the next few days." to Icons.Rounded.CheckCircle
}
