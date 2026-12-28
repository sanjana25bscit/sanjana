package com.needora.app

import com.needora.app.data.model.MemberRole
import com.needora.app.data.model.ProfileValidation
import com.needora.app.data.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileValidationTest {

    @Test
    fun validate_acceptsValidProfileWithOptionalFieldsBlank() {
        val result = ProfileValidation.validate(
            displayName = "Sanjana R",
            email = "",
            phone = "",
            bio = ""
        )
        assertTrue(result.isValid)
        assertNull(result.nameError)
        assertNull(result.emailError)
        assertNull(result.phoneError)
        assertNull(result.bioError)
    }

    @Test
    fun validate_acceptsCompleteProfileDetails() {
        val result = ProfileValidation.validate(
            displayName = "Sanjana R",
            email = "sanjana@needora.app",
            phone = "+91 98765 43210",
            bio = "Community volunteer supporting local relief requests."
        )
        assertTrue(result.isValid)
    }

    @Test
    fun validate_rejectsInvalidNameEmailPhoneAndLongBio() {
        val result = ProfileValidation.validate(
            displayName = "A",
            email = "invalid-email",
            phone = "123",
            bio = "x".repeat(ProfileValidation.MAX_BIO_LENGTH + 1)
        )
        assertFalse(result.isValid)
        assertNotNull(result.nameError)
        assertNotNull(result.emailError)
        assertNotNull(result.phoneError)
        assertNotNull(result.bioError)
    }

    @Test
    fun initials_formatsSingleMultiAndBlankNames() {
        assertEquals("SR", UserProfile(displayName = "Sanjana R").initials)
        assertEquals("SA", UserProfile(displayName = "Sanjana").initials)
        assertEquals("NG", UserProfile(displayName = "   ").initials)
        assertEquals("Volunteer", UserProfile(role = MemberRole.VOLUNTEER).role.label)
    }
}
