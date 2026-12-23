package com.meriibadat.domain

enum class PrayerPreferenceIssue {
    CALCULATION_METHOD_REQUIRED,
    ASR_MADHHAB_REQUIRED,
    LOCATION_REQUIRED
}

/**
 * Prevents prayer calculations from silently falling back to an authority,
 * school or location the user did not choose.
 */
object PrayerPreferenceValidator {
    fun missingRequiredSelections(preferences: PrayerPreferences): List<PrayerPreferenceIssue> =
        buildList {
            if (preferences.calculationMethod == null) {
                add(PrayerPreferenceIssue.CALCULATION_METHOD_REQUIRED)
            }
            if (preferences.madhhab == null) {
                add(PrayerPreferenceIssue.ASR_MADHHAB_REQUIRED)
            }
            if (preferences.locationId.isNullOrBlank()) {
                add(PrayerPreferenceIssue.LOCATION_REQUIRED)
            }
        }

    fun canCalculate(preferences: PrayerPreferences): Boolean =
        missingRequiredSelections(preferences).isEmpty()
}
