package com.vn.fivep.creativeplatform.challenge.api.mapper

import com.vn.fivep.creativeplatform.challenge.api.dto.EvaluationResultResponse
import com.vn.fivep.creativeplatform.challenge.domain.model.Submission
import com.vn.fivep.creativeplatform.challenge.domain.model.SubmissionState
import org.junit.jupiter.api.Test
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNull

class EvaluationResultMappingTest {

    private val base = Submission(id = UUID.randomUUID(), questionSetId = UUID.randomUUID(), userId = null)

    @Test
    fun `evaluated submission returns its stored score and feedback`() {
        val evaluated = base.copy(state = SubmissionState.EVALUATED, score = 7, feedback = "Tốt lắm")
        assertEquals(EvaluationResultResponse(score = 7, feedback = "Tốt lắm"), evaluated.toEvaluationResultOrNull())
    }

    @Test
    fun `submission still being evaluated has no result yet`() {
        assertNull(base.copy(state = SubmissionState.SUBMITTED).toEvaluationResultOrNull())
        assertNull(base.copy(state = SubmissionState.STARTED).toEvaluationResultOrNull())
    }
}
