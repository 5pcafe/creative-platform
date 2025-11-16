package com.vn.fivep.creativeplatform.partner.application.service

import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointPolicy
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointPolicyStatus
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerPointPolicyRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class PartnerPointPolicyService(
    private val partnerPointPolicyRepository: PartnerPointPolicyRepository
) {

    suspend fun upsert(command: PointPolicyCommand): PartnerPointPolicy {
        val policy = PartnerPointPolicy(
            partnerId = command.partnerId,
            storeId = command.storeId,
            minBillAmount = command.minBillAmount,
            stepAmount = command.stepAmount,
            pointPerStep = command.pointPerStep,
            multiplier = command.multiplier,
            maxPointsPerBill = command.maxPointsPerBill,
            status = PartnerPointPolicyStatus.ACTIVE
        )
        return partnerPointPolicyRepository.save(policy)
    }

    suspend fun findActive(partnerId: UUID, storeId: UUID?): PartnerPointPolicy? =
        partnerPointPolicyRepository.findActivePolicy(partnerId, storeId)

    suspend fun list(partnerId: UUID): List<PartnerPointPolicy> =
        partnerPointPolicyRepository.findByPartner(partnerId)

    suspend fun evaluatePoints(partnerId: UUID, storeId: UUID?, amount: Long): Pair<PartnerPointPolicy?, Long> {
        val policy = findActive(partnerId, storeId) ?: return null to 0
        val points = policy.calculatePoints(amount)
        return policy to points
    }
}
