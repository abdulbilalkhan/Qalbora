package com.meriibadat.domain

import kotlinx.datetime.LocalTime

data class PrayerTimeline(
    val currentPrayer: String,
    val currentPrayerStartTime: LocalTime?,
    val currentPrayerEndTime: LocalTime,
    val nextPrayer: String,
    val nextPrayerTime: LocalTime,
    val nextPrayerEndTime: LocalTime,
    val nextPrayerIsTomorrow: Boolean
)

/**
 * Resolves the current and next prayer windows. Sunrise is the end of Fajr,
 * not a prayer. The final Isha window ends at tomorrow's Fajr.
 */
object PrayerTimelineResolver {
    private val prayerNames = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")

    fun resolve(
        now: LocalTime,
        fajr: String,
        sunrise: String,
        dhuhr: String,
        asr: String,
        maghrib: String,
        isha: String
    ): PrayerTimeline {
        val starts = listOf(fajr, dhuhr, asr, maghrib, isha).map(::parseTime)
        val sunriseMinute = parseTime(sunrise)
        require(starts.zipWithNext().all { (a, b) -> a < b }) {
            "Prayer times must be valid and strictly increasing"
        }
        require(starts[0] < sunriseMinute && sunriseMinute < starts[1]) {
            "Sunrise must fall between Fajr and Dhuhr"
        }
        val minute = now.hour * 60 + now.minute
        val nextIndex = starts.indexOfFirst { it > minute }
        val beforeFajr = nextIndex == 0
        val afterIsha = nextIndex == -1
        val currentIndex = when {
            beforeFajr || afterIsha -> 4
            else -> nextIndex - 1
        }
        val resolvedNextIndex = if (afterIsha) 0 else if (beforeFajr) 0 else nextIndex
        val currentStart = if (beforeFajr) null else LocalTime(starts[currentIndex] / 60, starts[currentIndex] % 60)
        val currentEndMinute = when (currentIndex) {
            0 -> sunriseMinute
            4 -> starts[0]
            else -> starts[currentIndex + 1]
        }
        val nextEndMinute = when (resolvedNextIndex) {
            0 -> sunriseMinute
            4 -> starts[0]
            else -> starts[resolvedNextIndex + 1]
        }
        return PrayerTimeline(
            currentPrayer = prayerNames[currentIndex],
            currentPrayerStartTime = currentStart,
            currentPrayerEndTime = LocalTime(currentEndMinute / 60, currentEndMinute % 60),
            nextPrayer = prayerNames[resolvedNextIndex],
            nextPrayerTime = LocalTime(starts[resolvedNextIndex] / 60, starts[resolvedNextIndex] % 60),
            nextPrayerEndTime = LocalTime(nextEndMinute / 60, nextEndMinute % 60),
            nextPrayerIsTomorrow = afterIsha
        )
    }

    private fun parseTime(value: String): Int {
        val time = LocalTime.parse(value.trim().substringBefore(" ").let {
            if (it.length == 5) "$it:00" else it
        })
        return time.hour * 60 + time.minute
    }
}
