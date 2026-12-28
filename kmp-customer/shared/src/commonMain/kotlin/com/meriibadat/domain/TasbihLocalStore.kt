package com.meriibadat.domain

import com.russhwolf.settings.Settings
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

data class TasbihSnapshot(
    val dhikr: String = "SubhanAllah",
    val arabic: String = "سُبْحَانَ اللّٰهِ",
    val transliteration: String = "SubhanAllah",
    val translation: String = "Glory be to Allah",
    val target: Int = 33,
    val count: Int = 0,
    val totalCount: Long = 0,
    val subhanAllahCount: Int = 0,
    val alhamdulillahCount: Int = 0,
    val AllahuAkbarCount: Int = 0
) {
    val completedRounds: Long get() = totalCount / target
    val progress: Float get() = (count.toFloat() / target).coerceIn(0f, 1f)
}

data class TasbihStats(
    val today: Long,
    val lastSevenDays: Long,
    val lastThirtyDays: Long
)

class TasbihLocalStore(private val settings: Settings = Settings()) {
    fun load(): TasbihSnapshot = TasbihSnapshot(
        dhikr = settings.getString(KEY_DHIKR, "SubhanAllah"),
        arabic = settings.getString(KEY_ARABIC, "سُبْحَانَ اللّٰهِ"),
        transliteration = settings.getString(KEY_TRANSLITERATION, "SubhanAllah"),
        translation = settings.getString(KEY_TRANSLATION, "Glory be to Allah"),
        target = settings.getInt(KEY_TARGET, 33).coerceIn(1, 100000),
        count = settings.getInt(KEY_COUNT, 0).coerceAtLeast(0),
        totalCount = settings.getLong(KEY_TOTAL, 0L).coerceAtLeast(0L),
        subhanAllahCount = settings.getInt(KEY_SUBHAN, 0).coerceIn(0, 33),
        alhamdulillahCount = settings.getInt(KEY_ALHAMDULILLAH, 0).coerceIn(0, 33),
        AllahuAkbarCount = settings.getInt(KEY_ALLAHU_AKBAR, 0).coerceIn(0, 34)
    )

    fun save(snapshot: TasbihSnapshot) {
        settings.putString(KEY_DHIKR, snapshot.dhikr)
        settings.putString(KEY_ARABIC, snapshot.arabic)
        settings.putString(KEY_TRANSLITERATION, snapshot.transliteration)
        settings.putString(KEY_TRANSLATION, snapshot.translation)
        settings.putInt(KEY_TARGET, snapshot.target.coerceIn(1, 100000))
        settings.putInt(KEY_COUNT, snapshot.count.coerceAtLeast(0))
        settings.putLong(KEY_TOTAL, snapshot.totalCount.coerceAtLeast(0L))
        settings.putInt(KEY_SUBHAN, snapshot.subhanAllahCount.coerceIn(0, 33))
        settings.putInt(KEY_ALHAMDULILLAH, snapshot.alhamdulillahCount.coerceIn(0, 33))
        settings.putInt(KEY_ALLAHU_AKBAR, snapshot.AllahuAkbarCount.coerceIn(0, 34))
    }

    fun recordCount(date: LocalDate = today()) {
        val key = dayKey(date)
        settings.putLong(key, settings.getLong(key, 0L) + 1L)
    }

    fun recordUndo(date: LocalDate = today()) {
        val key = dayKey(date)
        settings.putLong(key, (settings.getLong(key, 0L) - 1L).coerceAtLeast(0L))
    }

    fun stats(date: LocalDate = today()): TasbihStats {
        fun sum(days: Int): Long = (0 until days).sumOf { offset ->
            settings.getLong(dayKey(date.minus(offset, kotlinx.datetime.DateTimeUnit.DAY)), 0L)
        }
        return TasbihStats(
            today = settings.getLong(dayKey(date), 0L),
            lastSevenDays = sum(7),
            lastThirtyDays = sum(30)
        )
    }

    private fun dayKey(date: LocalDate) = "tasbih_day_${date}"
    private fun today(): LocalDate =
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

    private companion object {
        const val KEY_DHIKR = "tasbih_dhikr"
        const val KEY_ARABIC = "tasbih_arabic"
        const val KEY_TRANSLITERATION = "tasbih_transliteration"
        const val KEY_TRANSLATION = "tasbih_translation"
        const val KEY_TARGET = "tasbih_target"
        const val KEY_COUNT = "tasbih_count"
        const val KEY_TOTAL = "tasbih_total"
        const val KEY_SUBHAN = "tasbih_subhanallah_count"
        const val KEY_ALHAMDULILLAH = "tasbih_alhamdulillah_count"
        const val KEY_ALLAHU_AKBAR = "tasbih_allahuakbar_count"
    }
}
