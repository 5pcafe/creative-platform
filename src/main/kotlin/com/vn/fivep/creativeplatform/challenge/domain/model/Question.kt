package com.vn.fivep.creativeplatform.challenge.domain.model

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import com.fasterxml.jackson.annotation.JsonTypeName
import java.util.UUID

data class Question(
    val id: UUID? = null,
    val type: QuestionType,
    val prompt: String,
    val position: Int,

    @get:JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXTERNAL_PROPERTY,
        property = "type"
    )
    @get:JsonSubTypes(
        JsonSubTypes.Type(value = QuestionContent.MultipleChoices::class, name = "MULTIPLE_CHOICES"),
        JsonSubTypes.Type(value = QuestionContent.Essay::class,            name = "ESSAY"),
        JsonSubTypes.Type(value = QuestionContent.RatingScale::class,      name = "RATING_SCALE"),
        JsonSubTypes.Type(value = QuestionContent.KeywordListing::class,   name = "KEYWORD_LISTING"),
    )
    val content: QuestionContent,
) {
    init {
        val expected = when (content) {
            is QuestionContent.MultipleChoices -> QuestionType.MULTIPLE_CHOICES
            is QuestionContent.Essay -> QuestionType.ESSAY
            is QuestionContent.RatingScale -> QuestionType.RATING_SCALE
            is QuestionContent.KeywordListing -> QuestionType.KEYWORD_LISTING
        }
        require(type == expected) { "type ($type) must match content ($expected)" }
        require(position >= 0) { "position must be >= 0" }
    }
}

sealed interface QuestionContent {
    @JsonTypeName("MULTIPLE_CHOICES")
    data class MultipleChoices(
        val options: List<String>,
        val correctOptionIndexes: List<Int>,
    ) : QuestionContent {
        init {
            require(options.isNotEmpty()) { "options must not be empty" }
            require(options.size == options.toSet().size) { "options must be unique" }
            require(correctOptionIndexes.isNotEmpty()) { "correctOptionIndexes must not be empty" }
            require(correctOptionIndexes.toSet().size == correctOptionIndexes.size) { "correctOptionIndexes must be unique" }
            val last = options.lastIndex
            require(correctOptionIndexes.all { it in 0..last }) { "correctOptionIndexes out of bounds" }
        }
    }

    @JsonTypeName("ESSAY")
    data class Essay(
        val expectedLength: Int = 0,
        val evaluationHints: List<String> = emptyList(),
        val userInstruction: String,
    ) : QuestionContent

    @JsonTypeName("RATING_SCALE")
    data class RatingScale(
        val min: Int = 0,
        val max: Int = 5,
        val labels: Map<Int, String> = emptyMap(),
    ) : QuestionContent {
        init {
            require(min < max) { "min must be < max" }
            require(labels.keys.all { it in min..max }) { "label keys must be within [min, max]" }
        }
    }

    @JsonTypeName("KEYWORD_LISTING")
    data class KeywordListing(
        val minRequired: Int = 0,
    ) : QuestionContent
}

enum class QuestionType { MULTIPLE_CHOICES, ESSAY, RATING_SCALE, KEYWORD_LISTING }
