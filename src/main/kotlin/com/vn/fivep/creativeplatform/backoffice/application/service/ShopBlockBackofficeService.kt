package com.vn.fivep.creativeplatform.backoffice.application.service

import com.vn.fivep.creativeplatform.backoffice.api.dto.CreateShopBlockRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.ShopBlockResponse
import com.vn.fivep.creativeplatform.backoffice.api.dto.UpdateShopBlockOrderRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.UpdateShopBlockRequest
import com.vn.fivep.creativeplatform.backoffice.api.mapper.toCommand
import com.vn.fivep.creativeplatform.backoffice.api.mapper.toResponse
import com.vn.fivep.creativeplatform.shop.application.service.ShopAdminService
import com.vn.fivep.creativeplatform.shop.domain.model.BlockStatus
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class ShopBlockBackofficeService(
    private val shopAdminService: ShopAdminService
) {

    suspend fun listBlocks(page: Int, size: Int): PagedResult<ShopBlockResponse> =
        shopAdminService.listBlocks(page, size).mapItems { it.toResponse() }

    suspend fun createBlock(request: CreateShopBlockRequest): ShopBlockResponse =
        shopAdminService.createBlock(request.toCommand()).toResponse()

    suspend fun reorderBlocks(request: UpdateShopBlockOrderRequest) {
        shopAdminService.reorderBlocks(request.items.toCommand())
    }

    suspend fun updateBlock(blockId: UUID, request: UpdateShopBlockRequest): ShopBlockResponse? =
        shopAdminService.updateBlock(request.toCommand(blockId))?.toResponse()

    suspend fun updateBlockStatus(blockId: UUID, status: BlockStatus): ShopBlockResponse? =
        shopAdminService.updateBlockStatus(blockId, status)?.toResponse()

    private fun <T, R> PagedResult<T>.mapItems(mapper: (T) -> R): PagedResult<R> =
        PagedResult(
            items = items.map(mapper),
            total = total,
            page = page,
            size = size
        )
}
