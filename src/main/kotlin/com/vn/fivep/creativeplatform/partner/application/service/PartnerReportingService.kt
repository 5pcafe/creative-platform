package com.vn.fivep.creativeplatform.partner.application.service

import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransaction
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransactionState
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerPointTransactionRepository
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class PartnerReportingService(
    private val partnerPointTransactionRepository: PartnerPointTransactionRepository
) {
    suspend fun searchPointTransactions(
        partnerId: UUID?,
        storeId: UUID?,
        state: PartnerPointTransactionState?,
        page: Int,
        size: Int
    ): PagedResult<PartnerPointTransaction> =
        partnerPointTransactionRepository.search(partnerId, storeId, state, page, size)
}
