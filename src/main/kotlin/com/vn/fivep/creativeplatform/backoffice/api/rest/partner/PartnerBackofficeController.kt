package com.vn.fivep.creativeplatform.backoffice.api.rest.partner

import com.vn.fivep.creativeplatform.partner.api.dto.PartnerRequest
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerResponse
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerStaffRequest
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerStaffResponse
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerStoreRequest
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerStoreResponse
import com.vn.fivep.creativeplatform.partner.api.dto.PartnerUpdateRequest
import com.vn.fivep.creativeplatform.partner.api.dto.PointPolicyRequest
import com.vn.fivep.creativeplatform.partner.api.dto.PointPolicyResponse
import com.vn.fivep.creativeplatform.partner.api.rest.mapItems
import com.vn.fivep.creativeplatform.partner.application.service.CreatePartnerCommand
import com.vn.fivep.creativeplatform.partner.application.service.CreateStaffCommand
import com.vn.fivep.creativeplatform.partner.application.service.PartnerOnboardingService
import com.vn.fivep.creativeplatform.partner.application.service.PartnerPointPolicyService
import com.vn.fivep.creativeplatform.partner.application.service.PartnerStaffService
import com.vn.fivep.creativeplatform.partner.application.service.PartnerStoreService
import com.vn.fivep.creativeplatform.partner.application.service.PointPolicyCommand
import com.vn.fivep.creativeplatform.partner.application.service.UpsertStoreCommand
import com.vn.fivep.creativeplatform.partner.application.service.UpdatePartnerCommand
import com.vn.fivep.creativeplatform.partner.domain.model.Partner
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStaff
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStatus
import com.vn.fivep.creativeplatform.partner.domain.model.PartnerStore
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerSearchCriteria
import com.vn.fivep.creativeplatform.partner.domain.repository.PartnerStoreSearchCriteria
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/backoffice/v1/partners")
class PartnerBackofficeController(
    private val partnerOnboardingService: PartnerOnboardingService,
    private val partnerStoreService: PartnerStoreService,
    private val partnerStaffService: PartnerStaffService,
    private val partnerPointPolicyService: PartnerPointPolicyService
) {

    @GetMapping
    suspend fun listPartners(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
        @RequestParam(required = false) status: PartnerStatus?
    ): PagedResult<PartnerResponse> =
        partnerOnboardingService.search(PartnerSearchCriteria(status = status, page = page, size = size))
            .mapItems { it.toResponse() }

    @PostMapping
    suspend fun createPartner(@RequestBody request: PartnerRequest): PartnerResponse {
        val partner = partnerOnboardingService.create(
            CreatePartnerCommand(
                name = request.name,
                contactEmail = request.contactEmail,
                contactPhone = request.contactPhone,
                logoUrl = request.logoUrl,
                industry = request.industry,
                defaultServiceIds = request.defaultServiceIds
            )
        )
        return partner.toResponse()
    }

    @PutMapping("/{partnerId}")
    suspend fun updatePartner(
        @PathVariable partnerId: UUID,
        @RequestBody request: PartnerUpdateRequest
    ): PartnerResponse =
        partnerOnboardingService.update(
            partnerId,
            UpdatePartnerCommand(
                name = request.name,
                status = request.status,
                contactEmail = request.contactEmail,
                contactPhone = request.contactPhone,
                logoUrl = request.logoUrl,
                industry = request.industry,
                defaultServiceIds = request.defaultServiceIds
            )
        ).toResponse()

    @PostMapping("/{partnerId}/stores")
    suspend fun createStore(
        @PathVariable partnerId: UUID,
        @RequestBody request: PartnerStoreRequest
    ): PartnerStoreResponse =
        partnerStoreService.createStore(
            UpsertStoreCommand(
                partnerId = partnerId,
                name = request.name,
                address = request.address,
                latitude = request.latitude,
                longitude = request.longitude,
                contactName = request.contactName,
                contactPhone = request.contactPhone,
                contactEmail = request.contactEmail,
                openingHours = request.openingHours,
                images = request.images
            ),
            principal = null
        ).toResponse()

    @GetMapping("/{partnerId}/stores")
    suspend fun listStores(
        @PathVariable partnerId: UUID,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): PagedResult<PartnerStoreResponse> =
        partnerStoreService.search(
            PartnerStoreSearchCriteria(
                partnerId = partnerId,
                page = page,
                size = size
            )
        ).mapItems { it.toResponse() }

    @PostMapping("/{partnerId}/staff")
    suspend fun createStaff(
        @PathVariable partnerId: UUID,
        @RequestBody request: PartnerStaffRequest
    ): PartnerStaffResponse =
        partnerStaffService.createStaff(
            CreateStaffCommand(
                partnerId = partnerId,
                rawPassword = request.password,
                fullName = request.fullName,
                email = request.email,
                phone = request.phone,
                role = request.role,
                storeIds = request.storeIds,
                capabilities = emptySet()
            ),
            principal = null
        ).toResponse()

    @GetMapping("/{partnerId}/staff")
    suspend fun listStaff(@PathVariable partnerId: UUID): List<PartnerStaffResponse> =
        partnerStaffService.listByPartner(partnerId).map { it.toResponse() }

    @PostMapping("/{partnerId}/policies")
    suspend fun createPolicy(
        @PathVariable partnerId: UUID,
        @RequestBody request: PointPolicyRequest
    ): PointPolicyResponse {
        val policy = partnerPointPolicyService.upsert(
            PointPolicyCommand(
                partnerId = partnerId,
                storeId = request.storeId,
                minBillAmount = request.minBillAmount,
                stepAmount = request.stepAmount,
                pointPerStep = request.pointPerStep,
                multiplier = request.multiplier,
                maxPointsPerBill = request.maxPointsPerBill
            )
        )
        return policy.toResponse()
    }

    private fun Partner.toResponse() = PartnerResponse(
        id = id,
        name = name,
        status = status,
        contactEmail = contactEmail,
        contactPhone = contactPhone,
        logoUrl = logoUrl,
        industry = industry,
        defaultServiceIds = defaultServiceIds
    )

    private fun PartnerStore.toResponse() = PartnerStoreResponse(
        id = id,
        name = name,
        status = status,
        address = address,
        latitude = latitude,
        longitude = longitude,
        contactName = contactName,
        contactPhone = contactPhone,
        contactEmail = contactEmail,
        openingHours = openingHours,
        images = images
    )

    private fun PartnerStaff.toResponse() =
        PartnerStaffResponse(id, username, fullName, email, phone, role, storeIds)

    private fun com.vn.fivep.creativeplatform.partner.domain.model.PartnerPointPolicy.toResponse() =
        PointPolicyResponse(id, storeId, minBillAmount, stepAmount, pointPerStep, multiplier, maxPointsPerBill)
}
