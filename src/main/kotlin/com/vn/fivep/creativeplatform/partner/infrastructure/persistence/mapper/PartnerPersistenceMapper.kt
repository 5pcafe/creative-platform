package com.vn.fivep.creativeplatform.partner.infrastructure.persistence.mapper

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.vn.fivep.creativeplatform.partner.domain.model.BudgetAllocation
import com.vn.fivep.creativeplatform.partner.domain.model.BudgetAllocationState
import com.vn.fivep.creativeplatform.partner.domain.model.CampaignFundingMode
import com.vn.fivep.creativeplatform.partner.domain.model.Partner
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBillReceipt
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBillState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraft
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraftState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignSync
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignSyncStatus
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignTemplate
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCapability
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCapabilityFlag
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudget
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetRequest
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetRequestState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetTransaction
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetTransactionType
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerGiftTemplate
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerIssueRequest
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerIssueState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerIssueType
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointPolicy
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointPolicyStatus
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransaction
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransactionState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransactionType
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaff
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaffRole
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaffStatus
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStatus
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStore
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStoreStatus
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.BudgetAllocationEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerBillReceiptEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerCampaignDraftEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerCampaignSyncEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerCapabilityEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerIssueRequestEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerBudgetEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerBudgetRequestEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerBudgetTransactionEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerPointPolicyEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerPointTransactionEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerStaffEntity
import com.vn.fivep.creativeplatform.partner.infrastructure.persistence.entity.PartnerStoreEntity
import java.math.BigDecimal
import java.util.UUID

object PartnerPersistenceMapper {
    private val mapper = jacksonObjectMapper().registerModule(JavaTimeModule())
    private val uuidSetType = object : TypeReference<Set<UUID>>() {}
    private val stringSetType = object : TypeReference<Set<String>>() {}
    private val stringListType = object : TypeReference<List<String>>() {}
    private val giftTemplateType = object : TypeReference<PartnerGiftTemplate>() {}
    private val campaignTemplateType = object : TypeReference<PartnerCampaignTemplate>() {}

    private fun <T> read(json: String?, type: TypeReference<T>, default: T): T {
        val payload = json?.takeUnless { it.isBlank() }
            ?: return default
        return mapper.readValue(payload, type)
    }

    fun toEntity(partner: Partner): PartnerEntity =
        PartnerEntity(
            id = partner.id,
            name = partner.name,
            status = partner.status.name,
            contactEmail = partner.contactEmail,
            contactPhone = partner.contactPhone,
            logoUrl = partner.logoUrl,
            industry = partner.industry,
            defaultServiceIdsJson = mapper.writeValueAsString(partner.defaultServiceIds),
            createdAt = partner.createdAt,
            updatedAt = partner.updatedAt
        )

    fun toDomain(entity: PartnerEntity): Partner =
        Partner(
            id = entity.id,
            name = entity.name,
            status = PartnerStatus.valueOf(entity.status),
            contactEmail = entity.contactEmail,
            contactPhone = entity.contactPhone,
            logoUrl = entity.logoUrl,
            industry = entity.industry,
            defaultServiceIds = read(entity.defaultServiceIdsJson, stringListType, emptyList()),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )

    fun toEntity(store: PartnerStore): PartnerStoreEntity =
        PartnerStoreEntity(
            id = store.id,
            partnerId = store.partnerId,
            name = store.name,
            status = store.status.name,
            address = store.address,
            latitude = store.latitude,
            longitude = store.longitude,
            contactName = store.contactName,
            contactPhone = store.contactPhone,
            contactEmail = store.contactEmail,
            openingHours = store.openingHours,
            imagesJson = mapper.writeValueAsString(store.images),
            createdAt = store.createdAt,
            updatedAt = store.updatedAt
        )

    fun toDomain(entity: PartnerStoreEntity): PartnerStore =
        PartnerStore(
            id = entity.id,
            partnerId = entity.partnerId,
            name = entity.name,
            status = PartnerStoreStatus.valueOf(entity.status),
            address = entity.address,
            latitude = entity.latitude,
            longitude = entity.longitude,
            contactName = entity.contactName,
            contactPhone = entity.contactPhone,
            contactEmail = entity.contactEmail,
            openingHours = entity.openingHours,
            images = read(entity.imagesJson, stringListType, emptyList()),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )

    fun toEntity(staff: PartnerStaff): PartnerStaffEntity =
        PartnerStaffEntity(
            id = staff.id,
            partnerId = staff.partnerId,
            username = staff.username,
            fullName = staff.fullName,
            email = staff.email,
            phone = staff.phone,
            passwordHash = staff.passwordHash,
            role = staff.role.name,
            storeIds = mapper.writeValueAsString(staff.storeIds),
            status = staff.status.name,
            capabilities = mapper.writeValueAsString(staff.capabilities.map { it.name }.toSet()),
            createdAt = staff.createdAt,
            updatedAt = staff.updatedAt
        )

    fun toDomain(entity: PartnerStaffEntity): PartnerStaff =
        PartnerStaff(
            id = entity.id,
            partnerId = entity.partnerId,
            username = entity.username,
            fullName = entity.fullName,
            email = entity.email ?: "",
            phone = entity.phone ?: "",
            passwordHash = entity.passwordHash,
            role = PartnerStaffRole.valueOf(entity.role),
            storeIds = read(entity.storeIds, uuidSetType, emptySet()),
            status = PartnerStaffStatus.valueOf(entity.status),
            capabilities = read(entity.capabilities, stringSetType, emptySet())
                .map { PartnerCapabilityFlag.valueOf(it) }
                .toSet(),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )

    fun toEntity(capability: PartnerCapability): PartnerCapabilityEntity =
        PartnerCapabilityEntity(
            id = capability.id,
            partnerId = capability.partnerId,
            storeId = capability.storeId,
            flags = mapper.writeValueAsString(capability.flags.map { it.name }.toSet()),
            effectiveAt = capability.effectiveAt,
            expiresAt = capability.expiresAt,
            createdAt = capability.createdAt,
            updatedAt = capability.updatedAt
        )

    fun toDomain(entity: PartnerCapabilityEntity): PartnerCapability =
        PartnerCapability(
            id = entity.id,
            partnerId = entity.partnerId,
            storeId = entity.storeId,
            flags = read(entity.flags, stringSetType, emptySet())
                .map { PartnerCapabilityFlag.valueOf(it) }
                .toSet(),
            effectiveAt = entity.effectiveAt,
            expiresAt = entity.expiresAt,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )

    fun toEntity(policy: PartnerPointPolicy): PartnerPointPolicyEntity =
        PartnerPointPolicyEntity(
            id = policy.id,
            partnerId = policy.partnerId,
            storeId = policy.storeId,
            minBillAmount = policy.minBillAmount,
            stepAmount = policy.stepAmount,
            pointPerStep = policy.pointPerStep,
            multiplier = policy.multiplier,
            maxPointsPerBill = policy.maxPointsPerBill,
            status = policy.status.name,
            createdAt = policy.createdAt,
            updatedAt = policy.updatedAt
        )

    fun toDomain(entity: PartnerPointPolicyEntity): PartnerPointPolicy =
        PartnerPointPolicy(
            id = entity.id,
            partnerId = entity.partnerId,
            storeId = entity.storeId,
            minBillAmount = entity.minBillAmount,
            stepAmount = entity.stepAmount,
            pointPerStep = entity.pointPerStep,
            multiplier = entity.multiplier,
            maxPointsPerBill = entity.maxPointsPerBill,
            status = PartnerPointPolicyStatus.valueOf(entity.status),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )

    fun toEntity(transaction: PartnerPointTransaction): PartnerPointTransactionEntity =
        PartnerPointTransactionEntity(
            id = transaction.id,
            partnerId = transaction.partnerId,
            storeId = transaction.storeId,
            staffId = transaction.staffId,
            billId = transaction.billId,
            billNumber = transaction.billNumber,
            userId = transaction.userId,
            points = transaction.points,
            amount = transaction.amount,
            type = transaction.type.name,
            state = transaction.state.name,
            walletOperationId = transaction.walletOperationId,
            correlationId = transaction.correlationId,
            createdAt = transaction.createdAt,
            updatedAt = transaction.updatedAt
        )

    fun toDomain(entity: PartnerPointTransactionEntity): PartnerPointTransaction =
        PartnerPointTransaction(
            id = entity.id,
            partnerId = entity.partnerId,
            storeId = entity.storeId,
            staffId = entity.staffId,
            billId = entity.billId,
            billNumber = entity.billNumber,
            userId = entity.userId,
            points = entity.points,
            amount = entity.amount,
            type = PartnerPointTransactionType.valueOf(entity.type),
            state = PartnerPointTransactionState.valueOf(entity.state),
            walletOperationId = entity.walletOperationId,
            correlationId = entity.correlationId,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )

    fun toEntity(bill: PartnerBillReceipt): PartnerBillReceiptEntity =
        PartnerBillReceiptEntity(
            id = bill.id,
            partnerId = bill.partnerId,
            storeId = bill.storeId,
            staffId = bill.staffId,
            userId = bill.userId,
            billNumber = bill.billNumber,
            billDate = bill.billDate,
            amount = bill.amount,
            state = bill.state.name,
            pointTransactionId = bill.pointTransactionId,
            createdAt = bill.createdAt,
            updatedAt = bill.updatedAt
        )

    fun toDomain(entity: PartnerBillReceiptEntity): PartnerBillReceipt =
        PartnerBillReceipt(
            id = entity.id,
            partnerId = entity.partnerId,
            storeId = entity.storeId,
            staffId = entity.staffId,
            userId = entity.userId,
            billNumber = entity.billNumber,
            billDate = entity.billDate,
            amount = entity.amount,
            state = PartnerBillState.valueOf(entity.state),
            pointTransactionId = entity.pointTransactionId,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )

    fun toEntity(draft: PartnerCampaignDraft): PartnerCampaignDraftEntity =
        PartnerCampaignDraftEntity(
            id = draft.id,
            partnerId = draft.partnerId,
            storeIds = mapper.writeValueAsString(draft.storeIds),
            giftTemplate = mapper.writeValueAsString(draft.giftTemplate),
            campaignTemplate = mapper.writeValueAsString(draft.campaignTemplate),
            notes = draft.notes,
            state = draft.state.name,
            fundingMode = draft.fundingMode.name,
            budgetId = draft.budgetId,
            budgetAllocationId = draft.budgetAllocationId,
            budgetAmount = draft.budgetAmount,
            createdBy = draft.createdBy,
            updatedBy = draft.updatedBy,
            createdAt = draft.createdAt,
            updatedAt = draft.updatedAt
        )

    fun toDomain(entity: PartnerCampaignDraftEntity): PartnerCampaignDraft =
        PartnerCampaignDraft(
            id = entity.id,
            partnerId = entity.partnerId,
            storeIds = read(entity.storeIds, uuidSetType, emptySet()),
            giftTemplate = mapper.readValue(entity.giftTemplate, giftTemplateType),
            campaignTemplate = mapper.readValue(entity.campaignTemplate, campaignTemplateType),
            notes = entity.notes,
            state = PartnerCampaignDraftState.valueOf(entity.state),
            fundingMode = CampaignFundingMode.valueOf(entity.fundingMode),
            budgetId = entity.budgetId,
            budgetAllocationId = entity.budgetAllocationId,
            budgetAmount = entity.budgetAmount,
            createdBy = entity.createdBy,
            updatedBy = entity.updatedBy,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )

    fun toEntity(sync: PartnerCampaignSync): PartnerCampaignSyncEntity =
        PartnerCampaignSyncEntity(
            id = sync.id,
            draftId = sync.draftId,
            partnerId = sync.partnerId,
            giftTypeId = sync.giftTypeId,
            campaignId = sync.campaignId,
            fundingMode = sync.fundingMode.name,
            budgetAllocationId = sync.budgetAllocationId,
            status = sync.status.name,
            lastError = sync.lastError,
            settledAt = sync.settledAt,
            createdAt = sync.createdAt,
            updatedAt = sync.updatedAt
        )

    fun toDomain(entity: PartnerCampaignSyncEntity): PartnerCampaignSync =
        PartnerCampaignSync(
            id = entity.id,
            draftId = entity.draftId,
            partnerId = entity.partnerId,
            giftTypeId = entity.giftTypeId,
            campaignId = entity.campaignId,
            fundingMode = CampaignFundingMode.valueOf(entity.fundingMode),
            budgetAllocationId = entity.budgetAllocationId,
            status = PartnerCampaignSyncStatus.valueOf(entity.status),
            lastError = entity.lastError,
            settledAt = entity.settledAt,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )

    fun toEntity(issue: PartnerIssueRequest): PartnerIssueRequestEntity =
        PartnerIssueRequestEntity(
            id = issue.id,
            partnerId = issue.partnerId,
            storeId = issue.storeId,
            staffId = issue.staffId,
            campaignId = issue.campaignId,
            userId = issue.userId,
            billId = issue.billId,
            billAmount = issue.billAmount,
            issueType = issue.type.name,
            state = issue.state.name,
            issuedGiftId = issue.issuedGiftId,
            createdAt = issue.createdAt,
            updatedAt = issue.updatedAt
        )

    fun toDomain(entity: PartnerIssueRequestEntity): PartnerIssueRequest =
        PartnerIssueRequest(
            id = entity.id,
            partnerId = entity.partnerId,
            storeId = entity.storeId,
            staffId = entity.staffId,
            campaignId = entity.campaignId,
            userId = entity.userId,
            billId = entity.billId,
            billAmount = entity.billAmount,
            type = PartnerIssueType.valueOf(entity.issueType),
            state = PartnerIssueState.valueOf(entity.state),
            issuedGiftId = entity.issuedGiftId,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )

    fun toEntity(budget: PartnerBudget): PartnerBudgetEntity =
        PartnerBudgetEntity(
            id = budget.id,
            partnerId = budget.partnerId,
            name = budget.name,
            currency = budget.currency,
            conversionRateToPlatformUnit = budget.conversionRateToPlatformUnit.toDouble(),
            totalAmount = budget.totalAmount,
            reservedAmount = budget.reservedAmount,
            usedAmount = budget.usedAmount,
            tagsJson = mapper.writeValueAsString(budget.tags),
            createdAt = budget.createdAt,
            updatedAt = budget.updatedAt
        )

    fun toDomain(entity: PartnerBudgetEntity): PartnerBudget =
        PartnerBudget(
            id = entity.id,
            partnerId = entity.partnerId,
            name = entity.name,
            currency = entity.currency,
            conversionRateToPlatformUnit = BigDecimal.valueOf(entity.conversionRateToPlatformUnit),
            totalAmount = entity.totalAmount,
            reservedAmount = entity.reservedAmount,
            usedAmount = entity.usedAmount,
            tags = read(entity.tagsJson, stringSetType, emptySet()),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )

    fun toEntity(transaction: PartnerBudgetTransaction): PartnerBudgetTransactionEntity =
        PartnerBudgetTransactionEntity(
            id = transaction.id,
            partnerId = transaction.partnerId,
            budgetId = transaction.budgetId,
            allocationId = transaction.allocationId,
            campaignId = transaction.campaignId,
            budgetRequestId = transaction.budgetRequestId,
            reason = transaction.reason,
            type = transaction.type.name,
            amount = transaction.amount,
            currency = transaction.currency,
            createdAt = transaction.createdAt,
            updatedAt = transaction.updatedAt
        )

    fun toDomain(entity: PartnerBudgetTransactionEntity): PartnerBudgetTransaction =
        PartnerBudgetTransaction(
            id = entity.id,
            partnerId = entity.partnerId,
            budgetId = entity.budgetId,
            allocationId = entity.allocationId,
            campaignId = entity.campaignId,
            budgetRequestId = entity.budgetRequestId,
            reason = entity.reason,
            type = PartnerBudgetTransactionType.valueOf(entity.type),
            amount = entity.amount,
            currency = entity.currency,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )

    fun toEntity(allocation: BudgetAllocation): BudgetAllocationEntity =
        BudgetAllocationEntity(
            id = allocation.id,
            partnerId = allocation.partnerId,
            budgetId = allocation.budgetId,
            campaignDraftId = allocation.campaignDraftId,
            campaignId = allocation.campaignId,
            allocatedAmount = allocation.allocatedAmount,
            consumedAmount = allocation.consumedAmount,
            budgetCurrency = allocation.budgetCurrency,
            conversionRateToPlatformUnit = allocation.conversionRateToPlatformUnit.toDouble(),
            platformTotal = allocation.platformTotal,
            unitPrice = allocation.unitPrice,
            totalStock = allocation.totalStock,
            state = allocation.state.name,
            createdAt = allocation.createdAt,
            updatedAt = allocation.updatedAt
        )

    fun toDomain(entity: BudgetAllocationEntity): BudgetAllocation =
        BudgetAllocation(
            id = entity.id,
            partnerId = entity.partnerId,
            budgetId = entity.budgetId,
            campaignDraftId = entity.campaignDraftId,
            campaignId = entity.campaignId,
            allocatedAmount = entity.allocatedAmount,
            consumedAmount = entity.consumedAmount,
            budgetCurrency = entity.budgetCurrency,
            conversionRateToPlatformUnit = BigDecimal.valueOf(entity.conversionRateToPlatformUnit),
            platformTotal = entity.platformTotal,
            unitPrice = entity.unitPrice,
            totalStock = entity.totalStock,
            state = BudgetAllocationState.valueOf(entity.state),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )

    fun toEntity(request: PartnerBudgetRequest): PartnerBudgetRequestEntity =
        PartnerBudgetRequestEntity(
            id = request.id,
            partnerId = request.partnerId,
            budgetId = request.budgetId,
            budgetName = request.budgetName,
            requestedAmount = request.requestedAmount,
            currency = request.currency,
            purpose = request.purpose,
            rejectionReason = request.rejectionReason,
            state = request.state.name,
            reviewerId = request.reviewerId,
            reviewedAt = request.reviewedAt,
            createdAt = request.createdAt,
            updatedAt = request.updatedAt
        )

    fun toDomain(entity: PartnerBudgetRequestEntity): PartnerBudgetRequest =
        PartnerBudgetRequest(
            id = entity.id,
            partnerId = entity.partnerId,
            budgetId = entity.budgetId,
            budgetName = entity.budgetName,
            requestedAmount = entity.requestedAmount,
            currency = entity.currency,
            purpose = entity.purpose,
            rejectionReason = entity.rejectionReason,
            state = PartnerBudgetRequestState.valueOf(entity.state),
            reviewerId = entity.reviewerId,
            reviewedAt = entity.reviewedAt,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
}
