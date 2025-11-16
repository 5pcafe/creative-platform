package com.vn.fivep.creativeplatform.partner.domain.model

import java.time.Instant
import java.util.UUID

enum class PartnerCampaignDraftState {
    DRAFT,
    SUBMITTED,
    APPROVED,
    REJECTED
}

data class PartnerCampaignDraft(
    val id: UUID? = null,
    val partnerId: UUID,
    val storeIds: Set<UUID> = emptySet(),
    val giftTemplate: PartnerGiftTemplate,
    val campaignTemplate: PartnerCampaignTemplate,
    val notes: String? = null,
    val state: PartnerCampaignDraftState = PartnerCampaignDraftState.DRAFT,
    val createdBy: UUID,
    val updatedBy: UUID,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
) {
    fun submit(submitterId: UUID): PartnerCampaignDraft = copy(
        state = PartnerCampaignDraftState.SUBMITTED,
        updatedBy = submitterId
    )

    fun approve(approverId: UUID): PartnerCampaignDraft = copy(
        state = PartnerCampaignDraftState.APPROVED,
        updatedBy = approverId
    )

    fun reject(reviewerId: UUID, reason: String?): PartnerCampaignDraft = copy(
        state = PartnerCampaignDraftState.REJECTED,
        updatedBy = reviewerId,
        notes = reason
    )
}

enum class PartnerCampaignSyncStatus {
    SYNC_PENDING,
    SYNC_FAILED,
    SYNCED
}

data class PartnerCampaignSync(
    val id: UUID? = null,
    val draftId: UUID,
    val partnerId: UUID,
    val giftTypeId: UUID? = null,
    val campaignId: UUID? = null,
    val status: PartnerCampaignSyncStatus = PartnerCampaignSyncStatus.SYNC_PENDING,
    val lastError: String? = null,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null
) {
    fun markSynced(giftType: UUID, campaign: UUID): PartnerCampaignSync = copy(
        giftTypeId = giftType,
        campaignId = campaign,
        status = PartnerCampaignSyncStatus.SYNCED,
        lastError = null
    )

    fun markFailed(error: String): PartnerCampaignSync = copy(
        status = PartnerCampaignSyncStatus.SYNC_FAILED,
        lastError = error
    )
}
