package com.meriibadat.domain

/**
 * Keeps calculated prayer start times and Masjid Jamaat times distinct.
 * A Masjid time is only accepted when it has a verified publisher/approval record.
 */
object PrayerScheduleResolver {
    fun resolve(
        preferences: PrayerPreferences,
        calculated: List<PrayerTime>,
        masjidPublished: List<PrayerTime>
    ): List<PrayerTime> {
        val verifiedMasjidTimes = masjidPublished.filter {
            it.origin == TimetableOrigin.MASJID_PUBLISHED && it.verified
        }
        return when (preferences.authority) {
            TimetableAuthority.CALCULATION -> calculated
                .filter { it.origin == TimetableOrigin.CALCULATED }
            TimetableAuthority.VERIFIED_LOCAL_MASJID -> verifiedMasjidTimes
            TimetableAuthority.BOTH -> {
                val calculatedByPrayer = calculated
                    .filter { it.origin == TimetableOrigin.CALCULATED }
                    .associateBy { it.prayer }
                val masjidByPrayer = verifiedMasjidTimes.associateBy { it.prayer }
                Prayer.entries.flatMap { prayer ->
                    listOfNotNull(
                        calculatedByPrayer[prayer],
                        masjidByPrayer[prayer]
                    )
                }
            }
        }
    }
}
