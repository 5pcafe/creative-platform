package com.vn.fivep.creativeplatform.partner.application.service

import com.vn.fivep.creativeplatform.partner.domain.model.Partner
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStatus
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerRepository
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerSearchCriteria
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class PartnerOnboardingService(
    private val partnerRepository: PartnerRepository
) {

    suspend fun create(command: CreatePartnerCommand): Partner {
        require(command.name.isNotBlank()) { "Partner name is required" }
        val partner = Partner(
            name = command.name,
            status = PartnerStatus.ONBOARDING,
            contactEmail = command.contactEmail,
            contactPhone = command.contactPhone,
            logoUrl = command.logoUrl,
            industry = command.industry,
            defaultServiceIds = command.defaultServiceIds
        )
        return partnerRepository.save(partner)
    }

    suspend fun update(id: UUID, command: UpdatePartnerCommand): Partner {
        val existing = partnerRepository.findById(id) ?: error("Partner not found")
        val updated = existing.copy(
            name = command.name,
            status = command.status,
            contactEmail = command.contactEmail,
            contactPhone = command.contactPhone,
            logoUrl = command.logoUrl,
            industry = command.industry,
            defaultServiceIds = command.defaultServiceIds
        )
        return partnerRepository.save(updated)
    }

    suspend fun changeStatus(id: UUID, status: PartnerStatus): Partner {
        val existing = partnerRepository.findById(id) ?: error("Partner not found")
        val updated = existing.copy(status = status)
        return partnerRepository.save(updated)
    }

    suspend fun get(id: UUID): Partner = partnerRepository.findById(id) ?: error("Partner not found")

    suspend fun search(criteria: PartnerSearchCriteria): PagedResult<Partner> =
        partnerRepository.search(criteria)
}
