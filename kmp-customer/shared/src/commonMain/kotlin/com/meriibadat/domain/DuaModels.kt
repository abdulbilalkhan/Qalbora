package com.meriibadat.domain

/**
 * Daily dua catalogue taxonomy. Actual Arabic/transliteration/translation must be
 * imported from reviewed, licensed sources before being shown as religious text.
 */
enum class DuaCategory {
    AFTER_EACH_PRAYER,
    AFTER_FAJR, AFTER_DHUHR, AFTER_ASR, AFTER_MAGHRIB, AFTER_ISHA,
    JANAZAH,
    BEFORE_EATING, AFTER_EATING, BEFORE_DRINKING, AFTER_DRINKING,
    BEFORE_SLEEP, AFTER_WAKING, BEFORE_WUDU, AFTER_WUDU,
    ENTERING_TOILET, LEAVING_TOILET, ENTERING_HOME, LEAVING_HOME,
    ENTERING_MASJID, LEAVING_MASJID,
    MORNING_ADHKAR, EVENING_ADHKAR, TRAVEL, DRESSING, SNEEZING,
    ILLNESS, RAIN, PARENTS, DISTRESS
}

enum class ReligiousReviewState { DRAFT, IN_REVIEW, APPROVED, REJECTED, PUBLISHED }

data class DuaEntry(
    val id: String,
    val category: DuaCategory,
    val title: String,
    val arabicText: String?,
    val transliteration: String?,
    val translation: String?,
    val languageTag: String,
    val sourceReference: String,
    val authenticityNote: String?,
    val reviewerId: String?,
    val reviewState: ReligiousReviewState,
    val sourceUrl: String? = null,
    val contentLicense: String? = null,
    val attribution: String? = null,
    val reviewedAt: String? = null
)

data class DuaCategoryInfo(
    val category: DuaCategory,
    val titleKey: String,
    val sortOrder: Int
)

/** A catalogue item is displayable only after provenance, licensing and review exist. */
object DuaPublicationValidator {
    fun canPublish(entry: DuaEntry): Boolean =
        (entry.reviewState == ReligiousReviewState.APPROVED ||
            entry.reviewState == ReligiousReviewState.PUBLISHED) &&
            entry.sourceReference.isNotBlank() &&
            !entry.contentLicense.isNullOrBlank() &&
            !entry.attribution.isNullOrBlank() &&
            !entry.reviewerId.isNullOrBlank() &&
            !entry.reviewedAt.isNullOrBlank()
}
