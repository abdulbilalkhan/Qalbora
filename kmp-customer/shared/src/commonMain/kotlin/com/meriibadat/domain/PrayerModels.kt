package com.meriibadat.domain

/**
 * Prayer-time preferences are user-selectable. No school or calculation authority is
 * silently imposed by the app.
 */
enum class Madhhab {
    HANAFI, SHAFI, MALIKI, HANBALI
}

enum class PrayerCalculationMethod {
    MUSLIM_WORLD_LEAGUE,
    EGYPTIAN_GENERAL_AUTHORITY,
    KARACHI,
    UMM_AL_QURA,
    DUBAI,
    MOONSIGHTING_COMMITTEE,
    NORTH_AMERICA,
    SINGAPORE,
    TURKEY,
    CUSTOM
}

enum class TimetableAuthority {
    CALCULATION,
    VERIFIED_LOCAL_MASJID,
    BOTH
}

enum class TimetableOrigin {
    CALCULATED,
    MASJID_PUBLISHED,
    SCHOLAR_APPROVED_OVERRIDE
}

enum class Prayer {
    FAJR, SUNRISE, DHUHR, ASR, MAGHRIB, ISHA
}

data class PrayerPreferences(
    /** One Asr convention is selected at a time; null means the user has not chosen yet. */
    val madhhab: Madhhab? = null,
    /** Null means the user has not selected a calculation authority yet. */
    val calculationMethod: PrayerCalculationMethod? = null,
    val authority: TimetableAuthority = TimetableAuthority.BOTH,
    val locationId: String? = null
)

data class PrayerTime(
    val prayer: Prayer,
    /** ISO-8601 local time, e.g. 05:12. */
    val localTime: String,
    val origin: TimetableOrigin,
    val sourceName: String? = null,
    val verified: Boolean = false
)

data class PrayerSchedule(
    val date: String,
    val locationLabel: String,
    val times: List<PrayerTime>,
    val calculationMethod: PrayerCalculationMethod,
    val madhhab: Madhhab? = null
)

data class MasjidJamaatTime(
    val masjidId: String,
    val prayer: Prayer,
    val localTime: String,
    val publishedAt: String,
    val approvedBy: String,
    val verified: Boolean
)
