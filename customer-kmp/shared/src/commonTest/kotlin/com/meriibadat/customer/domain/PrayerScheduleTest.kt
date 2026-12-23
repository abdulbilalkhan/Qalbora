package com.meriibadat.customer.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PrayerScheduleTest {
    @Test
    fun supportsAllFourMadhhabs() {
        assertEquals(4, Madhhab.entries.size)
        assertEquals(2, Madhhab.HANAFI.asrShadowFactor)
        assertEquals(1, Madhhab.SHAFI.asrShadowFactor)
    }

    @Test
    fun rejectsInvalidCoordinates() {
        assertFailsWith<IllegalArgumentException> {
            DailyPrayerSchedule(
                localDate = "2026-12-24",
                timeZoneId = "Asia/Kolkata",
                latitude = 100.0,
                longitude = 72.8,
                calculationMethod = PrayerCalculationMethod.CUSTOM,
                madhhab = Madhhab.HANAFI,
                prayers = emptyList()
            )
        }
    }

    @Test
    fun rejectsDuplicatePrayerRows() {
        assertFailsWith<IllegalArgumentException> {
            DailyPrayerSchedule(
                localDate = "2026-12-24",
                timeZoneId = "Asia/Kolkata",
                latitude = 19.07,
                longitude = 72.87,
                calculationMethod = PrayerCalculationMethod.CUSTOM,
                madhhab = Madhhab.HANAFI,
                prayers = listOf(
                    PrayerTime(PrayerName.FAJR, "05:30", PrayerScheduleSource.CALCULATED),
                    PrayerTime(PrayerName.FAJR, "05:35", PrayerScheduleSource.VERIFIED_MASJID)
                )
            )
        }
    }
}
