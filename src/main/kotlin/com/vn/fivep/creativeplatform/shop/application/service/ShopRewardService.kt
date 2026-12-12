package com.vn.fivep.creativeplatform.shop.application.service

import com.vn.fivep.creativeplatform.rewards.domain.model.Campaign
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftType
import com.vn.fivep.creativeplatform.rewards.domain.repository.CampaignRepository
import com.vn.fivep.creativeplatform.rewards.domain.repository.GiftTypeRepository
import com.vn.fivep.creativeplatform.shop.domain.model.BlockFilterCondition
import com.vn.fivep.creativeplatform.shop.domain.model.ShopBlock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

@Service
class ShopRewardService(
    private val campaignRepository: CampaignRepository,
    private val giftTypeRepository: GiftTypeRepository
) {

    suspend fun loadActiveRewards(): List<ShopRewardItem> =
        withContext(Dispatchers.IO) {
            val campaigns = fetchAllAvailableCampaigns()
            if (campaigns.isEmpty()) return@withContext emptyList()
            val giftTypeMap = loadGiftTypesForCampaigns(campaigns)
            campaigns.mapNotNull { campaign ->
                val giftType = giftTypeMap[campaign.giftTypeId] ?: return@mapNotNull null
                ShopRewardItem(campaign, giftType)
            }
        }

    fun filterItemsByBlock(block: ShopBlock, rewards: List<ShopRewardItem>): List<ShopRewardItem> =
        when (block.filterCondition) {
            BlockFilterCondition.CAMPAIGN -> filterByCampaign(block, rewards)
            BlockFilterCondition.SERVICE -> filterByService(block, rewards)
            BlockFilterCondition.PARTNER -> filterByPartner(block, rewards)
        }

    private fun sortRewardsByCampaign(items: List<ShopRewardItem>): List<ShopRewardItem> =
        items.sortedWith { left, right ->
            CAMPAIGN_COMPARATOR.compare(left.campaign, right.campaign)
        }

    private fun filterByCampaign(block: ShopBlock, rewards: List<ShopRewardItem>): List<ShopRewardItem> {
        val campaignIds = block.condition.campaignIds
        if (campaignIds.isEmpty()) return emptyList()
        val rewardMap = rewards
            .mapNotNull { item -> item.campaign.id?.let { id -> id to item } }
            .toMap()
        return campaignIds.mapNotNull { rewardMap[it] }
    }

    private fun filterByService(block: ShopBlock, rewards: List<ShopRewardItem>): List<ShopRewardItem> {
        val serviceIds = block.condition.serviceIds
        if (serviceIds.isEmpty()) return emptyList()
        val serviceFilter = serviceIds.toSet()
        val filtered = rewards.filter { item ->
            item.giftType.condition.serviceIds.any { it in serviceFilter }
        }
        return sortRewardsByCampaign(filtered)
    }

    private fun filterByPartner(block: ShopBlock, rewards: List<ShopRewardItem>): List<ShopRewardItem> {
        val partnerId = block.condition.partnerId ?: return emptyList()
        val storeFilter = block.condition.storeIds.toSet()
        val filtered = rewards.filter { item ->
            item.giftType.condition.partners.any { scope ->
                scope.partnerId == partnerId &&
                    (storeFilter.isEmpty() ||
                        scope.storeIds.isEmpty() ||
                        scope.storeIds.any { it in storeFilter })
            }
        }
        return sortRewardsByCampaign(filtered)
    }

    private suspend fun fetchAllAvailableCampaigns(): List<Campaign> =
        campaignRepository.findAllActive(Instant.now())
            .filter { it.canIssueMore() }

    private suspend fun loadGiftTypesForCampaigns(campaigns: List<Campaign>): Map<UUID, GiftType> {
        val ids = campaigns.map { it.giftTypeId }.toSet()
        if (ids.isEmpty()) return emptyMap()
        return giftTypeRepository.findAllByIds(ids)
            .mapNotNull { giftType -> giftType.id?.let { id -> id to giftType } }
            .toMap()
    }

    companion object {
        private val CAMPAIGN_COMPARATOR =
            compareByDescending<Campaign> { it.startAt ?: Instant.EPOCH }
                .thenBy { it.name }
    }
}

data class ShopRewardItem(
    val campaign: Campaign,
    val giftType: GiftType
)
