package com.needora.app

import com.needora.app.ui.screens.AuthValidation
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidationTest {

    @Test
    fun validateLogin_rejectsInvalidEmailAndShortPassword() {
        val result = AuthValidation.validateLogin("not-an-email", "12345")
        assertFalse(result.isValid)
        assertNotNull(result.emailError)
        assertNotNull(result.passwordError)
    }

    @Test
    fun validateLogin_acceptsValidCredentialsFormat() {
        val result = AuthValidation.validateLogin("user@needora.app", "Relief2026")
        assertTrue(result.isValid)
        assertNull(result.emailError)
        assertNull(result.passwordError)
    }

    @Test
    fun validateRegister_checksNamePasswordPolicyAndConfirmation() {
        val invalid = AuthValidation.validateRegister(
            name = "A",
            email = "helper@needora.app",
            password = "onlyletters",
            confirmPassword = "different"
        )
        assertFalse(invalid.isValid)
        assertNotNull(invalid.nameError)
        assertNull(invalid.emailError)
        assertNotNull(invalid.passwordError)
        assertNotNull(invalid.confirmPasswordError)

        val valid = AuthValidation.validateRegister(
            name = "Sanjana",
            email = "helper@needora.app",
            password = "Password1",
            confirmPassword = "Password1"
        )
        assertTrue(valid.isValid)
    }
}
