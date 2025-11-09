package com.vn.fivep.creativeplatform.backoffice.api.rest

import com.vn.fivep.creativeplatform.backoffice.api.dto.SubmissionListItemResponse
import com.vn.fivep.creativeplatform.challenge.api.dto.AttemptWithQuestionsResponse
import com.vn.fivep.creativeplatform.challenge.api.mapper.toAttemptWithQuestionsResponse
import com.vn.fivep.creativeplatform.challenge.application.service.QuestionSetService
import com.vn.fivep.creativeplatform.challenge.application.service.SubmissionService
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSet
import com.vn.fivep.creativeplatform.challenge.domain.model.Submission
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/backoffice/v1/submissions")
@Tag(name = "Backoffice", description = "APIs backoffice")
class SubmissionBackofficeController(
    private val submissionService: SubmissionService,
    private val questionSetService: QuestionSetService,
) {

    @Operation(
        summary = "List submissions",
        description = "Retrieve submission history with optional filters by user and question set."
    )
    @GetMapping
    suspend fun listSubmissions(
        @RequestParam(required = false) userId: String?,
        @RequestParam(required = false) questionSetId: UUID?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ResponseEntity<PagedResult<SubmissionListItemResponse>> {
        val pagedSubmissions = submissionService.getSubmissionsPaged(userId, questionSetId, page, size)
        val items = pagedSubmissions.items.map { submission ->
            val questionSet = questionSetService.get(submission.questionSetId)
                ?: error("Question set not found for submission ${submission.id}")
            submission.toBackofficeListItem(questionSet)
        }
        val response = PagedResult(
            items = items,
            total = pagedSubmissions.total,
            page = pagedSubmissions.page,
            size = pagedSubmissions.size
        )
        return ResponseEntity.ok(response)
    }

    @Operation(
        summary = "Get submission detail",
        description = "Retrieve submission detail with the associated question set information."
    )
    @GetMapping("/{attemptId}")
    suspend fun getSubmissionDetail(
        @PathVariable attemptId: UUID,
    ): ResponseEntity<AttemptWithQuestionsResponse> {
        val submission = submissionService.getById(attemptId)
        val questionSet = questionSetService.get(submission.questionSetId)
            ?: error("Question set not found for submission ${submission.id}")
        return ResponseEntity.ok(submission.toAttemptWithQuestionsResponse(questionSet))
    }

    private fun Submission.toBackofficeListItem(set: QuestionSet): SubmissionListItemResponse =
        SubmissionListItemResponse(
            id = id ?: error("Submission id missing"),
            userId = userId,
            questionSetId = questionSetId,
            questionSetTitle = set.title,
            score = score,
            submittedAt = submittedAt
        )
}
