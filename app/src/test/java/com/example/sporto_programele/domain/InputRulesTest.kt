package com.example.sporto_programele.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class InputRulesTest {

    @Test
    fun weightAcceptsCommaDotAndBodyWeight() {
        assertEquals(22.5, InputRules.parseWeight("22,5").value!!, 0.0)
        assertEquals(22.5, InputRules.parseWeight("22.5").value!!, 0.0)
        assertEquals(0.0, InputRules.parseWeight("0").value!!, 0.0)
        assertEquals(1000.0, InputRules.parseWeight("1000").value!!, 0.0)
        assertEquals(5.0, InputRules.parseWeight("5.").value!!, 0.0)
    }

    @Test
    fun blankWeightIsValidButEmpty() {
        val parsed = InputRules.parseWeight("  ")
        assertNull(parsed.value)
        assertNull(parsed.error)
    }

    @Test
    fun weightRejectsBadValues() {
        assertEquals(InputError.TooLarge, InputRules.parseWeight("1000.5").error)
        assertEquals(InputError.TooLarge, InputRules.parseWeight("99999").error)
        assertEquals(InputError.TooManyDecimals, InputRules.parseWeight("20.125").error)
        assertEquals(InputError.Invalid, InputRules.parseWeight("-5").error)
        assertEquals(InputError.Invalid, InputRules.parseWeight("abc").error)
        assertEquals(InputError.Invalid, InputRules.parseWeight("1.2.3").error)
    }

    @Test
    fun repsMustBeWholeNumberBetween1And999() {
        assertEquals(8, InputRules.parseReps("8").value)
        assertEquals(InputError.TooSmall, InputRules.parseReps("0").error)
        assertEquals(InputError.TooLarge, InputRules.parseReps("1000").error)
        assertEquals(InputError.Invalid, InputRules.parseReps("7.5").error)
        assertNull(InputRules.parseReps("").value)
    }

    @Test
    fun inputFiltersKeepOnlyValidCharacters() {
        assertEquals("22,5", InputRules.filterWeightInput("22,5,"))
        assertEquals("100.25", InputRules.filterWeightInput("1a0-0.25"))
        assertEquals("1000.25", InputRules.filterWeightInput("1000.2555"))
        assertEquals("120", InputRules.filterRepsInput("12.05"))
    }

    @Test
    fun exerciseNamesAreTrimmedAndCollapsed() {
        assertEquals("Bench press", InputRules.normalizeName("  Bench    press "))
        assertEquals("", InputRules.normalizeName("   "))
        assertEquals(InputRules.MAX_NAME_LENGTH, InputRules.normalizeName("x".repeat(200)).length)
    }

    @Test
    fun formattingFollowsLocale() {
        assertEquals("22,5", Format.weight(22.5, Locale.forLanguageTag("lt")))
        assertEquals("22.5", Format.weight(22.5, Locale.ENGLISH))
        assertEquals("80", Format.weight(80.0, Locale.ENGLISH))
        assertEquals("12,450", Format.volume(12450.0, Locale.ENGLISH))
        assertEquals("1:02:05", Format.duration(3_725_000))
        assertEquals("2:05", Format.duration(125_000))
        assertEquals(1, Format.minutes(10_000))
    }
}
