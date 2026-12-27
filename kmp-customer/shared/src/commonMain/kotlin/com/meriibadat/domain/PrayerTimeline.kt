package com.meriibadat.domain

import kotlinx.datetime.LocalTime

data class PrayerTimeline(
    val currentPrayer: String,
    val nextPrayer: String,
    val nextPrayerTime: LocalTime,
    val nextPrayerIsTomorrow: Boolean
)

/**
 * Resolves the prayer period and the next prayer from a single local-day timetable.
 * Sunrise is intentionally not treated as a prayer.
 */
object PrayerTimelineResolver {
    private val prayerNames = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")

    fun resolve(
        now: LocalTime,
        fajr: String,
        dhuhr: String,
        asr: String,
        maghrib: String,
        isha: String
    ): PrayerTimeline {
        val schedule = listOf(fajr, dhuhr, asr, maghrib, isha).map(::parseTime)
        require(schedule.zipWithNext().all { (a, b) -> a < b }) {
            "Prayer times must be valid and strictly increasing"
        }
        val minute = now.hour * 60 + now.minute
        val nextIndex = schedule.indexOfFirst { it > minute }
        val currentIndex = when {
            nextIndex == -1 -> 4
            nextIndex == 0 -> 4
            else -> nextIndex - 1
        }
        val tomorrow = nextIndex == -1
        val resolvedNextIndex = if (tomorrow) 0 else nextIndex
        return PrayerTimeline(
            currentPrayer = prayerNames[currentIndex],
            nextPrayer = prayerNames[resolvedNextIndex],
            nextPrayerTime = LocalTime(schedule[resolvedNextIndex] / 60, schedule[resolvedNextIndex] % 60),
            nextPrayerIsTomorrow = tomorrow
        )
    }

    private fun parseTime(value: String): Int {
        val time = LocalTime.parse(value.trim().substringBefore(" ").let {
            if (it.length == 5) "$it:00" else it
        })
        return time.hour * 60 + time.minute
    }
}
