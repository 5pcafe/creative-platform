package com.vn.fivep.creativeplatform.partner.api.dto

import com.vn.fivep.creativeplatform.partner.application.service.PartnerDailyRevenue
import com.vn.fivep.creativeplatform.partner.application.service.PartnerMetrics
import com.vn.fivep.creativeplatform.partner.domain.model.BudgetAllocation
import com.vn.fivep.creativeplatform.partner.domain.model.BudgetAllocationState
import com.vn.fivep.creativeplatform.partner.domain.model.CampaignFundingMode
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudget
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetRequest
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetRequestState
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetTransaction
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerBudgetTransactionType
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignDraft
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerCampaignTemplate
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerGiftTemplate
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointTransaction
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaffRole
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStatus
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStoreStatus
import com.vn.fivep.creativeplatform.rewards.domain.model.Campaign
import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignSource
import com.vn.fivep.creativeplatform.rewards.domain.model.CampaignStatus
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftCondition
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftExpiryType
import com.vn.fivep.creativeplatform.rewards.domain.model.GiftKind
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

data class PartnerRequest(
    val name: String,
    val contactEmail: String? = null,
    val contactPhone: String? = null,
    val logoUrl: String? = null,
    val industry: String? = null,
    val defaultServiceIds: List<String> = emptyList()
)

data class PartnerUpdateRequest(
    val name: String,
    val status: PartnerStatus,
    val contactEmail: String? = null,
    val contactPhone: String? = null,
    val logoUrl: String? = null,
    val industry: String? = null,
    val defaultServiceIds: List<String> = emptyList()
)

data class PartnerResponse(
    val id: UUID?,
    val name: String,
    val status: PartnerStatus,
    val contactEmail: String?,
    val contactPhone: String?,
    val logoUrl: String?,
    val industry: String?,
    val defaultServiceIds: List<String>
)

data class PartnerStoreRequest(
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

data class PartnerStoreResponse(
    val id: UUID?,
    val name: String,
    val status: PartnerStoreStatus,
    val address: String?,
    val latitude: Double?,
    val longitude: Double?,
    val contactName: String?,
    val contactPhone: String?,
    val contactEmail: String?,
    val openingHours: String?,
    val images: List<String>
)

data class PartnerStaffRequest(
    val password: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: PartnerStaffRole,
    val storeIds: Set<UUID> = emptySet()
)

data class PartnerStaffUpdateRequest(
    val fullName: String,
    val email: String,
    val phone: String,
    val role: PartnerStaffRole,
    val storeIds: Set<UUID>
)

data class PartnerStoreStatusRequest(
    val status: PartnerStoreStatus
)

data class PartnerStaffResponse(
    val id: UUID?,
    val username: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: PartnerStaffRole,
    val storeIds: Set<UUID>
)

data class PointPolicyRequest(
    val storeId: UUID?,
    val minBillAmount: Long,
    val stepAmount: Long,
    val pointPerStep: Long,
    val multiplier: Double,
    val maxPointsPerBill: Long?
)

data class PointPolicyResponse(
    val id: UUID?,
    val storeId: UUID?,
    val minBillAmount: Long,
    val stepAmount: Long,
    val pointPerStep: Long,
    val multiplier: Double,
    val maxPointsPerBill: Long?
)

data class CampaignDraftRequest(
    val storeIds: Set<UUID>,
    val gift: GiftTemplateDto,
    val campaign: CampaignTemplateDto,
    val notes: String?,
    val fundingMode: CampaignFundingMode = CampaignFundingMode.PLATFORM_POINTS,
    val budgetId: UUID? = null,
    val budgetAmount: Long? = null
)

data class CreateBudgetRequestDto(
    val budgetId: UUID?,
    val budgetName: String?,
    val requestedAmount: Long,
    val currency: String,
    val purpose: String?
)

data class PartnerBudgetRequestResponse(
    val id: UUID?,
    val partnerId: UUID,
    val budgetId: UUID?,
    val budgetName: String?,
    val requestedAmount: Long,
    val currency: String,
    val purpose: String?,
    val rejectionReason: String?,
    val state: PartnerBudgetRequestState,
    val reviewerId: UUID?,
    val reviewedAt: Instant?,
    val createdAt: Instant?
)

data class PartnerBudgetResponse(
    val id: UUID?,
    val partnerId: UUID,
    val name: String,
    val currency: String,
    val conversionRateToPlatformUnit: BigDecimal,
    val totalAmount: Long,
    val reservedAmount: Long,
    val usedAmount: Long,
    val availableAmount: Long,
    val tags: Set<String>
)

data class CreatePartnerBudgetRequest(
    val partnerId: UUID,
    val name: String,
    val currency: String,
    val conversionRateToPlatformUnit: BigDecimal,
    val initialAmount: Long,
    val tags: Set<String> = emptySet()
)

data class TopUpBudgetRequest(
    val amount: Long,
    val reason: String? = null
)

data class ApproveBudgetRequestDto(
    val budgetName: String?,
    val conversionRateToPlatformUnit: BigDecimal?,
    val tags: Set<String> = emptySet()
)

data class RejectBudgetRequestDto(
    val reason: String?
)

data class BudgetAllocationResponse(
    val id: UUID?,
    val partnerId: UUID,
    val budgetId: UUID,
    val campaignDraftId: UUID,
    val campaignId: UUID?,
    val allocatedAmount: Long,
    val consumedAmount: Long,
    val budgetCurrency: String,
    val conversionRateToPlatformUnit: BigDecimal,
    val platformTotal: Long,
    val unitPrice: Long,
    val totalStock: Long,
    val state: BudgetAllocationState,
    val createdAt: Instant?,
    val updatedAt: Instant?
)

data class PartnerBudgetTransactionResponse(
    val id: UUID?,
    val partnerId: UUID,
    val budgetId: UUID,
    val allocationId: UUID?,
    val campaignId: UUID?,
    val budgetRequestId: UUID?,
    val reason: String?,
    val type: PartnerBudgetTransactionType,
    val amount: Long,
    val currency: String,
    val createdAt: Instant?,
    val updatedAt: Instant?
)

data class GiftTemplateDto(
    val name: String,
    val description: String?,
    val code: String,
    val kind: GiftKind,
    val image: String?,
    val condition: GiftCondition,
    val discountMaxAmount: Long? = null,
    val discountPercent: Int? = null,
    val minBillAmount: Long? = null,
    val userGuide: String? = null
)

data class CampaignTemplateDto(
    val name: String,
    val source: CampaignSource,
    val startAt: Instant?,
    val endAt: Instant?,
    val perUserLimit: Int?,
    val status: CampaignStatus,
    val totalStock: Long?,
    val price: Long,
    val giftExpiryType: GiftExpiryType? = null,
    val giftExpiryValue: Long? = null
)

data class CampaignDraftResponse(
    val id: UUID?,
    val partnerId: UUID,
    val state: String,
    val storeIds: Set<UUID>,
    val startAt: Instant?,
    val endAt: Instant?,
    val campaignName: String,
    val giftName: String,
    val fundingMode: CampaignFundingMode,
    val budgetId: UUID?,
    val budgetAmount: Long?,
    val price: Long,
    val totalStock: Long?
)

data class CampaignDraftDetailResponse(
    val id: UUID?,
    val partnerId: UUID,
    val state: String,
    val storeIds: Set<UUID>,
    val gift: GiftTemplateDto,
    val campaign: CampaignTemplateDto,
    val notes: String?,
    val fundingMode: CampaignFundingMode,
    val budgetId: UUID?,
    val budgetAllocationId: UUID?,
    val budgetAmount: Long?,
    val createdBy: UUID,
    val updatedBy: UUID,
    val createdAt: Instant?,
    val updatedAt: Instant?
)

data class PartnerCampaignResponse(
    val id: UUID,
    val partnerId: UUID?,
    val name: String,
    val status: CampaignStatus,
    val startAt: Instant?,
    val endAt: Instant?,
    val perUserLimit: Int?,
    val totalStock: Long?,
    val totalClaimed: Long,
    val price: Long,
    val updatedAt: Instant?
)

data class PartnerCampaignDetailResponse(
    val id: UUID,
    val partnerId: UUID?,
    val giftTypeId: UUID,
    val name: String,
    val source: CampaignSource,
    val status: CampaignStatus,
    val startAt: Instant?,
    val endAt: Instant?,
    val perUserLimit: Int?,
    val totalStock: Long?,
    val totalClaimed: Long,
    val price: Long,
    val giftExpiryType: GiftExpiryType?,
    val giftExpiryValue: Long?,
    val createdAt: Instant?,
    val updatedAt: Instant?
)

fun PartnerCampaignDraft.toResponse(): CampaignDraftResponse =
    CampaignDraftResponse(
        id = id,
        partnerId = partnerId,
        state = state.name,
        storeIds = storeIds,
        startAt = campaignTemplate.startAt,
        endAt = campaignTemplate.endAt,
        campaignName = campaignTemplate.name,
        giftName = giftTemplate.name,
        fundingMode = fundingMode,
        budgetId = budgetId,
        budgetAmount = budgetAmount,
        price = campaignTemplate.price,
        totalStock = campaignTemplate.totalStock
    )

fun PartnerCampaignDraft.toDetailResponse(): CampaignDraftDetailResponse =
    CampaignDraftDetailResponse(
        id = id,
        partnerId = partnerId,
        state = state.name,
        storeIds = storeIds,
        gift = giftTemplate.toDto(),
        campaign = campaignTemplate.toDto(),
        notes = notes,
        fundingMode = fundingMode,
        budgetId = budgetId,
        budgetAllocationId = budgetAllocationId,
        budgetAmount = budgetAmount,
        createdBy = createdBy,
        updatedBy = updatedBy,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

fun Campaign.toPartnerCampaignResponse(): PartnerCampaignResponse =
    PartnerCampaignResponse(
        id = id ?: error("Campaign missing id"),
        partnerId = partnerId,
        name = name,
        status = status,
        startAt = startAt,
        endAt = endAt,
        perUserLimit = perUserLimit,
        totalStock = totalStock,
        totalClaimed = totalClaimed,
        price = price,
        updatedAt = updatedAt
    )

fun Campaign.toPartnerCampaignDetailResponse(): PartnerCampaignDetailResponse =
    PartnerCampaignDetailResponse(
        id = id ?: error("Campaign missing id"),
        partnerId = partnerId,
        giftTypeId = giftTypeId,
        name = name,
        source = source,
        status = status,
        startAt = startAt,
        endAt = endAt,
        perUserLimit = perUserLimit,
        totalStock = totalStock,
        totalClaimed = totalClaimed,
        price = price,
        giftExpiryType = giftExpiryType,
        giftExpiryValue = giftExpiryValue,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

fun PartnerBudgetRequest.toResponse(): PartnerBudgetRequestResponse =
    PartnerBudgetRequestResponse(
        id = id,
        partnerId = partnerId,
        budgetId = budgetId,
        budgetName = budgetName,
        requestedAmount = requestedAmount,
        currency = currency,
        purpose = purpose,
        rejectionReason = rejectionReason,
        state = state,
        reviewerId = reviewerId,
        reviewedAt = reviewedAt,
        createdAt = createdAt
    )

fun PartnerBudget.toResponse(): PartnerBudgetResponse =
    PartnerBudgetResponse(
        id = id,
        partnerId = partnerId,
        name = name,
        currency = currency,
        conversionRateToPlatformUnit = conversionRateToPlatformUnit,
        totalAmount = totalAmount,
        reservedAmount = reservedAmount,
        usedAmount = usedAmount,
        availableAmount = availableAmount,
        tags = tags
    )

fun BudgetAllocation.toResponse(): BudgetAllocationResponse =
    BudgetAllocationResponse(
        id = id,
        partnerId = partnerId,
        budgetId = budgetId,
        campaignDraftId = campaignDraftId,
        campaignId = campaignId,
        allocatedAmount = allocatedAmount,
        consumedAmount = consumedAmount,
        budgetCurrency = budgetCurrency,
        conversionRateToPlatformUnit = conversionRateToPlatformUnit,
        platformTotal = platformTotal,
        unitPrice = unitPrice,
        totalStock = totalStock,
        state = state,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

fun PartnerBudgetTransaction.toResponse(): PartnerBudgetTransactionResponse =
    PartnerBudgetTransactionResponse(
        id = id,
        partnerId = partnerId,
        budgetId = budgetId,
        allocationId = allocationId,
        campaignId = campaignId,
        budgetRequestId = budgetRequestId,
        reason = reason,
        type = type,
        amount = amount,
        currency = currency,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

data class BillEarnRequest(
    val storeId: UUID,
    val billNumber: String,
    val billDate: Instant,
    val amount: Long,
    val userId: String
)

data class IssueGiftRequest(
    val campaignId: UUID,
    val storeId: UUID?,
    val userId: String,
    val billId: UUID?,
    val billAmount: Long?,
    val issueByPoints: Boolean = true
)

data class PartnerProfileResponse(
    val partnerId: UUID,
    val staffId: UUID,
    val username: String,
    val role: PartnerStaffRole,
    val storeIds: Set<UUID>
)

data class PartnerMetricsResponse(
    val totalTransactions: Long,
    val totalMembershipPoints: Long,
    val totalStores: Long,
    val totalRedeemedGifts: Long,
    val weeklyRevenue: List<PartnerDailyRevenueResponse>
)

data class PartnerDailyRevenueResponse(
    val dayOfWeek: String,
    val date: String,
    val totalAmount: Long
)

data class PartnerPointTransactionResponse(
    val id: UUID?,
    val partnerId: UUID,
    val storeId: UUID?,
    val staffId: UUID?,
    val billId: UUID?,
    val userId: String,
    val points: Long,
    val amount: Long,
    val state: String,
    val createdAt: Instant?,
)

fun PartnerPointTransaction.toResponse() =
    PartnerPointTransactionResponse(
        id = id,
        partnerId = partnerId,
        storeId = storeId,
        staffId = staffId,
        billId = billId,
        userId = userId,
        points = points,
        amount = amount,
        state = state.name,
        createdAt = createdAt
    )

fun PartnerMetrics.toResponse(): PartnerMetricsResponse =
    PartnerMetricsResponse(
        totalTransactions = totalTransactions,
        totalMembershipPoints = totalMembershipPoints,
        totalStores = totalStores,
        totalRedeemedGifts = totalRedeemedGifts,
        weeklyRevenue = weeklyRevenue.map { it.toResponse() }
    )

fun PartnerDailyRevenue.toResponse(): PartnerDailyRevenueResponse =
    PartnerDailyRevenueResponse(
        dayOfWeek = dayOfWeek.name.lowercase(Locale.getDefault()).replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
        date = date.format(DATE_FORMATTER),
        totalAmount = totalAmount
    )

fun GiftTemplateDto.toDomainGift(): PartnerGiftTemplate = PartnerGiftTemplate(
    name = name,
    description = description,
    code = code,
    kind = kind,
    image = image,
    condition = condition,
    discountMaxAmount = discountMaxAmount,
    discountPercent = discountPercent,
    minBillAmount = minBillAmount,
    userGuide = userGuide
)

fun CampaignTemplateDto.toDomainCampaign(): PartnerCampaignTemplate = PartnerCampaignTemplate(
    name = name,
    source = source,
    startAt = startAt,
    endAt = endAt,
    perUserLimit = perUserLimit,
    status = status,
    totalStock = totalStock,
    price = price,
    giftExpiryType = giftExpiryType,
    giftExpiryValue = giftExpiryValue
)

fun PartnerGiftTemplate.toDto(): GiftTemplateDto =
    GiftTemplateDto(
        name = name,
        description = description,
        code = code,
        kind = kind,
        image = image,
        condition = condition,
        discountMaxAmount = discountMaxAmount,
        discountPercent = discountPercent,
        minBillAmount = minBillAmount,
        userGuide = userGuide
    )

fun PartnerCampaignTemplate.toDto(): CampaignTemplateDto =
    CampaignTemplateDto(
        name = name,
        source = source,
        startAt = startAt,
        endAt = endAt,
        perUserLimit = perUserLimit,
        status = status,
        totalStock = totalStock,
        price = price,
        giftExpiryType = giftExpiryType,
        giftExpiryValue = giftExpiryValue
    )

private val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
