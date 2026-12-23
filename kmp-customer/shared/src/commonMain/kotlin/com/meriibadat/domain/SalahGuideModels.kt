package com.meriibadat.domain

enum class SalahName { FAJR, DHUHR, ASR, MAGHRIB, ISHA, JANAZAH }
enum class RakatType { FARD, SUNNAH_MUAKKADAH, SUNNAH_GHAIR_MUAKKADAH, WITR, NAFL }
enum class SalahSchool { HANAFI, SHAFI, MALIKI, HANBALI, GENERAL }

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
    val reviewState: ReligiousReviewState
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
    val reviewState: ReligiousReviewState
)
