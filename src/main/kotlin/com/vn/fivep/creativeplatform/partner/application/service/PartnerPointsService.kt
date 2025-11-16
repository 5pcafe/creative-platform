package com.vn.fivep.creativeplatform.partner.application.service

import com.vn.fivep.creativeplatform.membership.application.service.WalletFacade
import com.vn.fivep.creativeplatform.membership.application.service.WalletOperationCommand
import com.vn.fivep.creativeplatform.partner.domain.event.PartnerBillRecorded
import com.vn.fivep.creativeplatform.partner.domain.event.PartnerBillReversed
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBillReceipt
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBillState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransaction
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransactionState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransactionType
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerBillReceiptRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerPointTransactionRepository
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
class PartnerPointsService(
    private val partnerPointPolicyService: PartnerPointPolicyService,
    private val partnerPointTransactionRepository: PartnerPointTransactionRepository,
    private val partnerBillReceiptRepository: PartnerBillReceiptRepository,
    private val walletFacade: WalletFacade,
    private val publisher: ApplicationEventPublisher
) {

    private val logger = LoggerFactory.getLogger(PartnerPointsService::class.java)

    @Transactional
    suspend fun processBill(command: BillIngestionCommand): PartnerPointTransaction? {
        val duplicate = partnerBillReceiptRepository.findByBillNumber(command.partnerId, command.storeId, command.billNumber)
        if (duplicate != null) {
            duplicate.pointTransactionId?.let { return partnerPointTransactionRepository.findById(it) }
            return null
        }

        val (policy, calculatedPoints) = partnerPointPolicyService.evaluatePoints(command.partnerId, command.storeId, command.amount)
        val receipt = PartnerBillReceipt(
            partnerId = command.partnerId,
            storeId = command.storeId,
            staffId = command.staffId,
            userId = command.userId,
            billNumber = command.billNumber,
            billDate = command.billDate,
            amount = command.amount,
            state = PartnerBillState.PENDING
        )
        var savedReceipt = partnerBillReceiptRepository.save(receipt)

        if (policy == null || calculatedPoints <= 0) {
            savedReceipt = partnerBillReceiptRepository.save(savedReceipt.copy(state = PartnerBillState.COMPLETED))
            publisher.publishEvent(
                PartnerBillRecorded(
                    partnerId = command.partnerId,
                    storeId = command.storeId,
                    billId = savedReceipt.id ?: error("Bill missing id"),
                    userId = command.userId,
                    amount = command.amount
                )
            )
            return null
        }

        var transaction = PartnerPointTransaction(
            partnerId = command.partnerId,
            storeId = command.storeId,
            staffId = command.staffId,
            billId = savedReceipt.id,
            billNumber = command.billNumber,
            userId = command.userId,
            points = calculatedPoints,
            amount = command.amount,
            type = PartnerPointTransactionType.EARN,
            state = PartnerPointTransactionState.PENDING
        )
        transaction = partnerPointTransactionRepository.save(transaction)
        val transactionId = transaction.id ?: error("Transaction missing id")
        savedReceipt = partnerBillReceiptRepository.save(savedReceipt.copy(pointTransactionId = transactionId))

        val walletCommand = WalletOperationCommand(
            userId = command.userId,
            points = calculatedPoints,
            reason = "PARTNER_EARN_${command.partnerId}",
            correlationId = transactionId
        )

        return try {
            walletFacade.earn(walletCommand)
            transaction = partnerPointTransactionRepository.save(transaction.markCompleted(transactionId))
            savedReceipt = partnerBillReceiptRepository.save(savedReceipt.markCompleted(transactionId))
            publisher.publishEvent(
                PartnerBillRecorded(
                    partnerId = command.partnerId,
                    storeId = command.storeId,
                    billId = savedReceipt.id ?: transaction.billId ?: error("Bill missing id"),
                    userId = command.userId,
                    amount = command.amount
                )
            )
            transaction
        } catch (ex: Exception) {
            logger.error("Failed to grant points for bill {}", command.billNumber, ex)
            partnerPointTransactionRepository.save(transaction.markFailed())
            partnerBillReceiptRepository.save(savedReceipt.markFailed())
            throw ex
        }
    }

    @Transactional
    suspend fun refundBill(billId: UUID, reason: String): PartnerPointTransaction {
        val bill = partnerBillReceiptRepository.findById(billId) ?: error("Bill not found")
        val transactionId = bill.pointTransactionId ?: error("Bill has no point transaction")
        var transaction = partnerPointTransactionRepository.findById(transactionId) ?: error("Transaction not found")
        if (transaction.state != PartnerPointTransactionState.COMPLETED) {
            error("Transaction not completed")
        }
        val correlation = UUID.randomUUID()
        walletFacade.refund(
            WalletOperationCommand(
                userId = transaction.userId,
                points = transaction.points,
                reason = "PARTNER_REFUND_${bill.partnerId}",
                correlationId = correlation
            )
        )
        transaction = partnerPointTransactionRepository.save(transaction.markReversed())
        partnerBillReceiptRepository.save(bill.markReversed())
        publisher.publishEvent(
            PartnerBillReversed(
                partnerId = bill.partnerId,
                storeId = bill.storeId,
                billId = bill.id ?: billId,
                reason = reason
            )
        )
        return transaction
    }
}
