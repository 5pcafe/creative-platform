package com.vn.fivep.creativeplatform.challenge.application.service

import com.vn.fivep.creativeplatform.challenge.domain.event.SubmissionSubmitted
import jakarta.annotation.PreDestroy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class SubmissionEventHandler(
    private val evaluationAppService: EvaluationAppService
) {

    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @EventListener
    fun onSubmissionSubmitted(event: SubmissionSubmitted) {
        coroutineScope.launch {
            evaluationAppService.evaluate(
                event.attemptId,
                event.questionSetId,
                event.answers
            )
        }
    }

    @PreDestroy
    fun shutdown() {
        coroutineScope.cancel()
    }
}
