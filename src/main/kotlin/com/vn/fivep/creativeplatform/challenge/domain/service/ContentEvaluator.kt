package com.vn.fivep.creativeplatform.challenge.domain.service

import com.vn.fivep.creativeplatform.challenge.domain.model.Answer
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSet

data class EvaluationResult(val feedback: String, val membershipPoints: Int)

interface ContentEvaluator {
    suspend fun evaluate(set: QuestionSet, answers: List<Answer>): EvaluationResult
}
