package com.vn.fivep.creativeplatform.backoffice.application.service

import com.vn.fivep.creativeplatform.backoffice.api.dto.IssuedGiftBackofficeResponse
import com.vn.fivep.creativeplatform.backoffice.api.dto.RedeemIssuedGiftByCodeRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.RedeemIssuedGiftByCodeResponse
import com.vn.fivep.creativeplatform.backoffice.api.mapper.toBackofficeResponse
import com.vn.fivep.creativeplatform.backoffice.api.mapper.toCommand
import com.vn.fivep.creativeplatform.rewards.application.service.RewardsService
import com.vn.fivep.creativeplatform.rewards.domain.repository.IssuedGiftRepository
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class IssuedGiftBackofficeService(
    private val issuedGiftRepository: IssuedGiftRepository,
    private val rewardsService: RewardsService
) {

    suspend fun list(
        userId: String?,
        issuedGiftId: UUID?,
        code: String?,
        partnerId: UUID?,
        storeId: UUID?,
        page: Int,
        size: Int
    ): PagedResult<IssuedGiftBackofficeResponse> =
        issuedGiftRepository.search(userId, issuedGiftId, code, partnerId, storeId, page, size)
            .mapItems { it.toBackofficeResponse() }

    suspend fun redeemByCode(request: RedeemIssuedGiftByCodeRequest): RedeemIssuedGiftByCodeResponse {
        val (issuedGift, redemption) = rewardsService.redeemGiftByCode(request.toCommand())
        return RedeemIssuedGiftByCodeResponse(
            issuedGift = issuedGift.toBackofficeResponse(),
            redemption = redemption.toBackofficeResponse()
        )
    }

    private fun <T, R> PagedResult<T>.mapItems(mapper: (T) -> R): PagedResult<R> =
        PagedResult(
            items = items.map(mapper),
            total = total,
            page = page,
            size = size
        )
}
