package com.vn.fivep.creativeplatform.shop.application.service

import com.vn.fivep.creativeplatform.rewards.domain.model.Campaign
import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignStatus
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

    suspend fun resolveItems(block: ShopBlock): List<ShopRewardItem> =
        withContext(Dispatchers.IO) {
            val campaigns = when (block.filterCondition) {
                BlockFilterCondition.CAMPAIGN -> resolveCampaignsByIds(block.condition.campaignIds)
                BlockFilterCondition.SERVICE -> resolveCampaignsByServices(block.condition.serviceIds)
                BlockFilterCondition.PARTNER -> resolveCampaignsByPartner(block.condition.partnerId, block.condition.storeIds)
            }
            if (campaigns.isEmpty()) return@withContext emptyList()

            val giftTypeMap = loadGiftTypesForCampaigns(campaigns)
            campaigns.mapNotNull { campaign ->
                val giftType = giftTypeMap[campaign.giftTypeId] ?: return@mapNotNull null
                ShopRewardItem(campaign, giftType)
            }
        }

    private suspend fun resolveCampaignsByIds(ids: List<UUID>): List<Campaign> {
        if (ids.isEmpty()) return emptyList()
        val campaigns = mutableListOf<Campaign>()
        ids.forEach { id ->
            val campaign = campaignRepository.findById(id)
            if (campaign != null && campaign.isAvailable()) {
                campaigns += campaign
            }
        }
        return campaigns
    }

    private suspend fun resolveCampaignsByServices(serviceIds: List<String>): List<Campaign> {
        if (serviceIds.isEmpty()) return emptyList()
        val targetServices = serviceIds.toSet()
        val matchedGiftTypeIds = collectGiftTypeIdsByServices(targetServices)
        if (matchedGiftTypeIds.isEmpty()) return emptyList()

        val campaigns = fetchCampaignsByGiftTypes(matchedGiftTypeIds)
        return sortCampaigns(campaigns)
    }

    private suspend fun resolveCampaignsByPartner(partnerId: UUID?, storeIds: List<UUID>): List<Campaign> {
        if (partnerId == null) return emptyList()
        val matchedGiftTypeIds = collectGiftTypeIdsByPartner(partnerId, storeIds)
        if (matchedGiftTypeIds.isEmpty()) return emptyList()
        val campaigns = fetchCampaignsByGiftTypes(matchedGiftTypeIds)
        return sortCampaigns(campaigns)
    }

    private suspend fun collectGiftTypeIdsByServices(serviceIds: Set<String>): Set<UUID> {
        val matched = mutableSetOf<UUID>()
        var page = 0
        while (true) {
            val pageResult = giftTypeRepository.list(page, PAGE_SIZE)
            pageResult.items.forEach { giftType ->
                val id = giftType.id ?: return@forEach
                if (giftType.condition.serviceIds.any { it in serviceIds }) {
                    matched += id
                }
            }
            if (pageResult.items.isEmpty() || ((page + 1).toLong() * PAGE_SIZE) >= pageResult.total) break
            page++
        }
        return matched
    }

    private suspend fun collectGiftTypeIdsByPartner(partnerId: UUID, storeIds: List<UUID>): Set<UUID> {
        val matched = mutableSetOf<UUID>()
        val storeFilter = storeIds.toSet()
        var page = 0
        while (true) {
            val pageResult = giftTypeRepository.list(page, PAGE_SIZE)
            pageResult.items.forEach { giftType ->
                val id = giftType.id ?: return@forEach
                val scopes = giftType.condition.partners
                if (scopes.any { scope ->
                        scope.partnerId == partnerId && (storeFilter.isEmpty() ||
                            scope.storeIds.isEmpty() ||
                            scope.storeIds.any { it in storeFilter })
                    }
                ) {
                    matched += id
                }
            }
            if (pageResult.items.isEmpty() || ((page + 1).toLong() * PAGE_SIZE) >= pageResult.total) break
            page++
        }
        return matched
    }

    private suspend fun fetchCampaignsByGiftTypes(giftTypeIds: Set<UUID>): List<Campaign> {
        if (giftTypeIds.isEmpty()) return emptyList()
        val campaigns = mutableListOf<Campaign>()
        var page = 0
        while (true) {
            val pageResult = campaignRepository.list(page, PAGE_SIZE)
            pageResult.items.filter {
                giftTypeIds.contains(it.giftTypeId) && it.isAvailable()
            }.let { campaigns.addAll(it) }
            if (pageResult.items.isEmpty() || ((page + 1).toLong() * PAGE_SIZE) >= pageResult.total) break
            page++
        }
        return campaigns
    }

    private fun sortCampaigns(campaigns: List<Campaign>): List<Campaign> =
        campaigns.sortedWith(
            compareByDescending<Campaign> { it.startAt ?: Instant.EPOCH }
                .thenBy { it.name }
        )

    private suspend fun loadGiftTypesForCampaigns(campaigns: List<Campaign>): Map<UUID, GiftType> {
        val ids = campaigns.map { it.giftTypeId }.toSet()
        val map = mutableMapOf<UUID, GiftType>()
        ids.forEach { id ->
            giftTypeRepository.findById(id)?.let { map[id] = it }
        }
        return map
    }

    private fun Campaign.isAvailable(): Boolean =
        status == CampaignStatus.ACTIVE && canIssueMore()

    companion object {
        private const val PAGE_SIZE = 100
    }
}

data class ShopRewardItem(
    val campaign: Campaign,
    val giftType: GiftType
)
