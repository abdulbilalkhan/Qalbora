package com.meriibadat.domain

import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class PrayerTimelineTest {
    private val fajr = "05:00"
    private val dhuhr = "12:15"
    private val asr = "15:30"
    private val maghrib = "18:10"
    private val isha = "19:30"

    @Test
    fun resolvesCurrentAndNextPrayerDuringDay() {
        val result = PrayerTimelineResolver.resolve(
            LocalTime(13, 0), fajr, "06:15", dhuhr, asr, maghrib, isha
        )
        assertEquals("Dhuhr", result.currentPrayer)
        assertEquals("Asr", result.nextPrayer)
        assertEquals(LocalTime(15, 30), result.nextPrayerTime)
        assertTrue(!result.nextPrayerIsTomorrow)
    }

    @Test
    fun beforeFajrUsesPreviousNightPeriodAndTodaysFajr() {
        val result = PrayerTimelineResolver.resolve(
            LocalTime(4, 30), fajr, "06:15", dhuhr, asr, maghrib, isha
        )
        assertEquals("Isha", result.currentPrayer)
        assertEquals("Fajr", result.nextPrayer)
        assertTrue(!result.nextPrayerIsTomorrow)
    }

    @Test
    fun afterIshaRollsNextPrayerToTomorrowFajr() {
        val result = PrayerTimelineResolver.resolve(
            LocalTime(22, 0), fajr, "06:15", dhuhr, asr, maghrib, isha
        )
        assertEquals("Isha", result.currentPrayer)
        assertEquals("Fajr", result.nextPrayer)
        assertEquals(LocalTime(5, 0), result.nextPrayerTime)
        assertTrue(result.nextPrayerIsTomorrow)
    }

    @Test
    fun rejectsNonIncreasingPrayerTimes() {
        assertFailsWith<IllegalArgumentException> {
            PrayerTimelineResolver.resolve(
                LocalTime(13, 0), fajr, "06:15", "12:15", "11:30", maghrib, isha
            )
        }
    }
}
