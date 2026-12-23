package com.meriibadat.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReligiousFeatureModelsTest {
    @Test
    fun dailyDuaTaxonomyCoversTheRequestedLifeActivities() {
        val categories = DuaCategory.entries.toSet()
        assertTrue(DuaCategory.AFTER_EACH_PRAYER in categories)
        assertTrue(DuaCategory.AFTER_FAJR in categories)
        assertTrue(DuaCategory.AFTER_DHUHR in categories)
        assertTrue(DuaCategory.AFTER_ASR in categories)
        assertTrue(DuaCategory.AFTER_MAGHRIB in categories)
        assertTrue(DuaCategory.AFTER_ISHA in categories)
        assertTrue(DuaCategory.JANAZAH in categories)
        assertTrue(DuaCategory.BEFORE_EATING in categories)
        assertTrue(DuaCategory.AFTER_EATING in categories)
        assertTrue(DuaCategory.BEFORE_SLEEP in categories)
        assertTrue(DuaCategory.AFTER_WAKING in categories)
        assertTrue(DuaCategory.BEFORE_WUDU in categories)
        assertTrue(DuaCategory.AFTER_WUDU in categories)
        assertTrue(DuaCategory.BEFORE_DRINKING in categories)
        assertTrue(DuaCategory.AFTER_DRINKING in categories)
    }

    @Test
    fun janazahIsNotRepresentedAsOrdinaryRakat() {
        assertFalse(SalahName.entries.any { it.name == "JANAZAH" })
    }

    @Test
    fun givingTypesCoverZakatFitraAndCharity() {
        val types = GivingType.entries.toSet()
        assertTrue(GivingType.ZAKAT in types)
        assertTrue(GivingType.ZAKAT_AL_FITR in types)
        assertTrue(GivingType.SADAQAH in types)
        assertTrue(GivingType.SADAQAH_JARIYAH in types)
        assertTrue(GivingType.FIDYA in types)
        assertTrue(GivingType.KAFFARAH in types)
        assertTrue(GivingType.USHR in types)
        assertTrue(GivingType.QURBANI_UDHIYAH in types)
    }

    @Test
    fun rakatTotalsIncludeOnlyExplicitlySuppliedUnits() {
        val profile = RakatBreakdown(
            prayer = SalahName.FAJR,
            school = SalahSchool.GENERAL,
            fard = 2,
            sunnahMuakkadahBefore = 2,
            sunnahMuakkadahAfter = 0,
            sourceReference = "review-required",
            reviewState = ReligiousReviewState.DRAFT
        )
        assertEquals(4, profile.totalListedRakats)
    }
}
