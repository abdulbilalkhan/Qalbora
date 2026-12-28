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
    @Test
    fun exposesCurrentAndNextPrayerStartAndEndTimes() {
        val result = PrayerTimelineResolver.resolve(
            LocalTime(13, 0), fajr, "06:15", dhuhr, asr, maghrib, isha
        )
        assertEquals(LocalTime(12, 15), result.currentPrayerStartTime)
        assertEquals(LocalTime(15, 30), result.currentPrayerEndTime)
        assertEquals(LocalTime(15, 30), result.nextPrayerTime)
        assertEquals(LocalTime(18, 10), result.nextPrayerEndTime)
    }

    @Test
    fun fajrEndsAtSunriseAndNextPrayerIsDhuhr() {
        val result = PrayerTimelineResolver.resolve(
            LocalTime(5, 30), fajr, "06:15", dhuhr, asr, maghrib, isha
        )
        assertEquals("Fajr", result.currentPrayer)
        assertEquals(LocalTime(5, 0), result.currentPrayerStartTime)
        assertEquals(LocalTime(6, 15), result.currentPrayerEndTime)
        assertEquals("Dhuhr", result.nextPrayer)
    }

}
