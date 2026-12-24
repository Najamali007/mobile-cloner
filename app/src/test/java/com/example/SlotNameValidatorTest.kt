package com.example

import com.example.domain.model.SlotBadgeColor
import com.example.domain.model.SlotBadgeIcon
import com.example.domain.model.SlotNameValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SlotNameValidatorTest {

    @Test
    fun sanitize_keepsOnlyAlphanumericAndCapsAtFive() {
        assertEquals("WA2", SlotNameValidator.sanitize("WA 2!"))
        assertEquals("Biz12", SlotNameValidator.sanitize("Biz-12345"))
        assertEquals("12345", SlotNameValidator.sanitize("123456789"))
        assertEquals("", SlotNameValidator.sanitize(" !@#$% "))
    }

    @Test
    fun isValid_acceptsOneToFiveAlphanumericOnly() {
        assertFalse(SlotNameValidator.isValid(""))
        assertFalse(SlotNameValidator.isValid("WA 2"))
        assertFalse(SlotNameValidator.isValid("Shop12"))
        assertTrue(SlotNameValidator.isValid("A"))
        assertTrue(SlotNameValidator.isValid("WA02"))
        assertTrue(SlotNameValidator.isValid("Shop9"))
    }

    @Test
    fun badgeLookups_fallBackSafely() {
        assertEquals(SlotBadgeIcon.BUSINESS, SlotBadgeIcon.fromName("UNKNOWN"))
        assertEquals(SlotBadgeIcon.STORE, SlotBadgeIcon.fromName("STORE"))
        assertEquals(SlotBadgeColor.BLUE, SlotBadgeColor.fromName("MISSING"))
        assertEquals(SlotBadgeColor.EMERALD, SlotBadgeColor.fromName("EMERALD"))
    }
}
