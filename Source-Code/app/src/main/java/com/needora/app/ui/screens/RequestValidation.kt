package com.needora.app.ui.screens

import com.needora.app.data.model.NeedCategory

data class RequestValidationResult(
    val requesterNameError: String? = null,
    val locationError: String? = null,
    val categoryError: String? = null,
    val descriptionError: String? = null
) {
    val isValid: Boolean
        get() = requesterNameError == null &&
            locationError == null &&
            categoryError == null &&
            descriptionError == null
}

object RequestValidation {
    const val MAX_DESCRIPTION_LENGTH = 300

    fun validateRequesterName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Requester name is required"
            trimmed.length < 2 -> "Enter at least 2 characters"
            else -> null
        }
    }

    fun validateLocation(location: String): String? {
        val trimmed = location.trim()
        return when {
            trimmed.isEmpty() -> "Location is required"
            trimmed.length < 3 -> "Enter a valid area or landmark"
            else -> null
        }
    }

    fun validateCategory(category: NeedCategory): String? =
        if (category == NeedCategory.ALL) "Please select a request category" else null

    fun validateDescription(description: String): String? {
        val trimmed = description.trim()
        return when {
            trimmed.isEmpty() -> "Description is required"
            trimmed.length < 10 -> "Provide at least 10 characters so helpers can understand"
            trimmed.length > MAX_DESCRIPTION_LENGTH ->
                "Keep description within $MAX_DESCRIPTION_LENGTH characters"
            else -> null
        }
    }

    fun validate(
        requesterName: String,
        location: String,
        category: NeedCategory,
        description: String
    ): RequestValidationResult = RequestValidationResult(
        requesterNameError = validateRequesterName(requesterName),
        locationError = validateLocation(location),
        categoryError = validateCategory(category),
        descriptionError = validateDescription(description)
    )
}
