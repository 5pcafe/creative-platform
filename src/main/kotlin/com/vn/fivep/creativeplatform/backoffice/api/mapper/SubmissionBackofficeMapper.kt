package com.vn.fivep.creativeplatform.backoffice.api.mapper

import com.vn.fivep.creativeplatform.backoffice.api.dto.SubmissionListItemResponse
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSet
import com.vn.fivep.creativeplatform.challenge.domain.model.Submission

fun Submission.toBackofficeListItem(set: QuestionSet): SubmissionListItemResponse =
    SubmissionListItemResponse(
        id = id ?: error("Submission id missing"),
        userId = userId,
        questionSetId = questionSetId,
        questionSetTitle = set.title,
        score = score,
        submittedAt = submittedAt
    )

