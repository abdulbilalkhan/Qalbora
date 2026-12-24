package com.meriibadat.domain

enum class GivingType {
    ZAKAT, ZAKAT_AL_FITR, SADAQAH, SADAQAH_JARIYAH,
    FIDYA, KAFFARAH, USHR, QURBANI_UDHIYAH, GENERAL_DONATION
}

enum class GivingCause {
    FOOD, CLEAN_WATER, HEALTHCARE, EDUCATION, SHELTER,
    ORPHANS, REFUGEES, DISASTER_RELIEF, MOSQUE, ACCESSIBILITY, OTHER
}

enum class GivingVerificationState { UNVERIFIED, IN_REVIEW, VERIFIED, REJECTED }

data class GivingOrganization(
    val id: String,
    val name: String,
    val countryCode: String,
    val registrationReference: String?,
    val verificationState: String,
    val website: String?,
    val impactReportingUrl: String?
)

data class GivingCampaign(
    val id: String,
    val organizationId: String,
    val title: String,
    val description: String,
    val causes: Set<GivingCause>,
    val acceptedGivingTypes: Set<GivingType>,
    val currencyCode: String,
    val restrictedUse: Boolean,
    val beneficiaryRegion: String,
    val verificationState: String
)

data class ZakatCalculationInput(
    val currencyCode: String,
    val cashAndSavings: String,
    val goldValue: String,
    val silverValue: String,
    val investmentsAndTradeGoods: String,
    val receivableDebts: String,
    val eligibleShortTermLiabilities: String,
    val nisabBasis: String,
    val scholarMethodReference: String?
)

data class GivingPaymentIntent(
    val campaignId: String,
    val givingType: GivingType,
    val amountMinorUnits: Long,
    val currencyCode: String,
    val idempotencyKey: String
)

/**
 * A listing must not imply that a charity is vetted or Zakat-eligible merely
 * because it has been entered by an administrator.
 */
object GivingPublicationValidator {
    fun canListOrganization(organization: GivingOrganization): Boolean =
        organization.verificationState == GivingVerificationState.VERIFIED.name &&
            organization.name.isNotBlank() &&
            organization.countryCode.length == 2 &&
            !organization.registrationReference.isNullOrBlank()

    fun canAcceptGivingType(
        organization: GivingOrganization,
        campaign: GivingCampaign,
        givingType: GivingType,
        campaignReviewed: Boolean,
        feeDisclosurePresent: Boolean
    ): Boolean =
        canListOrganization(organization) &&
            campaign.organizationId == organization.id &&
            campaign.verificationState == GivingVerificationState.VERIFIED.name &&
            campaignReviewed &&
            feeDisclosurePresent &&
            givingType in campaign.acceptedGivingTypes &&
            campaign.currencyCode.length == 3 &&
            campaign.beneficiaryRegion.isNotBlank()
}
