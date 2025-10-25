package com.vn.fivep.creativeplatform.backoffice.api.dto
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionType
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSetObjective
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSetStatus
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty

data class CreateQuestionSetRequest(
    @field:NotBlank val title: String,
    @field:NotBlank val description: String,
    val objective: QuestionSetObjective,
    val group: Set<String> = emptySet(),
    val questions: List<QuestionCreateDto>,
    @field:Min(0) val priority: Int = 0
)

data class UpdateQuestionSetRequest(
    @field:NotBlank val title: String,
    @field:NotBlank val description: String,
    val objective: QuestionSetObjective,
    val group: Set<String> = emptySet(),
    @field:NotEmpty val questions: List<QuestionCreateDto>,
    @field:Min(0) val priority: Int = 0,
    val status: QuestionSetStatus
)

data class QuestionCreateDto(
    val type: QuestionType,
    @field:NotBlank val prompt: String,
    val position: Int? = null,

    // MULTIPLE_CHOICES
    val options: List<String>? = null,
    val correctOptionIndexes: List<Int>? = null,

    // ESSAY
    val expectedLength: Int? = null,
    val evaluationHints: List<String>? = null,
    val userInstruction: String? = null,

    // RATING_SCALE
    val min: Int? = null,
    val max: Int? = null,
    val labels: Map<Int, String>? = null,

    // KEYWORD_LISTING
    val minRequired: Int? = null
)

data class QuestionSetSummaryResponse(
    val id: String,
    val title: String,
    val description: String,
    val objective: String,
    val status: String,
    val group: Set<String>,
    val priority: Int,
    val createdAt: String?,
    val updatedAt: String?
)

data class QuestionSetDetailResponse(
    val id: String,
    val title: String,
    val description: String,
    val objective: String,
    val status: String,
    val group: Set<String>,
    val priority: Int,
    val createdAt: String?,
    val updatedAt: String?,
    val questions: List<QuestionDetail>
)

data class QuestionDetail(
    val type: String,
    val prompt: String,
    val position: Int,
    val content: Any
)
