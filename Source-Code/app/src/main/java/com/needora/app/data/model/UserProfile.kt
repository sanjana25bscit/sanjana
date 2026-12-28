package com.needora.app.data.model

enum class MemberRole(val label: String) {
    COMMUNITY_MEMBER("Community Member"),
    VOLUNTEER("Volunteer"),
    COORDINATOR("Coordinator")
}

data class UserProfile(
    val displayName: String = "Needora Guest",
    val email: String = "",
    val phone: String = "",
    val neighborhood: String = "",
    val bio: String = "",
    val role: MemberRole = MemberRole.COMMUNITY_MEMBER
) {
    val initials: String
        get() {
            val parts = displayName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            return when {
                parts.isEmpty() -> "NG"
                parts.size == 1 -> parts[0].take(2).uppercase()
                else -> "${parts.first().first()}${parts.last().first()}".uppercase()
            }
        }
}

data class ProfileValidationResult(
    val nameError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null,
    val bioError: String? = null
) {
    val isValid: Boolean
        get() = nameError == null && emailError == null && phoneError == null && bioError == null
}

object ProfileValidation {
    const val MAX_BIO_LENGTH = 160
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validateName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Display name is required"
            trimmed.length < 2 -> "Enter at least 2 characters"
            trimmed.length > 40 -> "Keep name within 40 characters"
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return if (trimmed.isEmpty() || EMAIL_REGEX.matches(trimmed)) {
            null
        } else {
            "Enter a valid email address or leave blank"
        }
    }

    fun validatePhone(phone: String): String? {
        val trimmed = phone.trim()
        if (trimmed.isEmpty()) return null
        val digits = trimmed.filter { it.isDigit() }
        return if (digits.length in 7..15) {
            null
        } else {
            "Enter a valid phone number (7–15 digits)"
        }
    }

    fun validateBio(bio: String): String? =
        if (bio.trim().length > MAX_BIO_LENGTH) {
            "Keep bio within $MAX_BIO_LENGTH characters"
        } else {
            null
        }

    fun validate(
        displayName: String,
        email: String,
        phone: String,
        bio: String
    ): ProfileValidationResult = ProfileValidationResult(
        nameError = validateName(displayName),
        emailError = validateEmail(email),
        phoneError = validatePhone(phone),
        bioError = validateBio(bio)
    )
}
