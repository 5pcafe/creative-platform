package com.vn.fivep.creativeplatform.challenge.api.rest

import com.vn.fivep.creativeplatform.challenge.api.dto.AttemptWithQuestionsResponse
import com.vn.fivep.creativeplatform.challenge.api.dto.ChallengeGroupResponse
import com.vn.fivep.creativeplatform.challenge.api.dto.SubmissionHistoryItemResponse
import com.vn.fivep.creativeplatform.challenge.api.dto.SubmissionResponse
import com.vn.fivep.creativeplatform.challenge.api.dto.SubmitAttemptRequest
import com.vn.fivep.creativeplatform.challenge.api.mapper.toAttemptWithQuestionsResponse
import com.vn.fivep.creativeplatform.challenge.api.mapper.toDomain
import com.vn.fivep.creativeplatform.challenge.api.mapper.toHistoryItemResponse
import com.vn.fivep.creativeplatform.challenge.api.mapper.toResponse
import com.vn.fivep.creativeplatform.challenge.api.mapper.toSummary
import com.vn.fivep.creativeplatform.challenge.api.mapper.toEvaluationResultOrNull
import com.vn.fivep.creativeplatform.challenge.application.service.QuestionSetService
import com.vn.fivep.creativeplatform.challenge.application.service.SubmissionService
import com.vn.fivep.creativeplatform.shared.application.model.PagedResult
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.map
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "Challenges", description = "APIs for managing challenge question sets and user submissions.")
@RestController
@RequestMapping("/api/challenges")
class ChallengeController(
    private val questionSetService: QuestionSetService,
    private val submissionService: SubmissionService,
) {

    @Operation(
        summary = "List published challenge sets grouped by objective",
        description = "Retrieve all published question sets grouped by their objective (e.g., creativity, logic). Supports pagination and sorting.",
        responses = [
            ApiResponse(responseCode = "200", description = "List of published challenges retrieved successfully")
        ]
    )
    @GetMapping
    suspend fun list(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "50") size: Int,
        @RequestParam(defaultValue = "updatedAt") sort: String,
        @RequestParam(defaultValue = "false") hideParticipated: Boolean,   // NEW
        @RequestHeader(name = "x-user-id", required = false) userId: String? // optional
    ): PagedResult<ChallengeGroupResponse> {
        val paged = if (!userId.isNullOrBlank()) {
            questionSetService.listPublishedPagedExcludingUser(page, size, sort, userId)
        } else {
            questionSetService.listPublishedPaged(page, size, sort)
        }

        val grouped = paged.items.groupBy { it.objective }
        val result = grouped.map { (objective, sets) ->
            ChallengeGroupResponse(
                objective = objective.name,
                items = sets.map { it.toSummary() }
            )
        }

        return PagedResult(
            items = result,
            total = paged.total,
            page = paged.page,
            size = paged.size
        )
    }

    @Operation(
        summary = "Start a new challenge attempt",
        description = "Create a new submission attempt for a challenge set. User may be anonymous or logged in.",
        responses = [
            ApiResponse(responseCode = "201", description = "Attempt created successfully"),
            ApiResponse(responseCode = "404", description = "Challenge set not found")
        ]
    )
    @PostMapping("/{setId}/attempts")
    suspend fun start(
        @PathVariable setId: UUID,
        @RequestHeader(name = "X-User-Id", required = false) userId: String?
    ): ResponseEntity<AttemptWithQuestionsResponse> {
        val submission = submissionService.start(userId, setId)
        val questionSet = questionSetService.get(setId) ?: error("Question set not found")
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(submission.toAttemptWithQuestionsResponse(questionSet))
    }

    @Operation(
        summary = "Submit answers for an attempt",
        description = "Submit answers for a challenge attempt. AI will automatically evaluate and return feedback asynchronously.",
        responses = [
            ApiResponse(responseCode = "202", description = "Submission accepted for evaluation"),
            ApiResponse(responseCode = "400", description = "Invalid submission data")
        ]
    )
    @PostMapping("/attempts/{attemptId}/submit")
    suspend fun submit(
        @PathVariable attemptId: UUID,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "User answers to the challenge questions",
            required = true,
            content = [Content(schema = Schema(implementation = SubmitAttemptRequest::class))]
        )
        @RequestBody request: SubmitAttemptRequest
    ): ResponseEntity<Map<String, String>> {
        submissionService.submit(attemptId, request.toDomain())
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(mapOf("status" to "processing"))
    }

    @Operation(
        summary = "Get AI evaluation result",
        description = "Fetch the cached evaluation result (score and feedback). If not yet ready, returns 'processing' status.",
        responses = [
            ApiResponse(responseCode = "200", description = "Evaluation result ready"),
            ApiResponse(responseCode = "202", description = "Evaluation still processing")
        ]
    )
    @GetMapping("/attempts/{attemptId}/result")
    suspend fun getResult(
        @PathVariable attemptId: UUID
    ): ResponseEntity<Any> {
        val result = submissionService.getById(attemptId).toEvaluationResultOrNull()
        return if (result != null) {
            ResponseEntity.ok(result)
        } else
            ResponseEntity.status(HttpStatus.ACCEPTED).body(mapOf("status" to "processing"))
    }

    @Operation(
        summary = "Assign user to an anonymous attempt",
        description = "If the user completes a challenge anonymously, this endpoint binds their phone number (userId) to the submission and awards points.",
        responses = [
            ApiResponse(responseCode = "200", description = "User assigned and points awarded successfully"),
            ApiResponse(responseCode = "404", description = "Submission not found")
        ]
    )
    @PostMapping("/attempts/{attemptId}/assign-user")
    suspend fun assignUser(
        @PathVariable attemptId: UUID,
        @RequestHeader("X-User-Id") userId: String
    ): ResponseEntity<SubmissionResponse> {
        val updated = submissionService.assignUserAndAwardIfReady(attemptId, userId)
        return ResponseEntity.ok(updated.toResponse())
    }

    @Operation(
        summary = "Get current submission status",
        description = "Retrieve the latest status of a submission (e.g., STARTED, SUBMITTED, EVALUATED).",
        responses = [
            ApiResponse(responseCode = "200", description = "Submission found"),
            ApiResponse(responseCode = "404", description = "Submission not found")
        ]
    )
    @GetMapping("/attempts/{attemptId}")
    suspend fun getStatus(
        @PathVariable attemptId: UUID
    ): ResponseEntity<SubmissionResponse> {
        val submission = submissionService.getById(attemptId)
        return ResponseEntity.ok(submission.toResponse())
    }

    @GetMapping("/attempts/history")
    @Operation(
        summary = "Get user's attempt history",
        description = "Retrieve the history of challenge attempts made by the user.",
    )
    suspend fun getAttemptHistory(
        @RequestHeader("X-User-Id") userId: String,
    ): ResponseEntity<List<SubmissionHistoryItemResponse>> {
        val submissions = submissionService.getUserSubmissions(userId).toList()
        val sets = questionSetService.getMany(submissions.map { it.questionSetId }.toSet())
        val historyItems = submissions.map { submission ->
            val questionSet = sets[submission.questionSetId]
                ?: error("Question set not found for submission ${submission.id}")
            submission.toHistoryItemResponse(questionSet)
        }
        return ResponseEntity.ok(historyItems)
    }

    @GetMapping("/attempts/history/{attemptId}")
    @Operation(
        summary = "Get attempt history detail",
        description = "Retrieve attempt details including questions for the specified attempt.",
    )
    suspend fun getAttemptHistoryDetail(
        @PathVariable attemptId: UUID,
        @RequestHeader("X-User-Id") userId: String,
    ): ResponseEntity<AttemptWithQuestionsResponse> {
        val submission = submissionService.getByIdForUser(attemptId, userId)
        val questionSet = questionSetService.get(submission.questionSetId)
            ?: error("Question set not found for submission ${submission.id}")
        return ResponseEntity.ok(submission.toAttemptWithQuestionsResponse(questionSet))
    }
}
