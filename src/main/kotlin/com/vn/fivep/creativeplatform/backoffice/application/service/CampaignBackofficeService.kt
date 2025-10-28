package com.vn.fivep.creativeplatform.backoffice.application.service

import com.vn.fivep.creativeplatform.backoffice.api.dto.CampaignRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.CampaignResponse
import com.vn.fivep.creativeplatform.backoffice.api.mapper.toCommand
import com.vn.fivep.creativeplatform.backoffice.api.mapper.toResponse
import com.vn.fivep.creativeplatform.rewards.application.service.RewardsService
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class CampaignBackofficeService(
    private val rewardsService: RewardsService
) {

    suspend fun list(page: Int, size: Int): PagedResult<CampaignResponse> =
        rewardsService.listCampaigns(page, size).mapItems { it.toResponse() }

    suspend fun create(request: CampaignRequest): CampaignResponse =
        rewardsService.createCampaign(request.toCommand()).toResponse()

    suspend fun createBatch(requests: List<CampaignRequest>): List<CampaignResponse> =
        requests.map { create(it) }

    suspend fun update(id: UUID, request: CampaignRequest): CampaignResponse =
        rewardsService.updateCampaign(id, request.toCommand()).toResponse()

    suspend fun activate(id: UUID): CampaignResponse =
        rewardsService.activateCampaign(id).toResponse()

    suspend fun end(id: UUID): CampaignResponse =
        rewardsService.endCampaign(id).toResponse()

    private fun <T, R> PagedResult<T>.mapItems(mapper: (T) -> R): PagedResult<R> =
        PagedResult(
            items = items.map(mapper),
            total = total,
            page = page,
            size = size
        )
}
