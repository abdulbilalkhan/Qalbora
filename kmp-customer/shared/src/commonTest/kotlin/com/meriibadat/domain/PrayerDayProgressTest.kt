package com.meriibadat.domain

import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PrayerDayProgressTest {
    @Test
    fun mapsFajrToZeroAndIshaToOne() {
        assertEquals(0f, PrayerDayProgress.fraction(LocalTime(5, 0), "05:00", "19:00"))
        assertEquals(1f, PrayerDayProgress.fraction(LocalTime(19, 0), "05:00", "19:00"))
    }

    @Test
    fun mapsMiddayToProportionalPosition() {
        assertEquals(0.5f, PrayerDayProgress.fraction(LocalTime(12, 0), "05:00", "19:00"))
    }

    @Test
    fun clampsTimesOutsidePrayerDay() {
        assertEquals(0f, PrayerDayProgress.fraction(LocalTime(4, 59), "05:00", "19:00"))
        assertEquals(1f, PrayerDayProgress.fraction(LocalTime(20, 0), "05:00", "19:00"))
    }

    @Test
    fun rejectsInvalidOrReversedPrayerWindow() {
        assertFailsWith<IllegalArgumentException> {
            PrayerDayProgress.fraction(LocalTime(12, 0), "19:00", "05:00")
        }
    }
}
