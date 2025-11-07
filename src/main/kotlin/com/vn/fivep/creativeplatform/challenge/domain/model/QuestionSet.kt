package com.vn.fivep.creativeplatform.challenge.domain.model

import java.time.Instant
import java.util.UUID

data class QuestionSet(
    val id: UUID? = null,
    val title: String,
    val description: String,
    val banner: String? = null,
    val objective: QuestionSetObjective,
    val status: QuestionSetStatus,
    val group: Set<String>,
    val questions: List<Question>,
    val priority: Int = 0,
    val hideOnChallenge: Boolean = false,
    val createdAt: Instant?,
    val updatedAt: Instant?,
) {
    init {
        require(questions.mapNotNull { it.id }.toSet().size == questions.count { it.id != null }) { "question ids must be unique" }
        require(questions.map { it.position }.toSet().size == questions.size) { "question positions must be unique" }
    }

}

enum class QuestionSetObjective(
    val description: String,
    val evaluateInstruction: String,
    val pointMin: Int,
    val pointMax: Int,
) {
    SURVEY("", "", 1, 3),
    TOP_OF_MIND("", "", 4, 6),
    CREATIVE("", "", 7, 9);

    init {
        require(pointMin < pointMax) { "pointMin must be < pointMax" }
    }

}

enum class QuestionSetStatus {
    CREATED,
    PUBLISHED,
    ARCHIVED,
}
