package com.vn.fivep.creativeplatform.backoffice.application.service

import com.vn.fivep.creativeplatform.backoffice.api.dto.GiftTypeRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.GiftTypeResponse
import com.vn.fivep.creativeplatform.backoffice.api.mapper.toCommand
import com.vn.fivep.creativeplatform.backoffice.api.mapper.toResponse
import com.vn.fivep.creativeplatform.rewards.application.service.RewardsService
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class GiftTypeBackofficeService(
    private val rewardsService: RewardsService
) {

    suspend fun list(page: Int, size: Int): PagedResult<GiftTypeResponse> =
        rewardsService.listGiftTypes(page, size).mapItems { it.toResponse() }

    suspend fun create(request: GiftTypeRequest): GiftTypeResponse =
        rewardsService.createGiftType(request.toCommand()).toResponse()

    suspend fun createBatch(requests: List<GiftTypeRequest>): List<GiftTypeResponse> =
        requests.map { create(it) }

    suspend fun update(id: UUID, request: GiftTypeRequest): GiftTypeResponse =
        rewardsService.updateGiftType(id, request.toCommand()).toResponse()

    private fun <T, R> PagedResult<T>.mapItems(mapper: (T) -> R): PagedResult<R> =
        PagedResult(
            items = items.map(mapper),
            total = total,
            page = page,
            size = size
        )
}
