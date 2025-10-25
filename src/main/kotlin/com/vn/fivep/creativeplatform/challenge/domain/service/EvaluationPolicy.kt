package com.vn.fivep.creativeplatform.challenge.domain.service

import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSetObjective

object EvaluationPolicy {
    fun clamp(points: Int, obj: QuestionSetObjective): Int =
        points.coerceIn(obj.pointMin, obj.pointMax)
}
