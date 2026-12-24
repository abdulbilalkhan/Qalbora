package com.meriibadat.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PrayerPreferenceValidatorTest {
    @Test
    fun incompletePreferencesAreNotReadyForCalculation() {
        val preferences = PrayerPreferences()
        assertFalse(PrayerPreferenceValidator.canCalculate(preferences))
        assertEquals(
            listOf(
                PrayerPreferenceIssue.CALCULATION_METHOD_REQUIRED,
                PrayerPreferenceIssue.ASR_MADHHAB_REQUIRED,
                PrayerPreferenceIssue.LOCATION_REQUIRED
            ),
            PrayerPreferenceValidator.missingRequiredSelections(preferences)
        )
    }

    @Test
    fun explicitMethodMadhhabAndLocationAreReady() {
        val preferences = PrayerPreferences(
            madhhab = Madhhab.HANAFI,
            calculationMethod = PrayerCalculationMethod.KARACHI,
            locationId = "manual:city:example"
        )
        assertTrue(PrayerPreferenceValidator.canCalculate(preferences))
        assertEquals(emptyList(), PrayerPreferenceValidator.missingRequiredSelections(preferences))
    }
}
