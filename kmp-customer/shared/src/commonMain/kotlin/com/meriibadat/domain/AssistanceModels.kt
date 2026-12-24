package com.meriibadat.domain

enum class AssistanceType {
    FOOD, CLEAN_WATER, MEDICAL_CARE, EDUCATION, SHELTER,
    CLOTHING, EMERGENCY_CASH, LIVELIHOOD, DISABILITY_SUPPORT,
    REFUGEE_SUPPORT, DISASTER_RELIEF, OTHER
}

enum class AssistanceRequestState { DRAFT, SUBMITTED, NEEDS_INFORMATION, APPROVED, DECLINED, FULFILLED, CLOSED }

data class AssistanceRequest(
    val id: String,
    val countryCode: String,
    val regionCode: String?,
    val assistanceType: AssistanceType,
    val summary: String,
    val requestedAmountMinorUnits: Long?,
    val currencyCode: String?,
    val preferredContactMethod: String?,
    val consentToShareWithAssignedOrganization: Boolean,
    val state: AssistanceRequestState
)

data class AidDistributionRecord(
    val campaignId: String,
    val assistanceType: AssistanceType,
    val beneficiaryCountryCode: String,
    val deliveredAt: String,
    val quantity: String?,
    val amountMinorUnits: Long?,
    val currencyCode: String?,
    val evidenceReference: String,
    val privacySafeImpactSummary: String
)
