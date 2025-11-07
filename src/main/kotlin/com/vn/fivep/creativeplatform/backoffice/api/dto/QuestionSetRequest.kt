package com.vn.fivep.creativeplatform.backoffice.api.dto
import com.vn.fivep.creativeplatform.challenge.domain.model.Question
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSet
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSetObjective
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSetStatus
import java.time.Instant
import java.util.UUID

data class QuestionSetUpsertRequest(
    val title: String,
    val description: String,
    val banner: String? = null,
    val objective: QuestionSetObjective,
    val status: QuestionSetStatus,
    val group: Set<String>,
    val questions: List<Question>,
    val priority: Int = 0,
    val hideOnChallenge: Boolean = false,
)

data class QuestionSetResponse(
    val id: UUID,
    val title: String,
    val description: String,
    val objective: QuestionSetObjective,
    val status: QuestionSetStatus,
    val group: Set<String>,
    val questions: List<Question>,
    val priority: Int,
    val banner: String?,
    val hideOnChallenge: Boolean,
    val createdAt: Instant?,
    val updatedAt: Instant?
)

fun QuestionSet.toResponse() = QuestionSetResponse(
    id = id!!,
    title = title,
    description = description,
    objective = objective,
    status = status,
    group = group,
    questions = questions,
    priority = priority,
    banner = banner,
    hideOnChallenge = hideOnChallenge,
    createdAt = createdAt,
    updatedAt = updatedAt
)

data class QuestionSetBatchResult(
    val index: Int,
    val success: Boolean,
    val id: UUID? = null,
    val error: String? = null
)

data class QuestionSetBatchResponse(
    val results: List<QuestionSetBatchResult>,
    val total: Int,
    val succeeded: Int,
    val failed: Int
)
