package com.vn.fivep.creativeplatform.backoffice.api.rest

import com.vn.fivep.creativeplatform.challenge.application.service.QuestionSetService
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSet
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSetStatus
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.util.UUID

@RestController
@RequestMapping("/backoffice/v1/question-sets")
@Tag(name = "Backoffice", description = "APIs backoffice")
class QuestionSetController(
    private val svc: QuestionSetService
) {

    @Operation(summary = "List Question Sets")
    @GetMapping
    suspend fun list(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
        @RequestParam(defaultValue = "updatedAt") sort: String,
        @RequestParam(required = false) status: QuestionSetStatus?
    ): PagedResult<QuestionSet> =
        svc.list(page, size, sort, status)

    @Operation(summary = "Get Question Set by ID")
    @GetMapping("/{id}")
    suspend fun get(@PathVariable id: UUID): QuestionSet =
        svc.get(id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND)

    @Operation(summary = "Create a new Question Set")
    @PostMapping
    suspend fun create(@RequestBody body: QuestionSet): QuestionSet =
        svc.create(body.copy(id = null, createdAt = null, updatedAt = null))

    @PostMapping("/batch")
    @Operation(summary = "Create multiple Question Sets")
    suspend fun createBatch(@RequestBody bodies: List<QuestionSet>): List<QuestionSet> =
        bodies.map {
            svc.create(it.copy(id = null, createdAt = null, updatedAt = null))
        }

    @Operation(summary = "Update an existing Question Set")
    @PutMapping("/{id}")
    suspend fun update(@PathVariable id: UUID, @RequestBody body: QuestionSet): QuestionSet =
        svc.update(id, body)

    @Operation(summary = "Delete a Question Set")
    @DeleteMapping("/{id}")
    suspend fun delete(@PathVariable id: UUID): ResponseEntity<Void> {
        svc.delete(id)
        return ResponseEntity.noContent().build()
    }
}
