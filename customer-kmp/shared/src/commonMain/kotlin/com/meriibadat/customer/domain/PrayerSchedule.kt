package com.meriibadat.customer.domain

/**
 * Jamaat time is deliberately not represented as a calculated prayer start time.
 * Published local schedules must carry provenance and verification metadata.
 */
data class PrayerTime(
    val prayer: PrayerName,
    val startTimeIso: String,
    val source: PrayerScheduleSource,
    val jamaatTimeIso: String? = null,
    val publisherName: String? = null,
    val verifiedAtIso: String? = null
)

enum class PrayerName { FAJR, SUNRISE, DHUHR, ASR, MAGHRIB, ISHA }

data class DailyPrayerSchedule(
    val localDate: String,
    val timeZoneId: String,
    val latitude: Double,
    val longitude: Double,
    val calculationMethod: PrayerCalculationMethod,
    val madhhab: Madhhab,
    val prayers: List<PrayerTime>
) {
    init {
        require(latitude in -90.0..90.0) { "Latitude must be between -90 and 90." }
        require(longitude in -180.0..180.0) { "Longitude must be between -180 and 180." }
        require(prayers.map { it.prayer }.distinct().size == prayers.size) {
            "A prayer may appear only once in a daily schedule."
        }
    }
}
