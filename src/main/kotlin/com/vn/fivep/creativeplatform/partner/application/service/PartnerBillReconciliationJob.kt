package com.vn.fivep.creativeplatform.partner.application.service

import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBillState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransactionState
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerBillReceiptRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerPointTransactionRepository
import jakarta.annotation.PreDestroy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.Instant

@Component
class PartnerBillReconciliationJob(
    private val partnerPointTransactionRepository: PartnerPointTransactionRepository,
    private val partnerBillReceiptRepository: PartnerBillReceiptRepository
) {

    private val logger = LoggerFactory.getLogger(PartnerBillReconciliationJob::class.java)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Scheduled(fixedDelay = 300_000)
    fun reconcilePending() {
        val threshold = Instant.now().minusSeconds(300)
        scope.launch {
            partnerPointTransactionRepository.findPendingBefore(threshold).collect { tx ->
                logger.warn("Marking transaction {} as failed due to timeout", tx.id)
                partnerPointTransactionRepository.save(tx.copy(state = PartnerPointTransactionState.FAILED))
                tx.billId?.let { billId ->
                    partnerBillReceiptRepository.findById(billId)?.let { bill ->
                        if (bill.state == PartnerBillState.PENDING) {
                            partnerBillReceiptRepository.save(bill.markFailed())
                        }
                    }
                }
            }
        }
    }

    @PreDestroy
    fun shutdown() {
        scope.cancel()
    }
}
