package com.vn.fivep.creativeplatform.backoffice.application.service

import com.vn.fivep.creativeplatform.backoffice.api.dto.CreateShopBlockRequest
import com.vn.fivep.creativeplatform.backoffice.api.dto.ShopBlockResponse
import com.vn.fivep.creativeplatform.backoffice.api.dto.UpdateShopBlockOrderRequest
import com.vn.fivep.creativeplatform.backoffice.api.mapper.toCommand
import com.vn.fivep.creativeplatform.backoffice.api.mapper.toResponse
import com.vn.fivep.creativeplatform.shop.application.service.ShopAdminService
import org.springframework.stereotype.Service

@Service
class ShopBlockBackofficeService(
    private val shopAdminService: ShopAdminService
) {

    suspend fun createBlock(request: CreateShopBlockRequest): ShopBlockResponse =
        shopAdminService.createBlock(request.toCommand()).toResponse()

    suspend fun reorderBlocks(request: UpdateShopBlockOrderRequest) {
        shopAdminService.reorderBlocks(request.items.toCommand())
    }
}
