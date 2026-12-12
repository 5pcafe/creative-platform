package com.vn.fivep.creativeplatform.rewards.application.service

import com.vn.fivep.creativeplatform.rewards.domain.event.GiftActivated
import com.vn.fivep.creativeplatform.rewards.domain.event.GiftExpired
import com.vn.fivep.creativeplatform.rewards.domain.event.GiftIssued
import com.vn.fivep.creativeplatform.rewards.domain.event.GiftRedeemed
import com.vn.fivep.creativeplatform.rewards.domain.event.GiftRevoked
import com.vn.fivep.creativeplatform.rewards.domain.model.Campaign
import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignSource
import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignStatus
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftExpiryType
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftType
import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGift
import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGiftState
import com.vn.fivep.creativeplatform.rewards.domain.model.Redemption
import com.vn.fivep.creativeplatform.rewards.domain.repository.CampaignRepository
import com.vn.fivep.creativeplatform.rewards.domain.repository.GiftTypeRepository
import com.vn.fivep.creativeplatform.rewards.domain.repository.IssuedGiftRepository
import com.vn.fivep.creativeplatform.rewards.domain.repository.RedemptionRepository
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import kotlinx.coroutines.flow.toList
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Service
class RewardsService(
    private val giftTypeRepository: GiftTypeRepository,
    private val campaignRepository: CampaignRepository,
    private val issuedGiftRepository: IssuedGiftRepository,
    private val redemptionRepository: RedemptionRepository,
    private val publisher: ApplicationEventPublisher
) {

    suspend fun listGiftTypes(page: Int, size: Int): PagedResult<GiftType> =
        giftTypeRepository.list(page, size)

    suspend fun getGiftType(id: UUID): GiftType =
        giftTypeRepository.findById(id) ?: error("Gift type not found")

    @Transactional
    suspend fun createGiftType(command: GiftTypeCommand): GiftType {
        require(command.name.isNotBlank()) { "Gift type name is required" }
        val giftType = GiftType(
            name = command.name,
            description = command.description,
            code = command.code,
            kind = command.kind,
            image = command.image,
            condition = command.condition,
            discountMaxAmount = command.discountMaxAmount,
            discountPercent = command.discountPercent,
            minBillAmount = command.minBillAmount,
            userGuide = command.userGuide
        )
        return giftTypeRepository.save(giftType)
    }

    @Transactional
    suspend fun updateGiftType(id: UUID, command: GiftTypeCommand): GiftType {
        require(command.name.isNotBlank()) { "Gift type name is required" }
        val existing = giftTypeRepository.findById(id) ?: error("Gift type not found")
        val updated = existing.copy(
            name = command.name,
            description = command.description,
            code = command.code,
            kind = command.kind,
            image = command.image,
            condition = command.condition,
            discountMaxAmount = command.discountMaxAmount,
            discountPercent = command.discountPercent,
            minBillAmount = command.minBillAmount,
            userGuide = command.userGuide
        )
        return giftTypeRepository.save(updated)
    }

    suspend fun listCampaigns(page: Int, size: Int): PagedResult<Campaign> =
        campaignRepository.list(page, size)

    suspend fun listCampaignsByPartner(
        partnerId: UUID,
        page: Int,
        size: Int,
        name: String?,
        status: CampaignStatus?
    ): PagedResult<Campaign> =
        campaignRepository.listByPartner(partnerId, page, size, name, status)

    suspend fun getCampaign(id: UUID): Campaign =
        campaignRepository.findById(id) ?: error("Campaign not found")

    suspend fun getCampaignForPartner(partnerId: UUID, campaignId: UUID): Campaign {
        val campaign = campaignRepository.findById(campaignId) ?: error("Campaign not found")
        require(campaign.partnerId == partnerId) { "Campaign does not belong to partner" }
        return campaign
    }

    @Transactional
    suspend fun createCampaign(command: CampaignCommand): Campaign {
        // Ensure referenced gift type exists
        giftTypeRepository.findById(command.giftTypeId) ?: error("Gift type not found")
        val campaign = Campaign(
            giftTypeId = command.giftTypeId,
            name = command.name,
            source = command.source,
            partnerId = command.partnerId,
            startAt = command.startAt,
            endAt = command.endAt,
            perUserLimit = command.perUserLimit,
            status = command.status,
            totalStock = command.totalStock,
            price = command.price,
            giftExpiryType = command.giftExpiryType,
            giftExpiryValue = command.giftExpiryValue
        )
        validateCampaignWindow(campaign)
        return campaignRepository.save(campaign)
    }

    @Transactional
    suspend fun updateCampaign(id: UUID, command: CampaignCommand): Campaign {
        val existing = campaignRepository.findById(id) ?: error("Campaign not found")
        if (existing.status == CampaignStatus.ENDED) {
            error("Cannot update ended campaign")
        }

        giftTypeRepository.findById(command.giftTypeId) ?: error("Gift type not found")

        val updated = existing.copy(
            giftTypeId = command.giftTypeId,
            name = command.name,
            source = command.source,
            partnerId = existing.partnerId ?: command.partnerId,
            startAt = command.startAt,
            endAt = command.endAt,
            perUserLimit = command.perUserLimit,
            status = command.status,
            totalStock = command.totalStock,
            price = command.price,
            giftExpiryType = command.giftExpiryType,
            giftExpiryValue = command.giftExpiryValue,
            totalClaimed = existing.totalClaimed
        )
        validateCampaignWindow(updated)
        return campaignRepository.save(updated)
    }

    @Transactional
    suspend fun activateCampaign(id: UUID): Campaign {
        val campaign = campaignRepository.findById(id) ?: error("Campaign not found")
        if (campaign.status == CampaignStatus.ENDED) error("Campaign already ended")
        val updated = campaign.copy(status = CampaignStatus.ACTIVE)
        validateCampaignWindow(updated)
        return campaignRepository.save(updated)
    }

    @Transactional
    suspend fun endCampaign(id: UUID): Campaign {
        val campaign = campaignRepository.findById(id) ?: error("Campaign not found")
        val updated = campaign.copy(status = CampaignStatus.ENDED)
        return campaignRepository.save(updated)
    }

    @Transactional
    suspend fun transitionScheduledCampaigns(now: Instant = Instant.now()): CampaignLifecycleResult {
        val pendingActivations = campaignRepository.findStartingBefore(now).toList()
        val pendingEndings = campaignRepository.findEndingBefore(now).toList()

        val activated = mutableListOf<Campaign>()
        pendingActivations.forEach { campaign ->
            val updated = campaign.copy(status = CampaignStatus.ACTIVE)
            validateCampaignWindow(updated)
            activated += campaignRepository.save(updated)
        }

        val ended = mutableListOf<Campaign>()
        pendingEndings.forEach { campaign ->
            val updated = campaign.copy(status = CampaignStatus.ENDED)
            ended += campaignRepository.save(updated)
        }

        return CampaignLifecycleResult(
            activated = activated,
            ended = ended
        )
    }

    suspend fun listUserGifts(userId: String, state: IssuedGiftState?): List<IssuedGift> =
        issuedGiftRepository.findByUser(userId, state).toList()

    @Transactional
    suspend fun issueManualGift(
        campaignId: UUID,
        userId: String,
        partnerId: UUID?,
        storeId: UUID?,
        staffId: UUID?,
        billId: UUID?,
        billAmount: Long?
    ): IssuedGift {
        val now = Instant.now()
        val campaign = campaignRepository.findById(campaignId) ?: error("Campaign not found")
        require(campaign.canIssueMore()) { "Campaign out of stock" }
        require(campaign.isActive(now)) { "Campaign is not active" }

        val giftType = giftTypeRepository.findById(campaign.giftTypeId)
            ?: error("Gift type for campaign not found")

        val issuedGift = IssuedGift(
            userId = userId,
            campaignId = campaign.id ?: campaignId,
            giftTypeId = campaign.giftTypeId,
            code = generateGiftCode(giftType.code),
            giftName = giftType.name,
            giftDescription = giftType.description,
            giftRefId = giftType.condition.refId,
            giftRefName = giftType.condition.refName,
            imageUrl = giftType.image,
            state = IssuedGiftState.ISSUED,
            issuedAt = now,
            activatedAt = null,
            redeemedAt = null,
            expiresAt = campaign.resolveGiftExpiry(now),
            partnerId = partnerId,
            storeId = storeId,
            staffId = staffId,
            billId = billId,
            billAmount = billAmount,
            conditionSnapshot = giftType.condition
        )

        val saved = issuedGiftRepository.save(issuedGift)
        campaignRepository.save(campaign.incrementClaimed())

        publisher.publishEvent(
            GiftIssued(
                issuedGiftId = saved.id ?: error("Issued gift missing id"),
                userId = userId,
                campaignId = campaignId,
                giftTypeId = campaign.giftTypeId,
                partnerId = partnerId,
                storeId = storeId,
                staffId = staffId,
                billId = billId,
                billAmount = billAmount,
                state = saved.state,
                occurredAt = now,
                correlationId = null
            )
        )
        return saved
    }

    @Transactional
    suspend fun activateGift(issuedGiftId: UUID): IssuedGift {
        val issuedGift = issuedGiftRepository.findById(issuedGiftId) ?: error("Issued gift not found")
        require(issuedGift.state == IssuedGiftState.ISSUED) { "Gift must be in ISSUED state to activate" }
        val now = Instant.now()
        val updated = issuedGift.withState(
            newState = IssuedGiftState.ACTIVATED,
            activated = now
        )
        val saved = issuedGiftRepository.save(updated)
        publisher.publishEvent(
            GiftActivated(
                issuedGiftId = saved.id ?: issuedGiftId,
                userId = saved.userId,
                occurredAt = now
            )
        )
        return saved
    }

    @Transactional
    suspend fun redeemGift(command: RedeemGiftCommand): Pair<IssuedGift, Redemption> {
        val issuedGift = issuedGiftRepository.findById(command.issuedGiftId)
            ?: error("Issued gift not found")
//        require(issuedGift.state == IssuedGiftState.ACTIVATED) { "Gift must be activated before redemption" }
        return redeemIssuedGift(issuedGift, command.storeId, command.amount, command.partnerId, command.staffId)
    }

    @Transactional
    suspend fun redeemGiftByCode(command: RedeemGiftByCodeCommand): Pair<IssuedGift, Redemption> {
        val issuedGift = issuedGiftRepository.findByCode(command.code)
            ?: error("Issued gift not found")
//        require(issuedGift.state == IssuedGiftState.ACTIVATED) { "Gift must be activated before redemption" }
        return redeemIssuedGift(issuedGift, command.storeId, command.amount, command.partnerId, command.staffId)
    }

    private suspend fun redeemIssuedGift(
        issuedGift: IssuedGift,
        storeId: UUID?,
        amount: BigDecimal?,
        partnerId: UUID?,
        staffId: UUID?
    ): Pair<IssuedGift, Redemption> {
        val expectedPartner = issuedGift.partnerId
        if (expectedPartner != null) {
            require(storeId != null) { "Store is required for partner redemptions" }
            if (issuedGift.storeId != null) {
                require(issuedGift.storeId == storeId) { "Store mismatch for redemption" }
            }
            partnerId?.let { require(it == expectedPartner) { "Partner does not match issued gift" } }
        }

        val now = Instant.now()
        val redeemed = issuedGift.withState(
            newState = IssuedGiftState.REDEEMED,
            redeemed = now,
            store = storeId
        )
        val savedGift = issuedGiftRepository.save(redeemed)
        val issuedGiftIdValue = savedGift.id ?: issuedGift.id ?: error("Issued gift missing id after save")
        val redemption = Redemption(
            issuedGiftId = issuedGiftIdValue,
            storeId = storeId,
            partnerId = expectedPartner ?: partnerId,
            staffId = staffId,
            amount = amount,
            createdAt = now
        )
        val savedRedemption = redemptionRepository.save(redemption)

        publisher.publishEvent(
            GiftRedeemed(
                issuedGiftId = issuedGiftIdValue,
                userId = savedGift.userId,
                storeId = storeId,
                partnerId = redemption.partnerId,
                staffId = staffId,
                amount = amount,
                occurredAt = now
            )
        )
        return savedGift to savedRedemption
    }

    @Transactional
    suspend fun revokeGift(issuedGiftId: UUID, reason: String, correlationId: UUID?) {
        val issuedGift = issuedGiftRepository.findById(issuedGiftId) ?: return
        if (issuedGift.state == IssuedGiftState.REDEEMED || issuedGift.state == IssuedGiftState.REVOKED) return
        val revoked = issuedGift.withState(
            newState = IssuedGiftState.REVOKED
        )
        val saved = issuedGiftRepository.save(revoked)
        publisher.publishEvent(
            GiftRevoked(
                issuedGiftId = saved.id ?: issuedGiftId,
                userId = saved.userId,
                partnerId = saved.partnerId,
                reason = reason,
                occurredAt = Instant.now(),
                correlationId = correlationId
            )
        )
    }

    @Transactional
    suspend fun expireOutstanding(now: Instant = Instant.now()): List<IssuedGift> {
        val expiring = issuedGiftRepository.findExpiringBefore(now).toList()
        if (expiring.isEmpty()) return emptyList()

        val expired = mutableListOf<IssuedGift>()
        expiring.forEach { gift ->
            val updated = gift.withState(IssuedGiftState.EXPIRED)
            val saved = issuedGiftRepository.save(updated)
            expired += saved
            val giftId = saved.id ?: gift.id ?: return@forEach
            publisher.publishEvent(
                GiftExpired(
                    issuedGiftId = giftId,
                    userId = saved.userId,
                    occurredAt = now
                )
            )
        }
        return expired
    }

    private fun validateCampaignWindow(campaign: Campaign) {
        if (campaign.startAt != null && campaign.endAt != null) {
            require(!campaign.endAt.isBefore(campaign.startAt)) { "Campaign endAt must be after startAt" }
        }
        if (campaign.source == CampaignSource.POINTS) {
            require(campaign.price > 0) { "POINTS campaign requires a positive price" }
        } else {
            require(campaign.price >= 0) { "Campaign price cannot be negative" }
        }
        campaign.totalStock?.let { stock ->
            require(stock >= 0) { "Total stock cannot be negative" }
            require(campaign.totalClaimed <= stock) { "Claimed count cannot exceed stock" }
        }
        when (campaign.giftExpiryType) {
            GiftExpiryType.FIXED_TIME -> {
                requireNotNull(campaign.giftExpiryValue) { "giftExpiryValue is required for FIXED_TIME" }
            }
            GiftExpiryType.AFTER_ISSUED -> {
                val duration = campaign.giftExpiryValue
                require(duration != null && duration > 0) { "giftExpiryValue must be positive for AFTER_ISSUED" }
            }
            null -> { /* no-op */ }
        }
    }

    private fun generateGiftCode(prefix: String): String {
        val sanitized = prefix.replace("[^A-Z0-9]".toRegex(), "").uppercase()
        val head = if (sanitized.isBlank()) "GIFT" else sanitized.take(6)
        val suffix = UUID.randomUUID().toString().replace("-", "").take(6).uppercase()
        return "$head$suffix"
    }
}

data class CampaignLifecycleResult(
    val activated: List<Campaign>,
    val ended: List<Campaign>
)
