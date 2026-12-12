package com.vn.fivep.creativeplatform.backoffice.api.rest.partner

import com.vn.fivep.creativeplatform.partner.api.dto.PartnerPointTransactionResponse
import com.vn.fivep.creativeplatform.partner.api.dto.toResponse
import com.vn.fivep.creativeplatform.partner.api.rest.mapItems
import com.vn.fivep.creativeplatform.partner.application.service.PartnerReportingService
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransactionState
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/backoffice/v1/partner-point-transactions")
class PartnerPointTransactionBackofficeController(
    private val partnerReportingService: PartnerReportingService
) {

    @GetMapping
    suspend fun listPointTransactions(
        @RequestParam(required = false) partnerId: UUID?,
        @RequestParam(required = false) storeId: UUID?,
        @RequestParam(required = false) state: PartnerPointTransactionState?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PagedResult<PartnerPointTransactionResponse> =
        partnerReportingService.searchPointTransactions(partnerId, storeId, state, page, size)
            .mapItems { it.toResponse() }
}
