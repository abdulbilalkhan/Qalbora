package com.meriibadat.domain

import kotlinx.datetime.LocalTime

/**
 * Position of the sun along the daily prayer timeline, from Fajr to Isha.
 * The value is clamped so times before Fajr and after Isha stay at the arc endpoints.
 */
object PrayerDayProgress {
    fun fraction(now: LocalTime, fajr: String, isha: String): Float {
        val start = minuteOfDay(fajr)
        val end = minuteOfDay(isha)
        require(end > start) { "Isha must be later than Fajr in the selected local timetable" }
        val current = now.hour * 60 + now.minute
        return ((current - start).toFloat() / (end - start).toFloat()).coerceIn(0f, 1f)
    }

    fun fractionAt(time: String, fajr: String, isha: String): Float =
        fraction(LocalTime.parse(normalize(time)), fajr, isha)

    private fun minuteOfDay(value: String): Int {
        val time = LocalTime.parse(normalize(value))
        return time.hour * 60 + time.minute
    }

    private fun normalize(value: String): String =
        value.trim().substringBefore(" ").let { if (it.length == 5) "$it:00" else it }
}
