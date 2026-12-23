package com.meriibadat.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class PrayerScheduleResolverTest {
    private val preferences = PrayerPreferences(authority = TimetableAuthority.BOTH)
    private val calculated = listOf(
        PrayerTime(Prayer.FAJR, "05:10", TimetableOrigin.CALCULATED),
        PrayerTime(Prayer.DHUHR, "12:30", TimetableOrigin.CALCULATED)
    )
    private val masjid = listOf(
        PrayerTime(Prayer.FAJR, "05:35", TimetableOrigin.MASJID_PUBLISHED, "Local Masjid", true),
        PrayerTime(Prayer.DHUHR, "13:15", TimetableOrigin.MASJID_PUBLISHED, "Local Masjid", false)
    )

    @Test
    fun prayerPreferencesRequireAnExplicitSingleSchoolAndMethodChoice() {
        val defaults = PrayerPreferences()
        assertEquals(null, defaults.madhhab)
        assertEquals(null, defaults.calculationMethod)
    }

    @Test
    fun bothAuthorityShowsCalculatedAndOnlyVerifiedMasjidTimes() {
        val result = PrayerScheduleResolver.resolve(preferences, calculated, masjid)
        assertEquals(listOf("05:10", "05:35", "12:30"), result.map { it.localTime })
    }

    @Test
    fun calculationAuthorityDoesNotShowMasjidJamaatTimes() {
        val result = PrayerScheduleResolver.resolve(
            preferences.copy(authority = TimetableAuthority.CALCULATION),
            calculated,
            masjid
        )
        assertEquals(listOf("05:10", "12:30"), result.map { it.localTime })
    }

    @Test
    fun unverifiedMasjidTimesAreNeverUsedAsAuthority() {
        val result = PrayerScheduleResolver.resolve(
            preferences.copy(authority = TimetableAuthority.VERIFIED_LOCAL_MASJID),
            calculated,
            masjid
        )
        assertEquals(listOf("05:35"), result.map { it.localTime })
    }
}
