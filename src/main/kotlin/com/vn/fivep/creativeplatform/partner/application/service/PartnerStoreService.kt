package com.vn.fivep.creativeplatform.partner.application.service

import com.vn.fivep.creativeplatform.partner.application.security.PartnerPermissionService
import com.vn.fivep.creativeplatform.partner.application.security.PartnerPrincipal
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaffRole
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStore
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStoreStatus
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerStoreRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerStoreSearchCriteria
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class PartnerStoreService(
    private val partnerStoreRepository: PartnerStoreRepository,
    private val permissionService: PartnerPermissionService
) {

    suspend fun createStore(command: UpsertStoreCommand, principal: PartnerPrincipal? = null): PartnerStore {
        if (principal != null && !permissionService.canManagePartner(command.partnerId, principal)) {
            error("Not allowed to manage partner")
        }
        val store = PartnerStore(
            partnerId = command.partnerId,
            name = command.name,
            address = command.address,
            latitude = command.latitude,
            longitude = command.longitude,
            contactName = command.contactName,
            contactPhone = command.contactPhone,
            contactEmail = command.contactEmail,
            openingHours = command.openingHours,
            images = command.images,
            status = PartnerStoreStatus.ACTIVE
        )
        return partnerStoreRepository.save(store)
    }

    suspend fun updateStore(id: UUID, command: UpsertStoreCommand, principal: PartnerPrincipal? = null): PartnerStore {
        val existing = partnerStoreRepository.findById(id) ?: error("Store not found")
        if (principal != null) {
            require(existing.partnerId == principal.partnerId) { "Not allowed to manage other partners" }
            val storeId = existing.id ?: error("Store missing id")
            if (!permissionService.canManageStore(storeId, principal)) {
                error("Not allowed to manage store")
            }
        }
        val updated = existing.copy(
            name = command.name,
            address = command.address,
            latitude = command.latitude,
            longitude = command.longitude,
            contactName = command.contactName,
            contactPhone = command.contactPhone,
            contactEmail = command.contactEmail,
            openingHours = command.openingHours,
            images = command.images
        )
        return partnerStoreRepository.save(updated)
    }

    suspend fun changeStatus(id: UUID, status: PartnerStoreStatus, principal: PartnerPrincipal? = null): PartnerStore {
        val existing = partnerStoreRepository.findById(id) ?: error("Store not found")
        if (principal != null) {
            require(existing.partnerId == principal.partnerId) { "Not allowed to manage other partners" }
            val storeId = existing.id ?: error("Store missing id")
            if (!permissionService.canManageStore(storeId, principal)) {
                error("Not allowed to manage store")
            }
        }
        val updated = existing.copy(status = status)
        return partnerStoreRepository.save(updated)
    }

    suspend fun search(criteria: PartnerStoreSearchCriteria): PagedResult<PartnerStore> =
        partnerStoreRepository.search(criteria)

    suspend fun listAccessibleStores(principal: PartnerPrincipal): List<PartnerStore> {
        val stores = partnerStoreRepository.findByPartnerId(principal.partnerId)
        if (principal.staffRole == PartnerStaffRole.OWNER || principal.staffRole == PartnerStaffRole.MANAGER) {
            return stores
        }
        val allowedIds = principal.storeIds
        return stores.filter { store -> store.id?.let(allowedIds::contains) ?: false && store.status == PartnerStoreStatus.ACTIVE }
    }
}
