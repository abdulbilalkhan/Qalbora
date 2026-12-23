package com.meriibadat.customer.domain

/**
 * User-selectable jurisprudential convention. Asr calculation is kept separate
 * from the prayer-time calculation authority because these are distinct choices.
 */
enum class Madhhab(val displayName: String, val asrShadowFactor: Int) {
    HANAFI("Hanafi", 2),
    SHAFI("Shafi", 1),
    MALIKI("Maliki", 1),
    HANBALI("Hanbali", 1)
}

enum class PrayerCalculationMethod {
    MUSLIM_WORLD_LEAGUE,
    EGYPTIAN_GENERAL_AUTHORITY,
    UNIVERSITY_OF_ISLAMIC_SCIENCES_KARACHI,
    UMM_AL_QURA,
    DUBAI,
    NORTH_AMERICA,
    SINGAPORE,
    CUSTOM
}

enum class PrayerScheduleSource {
    CALCULATED,
    VERIFIED_MASJID,
    SCHOLAR_APPROVED
}

data class PrayerPreferences(
    val madhhab: Madhhab = Madhhab.HANAFI,
    val calculationMethod: PrayerCalculationMethod =
        PrayerCalculationMethod.UNIVERSITY_OF_ISLAMIC_SCIENCES_KARACHI,
    val preferVerifiedLocalSchedule: Boolean = true,
    val showCalculatedAndLocalTimesTogether: Boolean = true
)
