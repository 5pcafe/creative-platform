package com.vn.fivep.creativeplatform.backoffice.api.rest

import com.fasterxml.jackson.databind.ObjectMapper
import com.vn.fivep.creativeplatform.backoffice.api.dto.QuestionSetBatchResponse
import com.vn.fivep.creativeplatform.backoffice.api.dto.QuestionSetBatchResult
import com.vn.fivep.creativeplatform.backoffice.api.dto.QuestionSetResponse
import com.vn.fivep.creativeplatform.backoffice.api.dto.QuestionSetUpsertRequest
import com.vn.fivep.creativeplatform.backoffice.application.service.QuestionSetBackofficeService
import com.vn.fivep.creativeplatform.challenge.application.service.QuestionSetService
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSet
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSetStatus
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.http.codec.multipart.FilePart
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

@RestController
@RequestMapping("/backoffice/v1/question-sets")
@Tag(name = "Backoffice", description = "APIs backoffice")
class QuestionSetController(
    private val app: QuestionSetBackofficeService,
    private val svc: QuestionSetService,
    private val objectMapper: ObjectMapper,
) {
    @Operation(summary = "List Question Sets")
    @GetMapping
    suspend fun list(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
        @RequestParam(defaultValue = "updatedAt") sort: String,
        @RequestParam(required = false) status: QuestionSetStatus?
    ): PagedResult<QuestionSet> = svc.list(page, size, sort, status)

    @Operation(summary = "Get Question Set by ID")
    @GetMapping("/{id}")
    suspend fun get(@PathVariable id: UUID): QuestionSet =
        svc.get(id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)

    @PostMapping(consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    suspend fun create(
        @RequestPart("payload") payloadJson: String,
        @RequestPart(name = "banner", required = false) banner: FilePart?
    ): QuestionSetResponse {
        val payload = objectMapper.readValue(payloadJson, QuestionSetUpsertRequest::class.java)
        return app.create(payload, banner)
    }

    @PostMapping("/batch")
    @Operation(summary = "Batch create Question Sets")
    suspend fun createBatch(
        @RequestBody bodies: List<QuestionSetUpsertRequest>
    ): ResponseEntity<QuestionSetBatchResponse> {

        val results = bodies.mapIndexed { idx, req ->
            runCatching {
                val created = app.create(req, banner = null)
                QuestionSetBatchResult(index = idx, success = true, id = created.id)
            }.getOrElse { ex ->
                QuestionSetBatchResult(index = idx, success = false, error = ex.message ?: "unknown error")
            }
        }

        val succeeded = results.count { it.success }
        val failed = results.size - succeeded

        return ResponseEntity.ok(
            QuestionSetBatchResponse(
                results = results,
                total = results.size,
                succeeded = succeeded,
                failed = failed
            )
        )
    }

    @Operation(summary = "Update a Question Set (multipart)")
    @PutMapping("/{id}", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    suspend fun update(
        @PathVariable id: UUID,
        @RequestPart("payload") payload: QuestionSetUpsertRequest,
        @RequestPart(name = "banner", required = false) banner: FilePart?
    ): QuestionSetResponse = app.update(id, payload, banner)

    @Operation(summary = "Delete a Question Set")
    @DeleteMapping("/{id}")
    suspend fun delete(@PathVariable id: UUID): ResponseEntity<Void> {
        svc.delete(id)
        return ResponseEntity.noContent().build()
    }
}
