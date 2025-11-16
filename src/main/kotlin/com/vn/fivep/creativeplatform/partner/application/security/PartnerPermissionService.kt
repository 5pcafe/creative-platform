package com.vn.fivep.creativeplatform.partner.application.security

import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaffRole
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class PartnerPermissionService {

    fun canManagePartner(partnerId: UUID, principal: PartnerPrincipal): Boolean =
        principal.partnerId == partnerId &&
            (principal.staffRole == PartnerStaffRole.OWNER || principal.staffRole == PartnerStaffRole.MANAGER)

    fun canManageStore(storeId: UUID, principal: PartnerPrincipal): Boolean =
        principal.storeIds.contains(storeId) || principal.staffRole == PartnerStaffRole.OWNER

    fun canPerformCashierOperations(storeId: UUID, principal: PartnerPrincipal): Boolean =
        principal.staffRole in listOf(
            PartnerStaffRole.OWNER,
            PartnerStaffRole.MANAGER,
            PartnerStaffRole.CASHIER
        ) && principal.storeIds.contains(storeId)

    fun canSubmitCampaignDraft(partnerId: UUID, principal: PartnerPrincipal): Boolean =
        principal.partnerId == partnerId && principal.staffRole != PartnerStaffRole.CASHIER

    fun canIssueGift(storeId: UUID, principal: PartnerPrincipal): Boolean =
        canPerformCashierOperations(storeId, principal)

    fun canGrantPoints(storeId: UUID, principal: PartnerPrincipal): Boolean =
        canPerformCashierOperations(storeId, principal)
}
