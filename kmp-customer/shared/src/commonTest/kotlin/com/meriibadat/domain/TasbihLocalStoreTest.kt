package com.meriibadat.domain

import com.russhwolf.settings.MapSettings
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TasbihLocalStoreTest {

    @Test
    fun snapshotIsRestoredFromSettings() {
        val settings = MapSettings()
        val store = TasbihLocalStore(settings)
        val expected = TasbihSnapshot(
            dhikr = "Alhamdulillah",
            arabic = "الْحَمْدُ لِلَّٰهِ",
            transliteration = "Alhamdulillah",
            translation = "All praise is due to Allah",
            target = 100,
            count = 27,
            totalCount = 527
        )

        store.save(expected)

        assertEquals(expected, TasbihLocalStore(settings).load())
    }

    @Test
    fun loadUsesDefaultsWhenNothingHasBeenSaved() {
        val snapshot = TasbihLocalStore(MapSettings()).load()

        assertEquals("SubhanAllah", snapshot.dhikr)
        assertEquals("سُبْحَانَ اللّٰهِ", snapshot.arabic)
        assertEquals(33, snapshot.target)
        assertEquals(0, snapshot.count)
        assertEquals(0L, snapshot.totalCount)
        assertEquals(0L, snapshot.completedRounds)
        assertEquals(0f, snapshot.progress)
    }

    @Test
    fun saveClampsInvalidTargetAndNegativeCounts() {
        val settings = MapSettings()
        TasbihLocalStore(settings).save(
            TasbihSnapshot(target = 0, count = -5, totalCount = -10)
        )

        val restored = TasbihLocalStore(settings).load()
        assertEquals(1, restored.target)
        assertEquals(0, restored.count)
        assertEquals(0L, restored.totalCount)
    }

    @Test
    fun recordCountAndUndoUpdateDailyStatistics() {
        val store = TasbihLocalStore(MapSettings())
        val day = LocalDate(2026, 12, 27)

        store.recordCount(day)
        store.recordCount(day)
        store.recordCount(day)

        assertEquals(3L, store.stats(day).today)

        store.recordUndo(day)
        assertEquals(2L, store.stats(day).today)

        store.recordUndo(day)
        store.recordUndo(day)
        store.recordUndo(day)
        assertEquals(0L, store.stats(day).today)
    }

    @Test
    fun undoNeverMakesDailyCountNegative() {
        val store = TasbihLocalStore(MapSettings())
        val day = LocalDate(2026, 12, 27)

        store.recordUndo(day)

        assertEquals(0L, store.stats(day).today)
        assertTrue(store.stats(day).lastSevenDays >= 0L)
    }

    @Test
    fun statisticsAggregateSevenAndThirtyDayWindows() {
        val store = TasbihLocalStore(MapSettings())
        val today = LocalDate(2026, 12, 27)

        store.recordCount(today)
        store.recordCount(today)
        store.recordCount(today.minus(1, kotlinx.datetime.DateTimeUnit.DAY))
        store.recordCount(today.minus(6, kotlinx.datetime.DateTimeUnit.DAY))
        store.recordCount(today.minus(7, kotlinx.datetime.DateTimeUnit.DAY))
        store.recordCount(today.minus(29, kotlinx.datetime.DateTimeUnit.DAY))
        store.recordCount(today.minus(30, kotlinx.datetime.DateTimeUnit.DAY))

        val stats = store.stats(today)
        assertEquals(2L, stats.today)
        assertEquals(4L, stats.lastSevenDays)
        assertEquals(6L, stats.lastThirtyDays)
    }

    @Test
    fun progressAndCompletedRoundsReflectTarget() {
        val snapshot = TasbihSnapshot(target = 33, count = 11, totalCount = 70)

        assertEquals(1f / 3f, snapshot.progress, 0.0001f)
        assertEquals(2L, snapshot.completedRounds)
        assertFalse(snapshot.progress > 1f)
    }
}
