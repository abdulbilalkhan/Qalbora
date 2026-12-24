package com.meriibadat.domain

enum class SalahName { FAJR, DHUHR, ASR, MAGHRIB, ISHA }
enum class RakatType { FARD, SUNNAH_MUAKKADAH, SUNNAH_GHAIR_MUAKKADAH, WITR, NAFL }
enum class SalahSchool { HANAFI, SHAFI, MALIKI, HANBALI, GENERAL }
enum class SalahGuideType { DAILY_SALAH, WUDU, JANAZAH, JUMUAH, TRAVEL_SALAH, PROSTRATION }

data class RakatBreakdown(
    val prayer: SalahName,
    val school: SalahSchool,
    val fard: Int,
    val sunnahMuakkadahBefore: Int,
    val sunnahMuakkadahAfter: Int,
    val sunnahGhairMuakkadahBefore: Int = 0,
    val naflBefore: Int = 0,
    val naflAfter: Int = 0,
    val witr: Int = 0,
    val witrStatusNote: String? = null,
    val sourceReference: String,
    val reviewState: ReligiousReviewState,
    val reviewedBy: String? = null,
    val reviewedAt: String? = null
) {
    val totalListedRakats: Int
        get() = fard + sunnahMuakkadahBefore + sunnahMuakkadahAfter +
            sunnahGhairMuakkadahBefore + naflBefore + naflAfter + witr
}

data class SalahGuideStep(
    val stepNumber: Int,
    val title: String,
    val instruction: String,
    val evidenceReference: String,
    val schoolScope: SalahSchool
)

data class SalahGuide(
    val id: String,
    val title: String,
    val languageTag: String,
    val schoolScope: SalahSchool,
    val steps: List<SalahGuideStep>,
    val sourceReferences: List<String>,
    val reviewState: ReligiousReviewState,
    val guideType: SalahGuideType = SalahGuideType.DAILY_SALAH,
    val reviewedBy: String? = null,
    val reviewedAt: String? = null
)

/**
 * Fard counts are common obligatory counts. Optional prayers and Witr are never
 * summed into a single obligation; school-specific details need a reviewed profile.
 */
object SalahPublicationValidator {
    private val obligatoryFardCounts = mapOf(
        SalahName.FAJR to 2,
        SalahName.DHUHR to 4,
        SalahName.ASR to 4,
        SalahName.MAGHRIB to 3,
        SalahName.ISHA to 4
    )

    fun validFardCount(profile: RakatBreakdown): Boolean =
        obligatoryFardCounts[profile.prayer] == profile.fard

    fun canPublish(profile: RakatBreakdown): Boolean =
        validFardCount(profile) &&
            profile.reviewState in setOf(
                ReligiousReviewState.APPROVED,
                ReligiousReviewState.PUBLISHED
            ) &&
            profile.sourceReference.isNotBlank() &&
            !profile.reviewedBy.isNullOrBlank() &&
            !profile.reviewedAt.isNullOrBlank()

    fun canPublish(guide: SalahGuide): Boolean =
        guide.steps.isNotEmpty() &&
            guide.steps.map { it.stepNumber } == guide.steps.indices.map { it + 1 } &&
            guide.steps.all { it.evidenceReference.isNotBlank() && it.instruction.isNotBlank() } &&
            guide.sourceReferences.isNotEmpty() &&
            guide.sourceReferences.all(String::isNotBlank) &&
            guide.reviewState in setOf(
                ReligiousReviewState.APPROVED,
                ReligiousReviewState.PUBLISHED
            ) &&
            !guide.reviewedBy.isNullOrBlank() &&
            !guide.reviewedAt.isNullOrBlank()
}
