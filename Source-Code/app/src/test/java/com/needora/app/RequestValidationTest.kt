package com.needora.app

import com.needora.app.data.model.NeedCategory
import com.needora.app.ui.screens.RequestValidation
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RequestValidationTest {

    @Test
    fun validate_rejectsBlankAndInvalidFields() {
        val result = RequestValidation.validate(
            requesterName = "A",
            location = "IN",
            category = NeedCategory.ALL,
            description = "Too short"
        )
        assertFalse(result.isValid)
        assertNotNull(result.requesterNameError)
        assertNotNull(result.locationError)
        assertNotNull(result.categoryError)
        assertNotNull(result.descriptionError)
    }

    @Test
    fun validate_acceptsCompleteReliefRequest() {
        val result = RequestValidation.validate(
            requesterName = "Sanjana R.",
            location = "Indiranagar, Metro Gate 2",
            category = NeedCategory.ERRANDS,
            description = "Need someone to pick up a sealed medicine parcel before 6 PM."
        )
        assertTrue(result.isValid)
        assertNull(result.requesterNameError)
        assertNull(result.locationError)
        assertNull(result.categoryError)
        assertNull(result.descriptionError)
    }

    @Test
    fun validateDescription_enforcesMaxLength() {
        val tooLong = "x".repeat(RequestValidation.MAX_DESCRIPTION_LENGTH + 1)
        assertNotNull(RequestValidation.validateDescription(tooLong))
    }
}
