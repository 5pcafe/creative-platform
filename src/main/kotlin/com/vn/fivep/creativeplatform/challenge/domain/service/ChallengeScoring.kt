package com.vn.fivep.creativeplatform.challenge.domain.service

import com.vn.fivep.creativeplatform.challenge.domain.model.Answer
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSet
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionType
import java.util.UUID

/** A rubric grade (0..3) the model gave one ESSAY or KEYWORD_LISTING question. */
data class QuestionGrade(val questionId: UUID, val score: Int)

/**
 * Turns per-question grades into membership points. The model only grades; the
 * arithmetic and every limit live here, so model output can never exceed the
 * objective's point range.
 *
 * - RATING_SCALE and MULTIPLE_CHOICES answers: 0.2 point each, total rounded up.
 * - ESSAY and KEYWORD_LISTING answers: the model's grade, limited to 0..3 (missing = 0).
 * - Objective adjustment: limited to -1..+1.
 * - Total: limited to the objective's [pointMin, pointMax].
 */
object ChallengeScoring {
    const val RUBRIC_MIN = 0
    const val RUBRIC_MAX = 3
    private const val ANSWERS_PER_PARTICIPATION_POINT = 5 // 0.2 point per answer

    private val participationTypes = setOf(QuestionType.RATING_SCALE, QuestionType.MULTIPLE_CHOICES)
    val rubricTypes = setOf(QuestionType.ESSAY, QuestionType.KEYWORD_LISTING)

    fun total(
        set: QuestionSet,
        answers: List<Answer>,
        grades: List<QuestionGrade>,
        objectiveAdjustment: Int,
    ): Int {
        val typeById = set.questions.mapNotNull { q -> q.id?.let { it to q.type } }.toMap()
        val answeredIds = answers.map { it.questionId }.toSet()

        val participationAnswers = answeredIds.count { typeById[it] in participationTypes }
        val participation =
            (participationAnswers + ANSWERS_PER_PARTICIPATION_POINT - 1) / ANSWERS_PER_PARTICIPATION_POINT

        val gradeById = grades.distinctBy { it.questionId }.associate { it.questionId to it.score }
        val rubric = answeredIds
            .filter { typeById[it] in rubricTypes }
            .sumOf { (gradeById[it] ?: 0).coerceIn(RUBRIC_MIN, RUBRIC_MAX) }

        val adjustment = objectiveAdjustment.coerceIn(-1, 1)

        return (participation + rubric + adjustment)
            .coerceIn(set.objective.pointMin, set.objective.pointMax)
    }
}
