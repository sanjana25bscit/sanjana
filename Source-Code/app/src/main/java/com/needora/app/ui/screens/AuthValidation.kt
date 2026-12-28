package com.needora.app.ui.screens

private val SIMPLE_EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

data class LoginValidationResult(
    val emailError: String? = null,
    val passwordError: String? = null
) {
    val isValid: Boolean
        get() = emailError == null && passwordError == null
}

data class RegisterValidationResult(
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null
) {
    val isValid: Boolean
        get() = nameError == null &&
            emailError == null &&
            passwordError == null &&
            confirmPasswordError == null
}

object AuthValidation {

    fun validateName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Full name is required"
            trimmed.length < 2 -> "Enter at least 2 characters"
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Email address is required"
            !SIMPLE_EMAIL_REGEX.matches(trimmed) -> "Enter a valid email address"
            else -> null
        }
    }

    fun validateLoginPassword(password: String): String? = when {
        password.isEmpty() -> "Password is required"
        password.length < 8 -> "Must be at least 8 characters"
        else -> null
    }

    fun validateRegisterPassword(password: String): String? = when {
        password.isEmpty() -> "Password is required"
        password.length < 8 -> "Use at least 8 characters"
        !password.any { it.isLetter() } || !password.any { it.isDigit() } ->
            "Include at least one letter and one number"
        else -> null
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): String? = when {
        confirmPassword.isEmpty() -> "Please confirm your password"
        confirmPassword != password -> "Passwords do not match"
        else -> null
    }

    fun validateLogin(email: String, password: String): LoginValidationResult =
        LoginValidationResult(
            emailError = validateEmail(email),
            passwordError = validateLoginPassword(password)
        )

    fun validateRegister(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ): RegisterValidationResult = RegisterValidationResult(
        nameError = validateName(name),
        emailError = validateEmail(email),
        passwordError = validateRegisterPassword(password),
        confirmPasswordError = validateConfirmPassword(password, confirmPassword)
    )
}
