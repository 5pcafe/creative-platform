package com.vn.fivep.creativeplatform.rewards.application.service

import com.vn.fivep.creativeplatform.membership.application.service.WalletFacade
import com.vn.fivep.creativeplatform.membership.application.service.WalletOperationCommand
import com.vn.fivep.creativeplatform.rewards.domain.event.GiftIssued
import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignSource
import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGift
import com.vn.fivep.creativeplatform.rewards.domain.model.IssuedGiftState
import com.vn.fivep.creativeplatform.rewards.domain.repository.CampaignRepository
import com.vn.fivep.creativeplatform.rewards.domain.repository.GiftTypeRepository
import com.vn.fivep.creativeplatform.rewards.domain.repository.IssuedGiftRepository
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
class IssueByPointsSagaService(
    private val campaignRepository: CampaignRepository,
    private val giftTypeRepository: GiftTypeRepository,
    private val issuedGiftRepository: IssuedGiftRepository,
    private val walletFacade: WalletFacade,
    private val publisher: ApplicationEventPublisher
) {

    private val logger = LoggerFactory.getLogger(IssueByPointsSagaService::class.java)

    @Transactional
    suspend fun issueByPoints(command: IssueByPointsCommand): IssuedGift {
        val now = Instant.now()
        val campaign = campaignRepository.findById(command.campaignId) ?: error("Campaign not found")
        require(campaign.source == CampaignSource.POINTS) { "Campaign does not support POINTS issuance" }
        require(campaign.isActive(now)) { "Campaign is not active" }
        require(campaign.canIssueMore()) { "Campaign out of stock" }

        val pointCost = campaign.price
        require(pointCost > 0) { "Campaign missing positive price" }

        campaign.perUserLimit?.let { limit ->
            val issuedCount = issuedGiftRepository.countIssued(command.userId, command.campaignId)
            require(issuedCount < limit) { "User already reached issuance limit" }
        }

        val giftType = giftTypeRepository.findById(campaign.giftTypeId)
            ?: error("Gift type for campaign not found")

        val correlationId = UUID.randomUUID()
        val walletCommand = WalletOperationCommand(
            userId = command.userId,
            points = pointCost,
            reason = "CAMPAIGN_SPEND_${campaign.id}",
            correlationId = correlationId
        )

        walletFacade.authorizeSpend(walletCommand)

        return try {
            val issuedGift = IssuedGift(
                id = null,
                userId = command.userId,
                campaignId = campaign.id ?: command.campaignId,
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
                partnerId = command.partnerId,
                storeId = command.storeId,
                staffId = command.staffId,
                billId = command.billId,
                billAmount = command.billAmount,
                conditionSnapshot = giftType.condition
            )
            val saved = issuedGiftRepository.save(issuedGift)

            campaignRepository.save(campaign.incrementClaimed())

            walletFacade.commitSpend(walletCommand)
            publisher.publishEvent(
                GiftIssued(
                    issuedGiftId = saved.id ?: error("Issued gift missing id after save"),
                    userId = saved.userId,
                    campaignId = saved.campaignId,
                    giftTypeId = saved.giftTypeId,
                    partnerId = saved.partnerId,
                    storeId = saved.storeId,
                    staffId = saved.staffId,
                    billId = saved.billId,
                    billAmount = saved.billAmount,
                    state = saved.state,
                    occurredAt = now,
                    correlationId = correlationId
                )
            )
            saved
        } catch (ex: Exception) {
            logger.warn("Issuing gift failed for campaign {} and user {}, refunding points", campaign.id, command.userId, ex)
            walletFacade.refund(
                walletCommand.copy(reason = "CAMPAIGN_ROLLBACK_${campaign.id}")
            )
            throw ex
        }
    }

    private fun generateGiftCode(prefix: String): String {
        val sanitized = prefix.replace("[^A-Z0-9]".toRegex(), "").uppercase()
        val head = if (sanitized.isBlank()) "GIFT" else sanitized.take(6)
        val suffix = UUID.randomUUID().toString().replace("-", "").take(6).uppercase()
        return "$head$suffix"
    }
}
