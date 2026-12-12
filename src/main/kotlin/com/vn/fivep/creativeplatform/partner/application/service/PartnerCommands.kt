package com.vn.fivep.creativeplatform.partner.application.service

import com.vn.fivep.creativeplatform.partner.domain.model.CampaignFundingMode
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCapabilityFlag
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignTemplate
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerGiftTemplate
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaffRole
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStatus
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class CreatePartnerCommand(
    val name: String,
    val contactEmail: String? = null,
    val contactPhone: String? = null,
    val logoUrl: String? = null,
    val industry: String? = null,
    val defaultServiceIds: List<String> = emptyList()
)

data class UpdatePartnerCommand(
    val name: String,
    val status: PartnerStatus,
    val contactEmail: String? = null,
    val contactPhone: String? = null,
    val logoUrl: String? = null,
    val industry: String? = null,
    val defaultServiceIds: List<String> = emptyList()
)

data class UpsertStoreCommand(
    val partnerId: UUID,
    val name: String,
    val address: String?,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val contactName: String? = null,
    val contactPhone: String? = null,
    val contactEmail: String? = null,
    val openingHours: String? = null,
    val images: List<String> = emptyList()
)

data class CreateStaffCommand(
    val partnerId: UUID,
    val rawPassword: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: PartnerStaffRole,
    val storeIds: Set<UUID>,
    val capabilities: Set<PartnerCapabilityFlag> = emptySet()
)

data class UpdateStaffCommand(
    val fullName: String,
    val email: String,
    val phone: String,
    val role: PartnerStaffRole,
    val storeIds: Set<UUID>,
    val capabilities: Set<PartnerCapabilityFlag>
)

data class PointPolicyCommand(
    val partnerId: UUID,
    val storeId: UUID?,
    val minBillAmount: Long,
    val stepAmount: Long,
    val pointPerStep: Long,
    val multiplier: Double,
    val maxPointsPerBill: Long?
)

data class CampaignDraftCommand(
    val partnerId: UUID,
    val storeIds: Set<UUID>,
    val giftTemplate: PartnerGiftTemplate,
    val campaignTemplate: PartnerCampaignTemplate,
    val notes: String?,
    val fundingMode: CampaignFundingMode,
    val budgetId: UUID? = null,
    val budgetAmount: Long? = null
)

data class BillIngestionCommand(
    val partnerId: UUID,
    val storeId: UUID,
    val staffId: UUID?,
    val billNumber: String,
    val billDate: Instant,
    val amount: Long,
    val userId: String
)

data class IssueGiftCommand(
    val partnerId: UUID,
    val storeId: UUID?,
    val staffId: UUID?,
    val campaignId: UUID,
    val userId: String,
    val billId: UUID?,
    val billAmount: Long?,
    val issueByPoints: Boolean
)

data class CreateBudgetRequestCommand(
    val partnerId: UUID,
    val budgetId: UUID?,
    val budgetName: String?,
    val requestedAmount: Long,
    val currency: String,
    val purpose: String?
)

data class ApproveBudgetRequestCommand(
    val requestId: UUID,
    val reviewerId: UUID,
    val budgetName: String? = null,
    val conversionRateToPlatformUnit: BigDecimal? = null,
    val tags: Set<String> = emptySet()
)

data class RejectBudgetRequestCommand(
    val requestId: UUID,
    val reviewerId: UUID,
    val reason: String?
)

data class CreatePartnerBudgetCommand(
    val partnerId: UUID,
    val name: String,
    val currency: String = "VND",
    val conversionRateToPlatformUnit: BigDecimal = BigDecimal("0.001"),
    val initialAmount: Long,
    val tags: Set<String> = emptySet(),
    val budgetRequestId: UUID? = null
)

data class TopUpPartnerBudgetCommand(
    val budgetId: UUID,
    val amount: Long,
    val budgetRequestId: UUID? = null,
    val reason: String? = null
)
