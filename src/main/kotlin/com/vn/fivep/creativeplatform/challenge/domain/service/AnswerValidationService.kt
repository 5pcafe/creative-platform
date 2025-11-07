package com.vn.fivep.creativeplatform.challenge.domain.service

import com.vn.fivep.creativeplatform.challenge.domain.model.Answer
import com.vn.fivep.creativeplatform.challenge.domain.model.AnswerContent
import com.vn.fivep.creativeplatform.challenge.domain.model.Question
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionContent
import com.vn.fivep.creativeplatform.challenge.domain.model.QuestionSet
import java.util.UUID

object AnswerValidationService {

    fun validate(set: QuestionSet, answers: List<Answer>) {
        require(answers.isNotEmpty()) { "Answers must not be empty." }

        val questions = set.questions
        require(questions.isNotEmpty()) { "Question set has no questions to answer." }

        val questionsById: Map<UUID, Question> = questions.associateBy { question ->
            requireNotNull(question.id) { "Question ${question.position} is missing an identifier." }
        }

        val answerIds = answers.map { it.questionId }
        validateNoDuplicates(answerIds)
        validateCoverage(questionsById.keys, answerIds)

        answers.forEach { answer ->
            val question = questionsById[answer.questionId]
                ?: error("Question ${answer.questionId} does not belong to the question set.")
            validateAnswerForQuestion(question, answer.content)
        }
    }

    private fun validateNoDuplicates(answerIds: List<UUID>) {
        val duplicates = answerIds.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
        require(duplicates.isEmpty()) {
            "Answers contain duplicate entries for questions: ${duplicates.joinToString()}."
        }
    }

    private fun validateCoverage(expected: Set<UUID>, provided: List<UUID>) {
        val providedSet = provided.toSet()
        val missing = expected - providedSet
        val unexpected = providedSet - expected

        require(missing.isEmpty()) {
            "Missing answers for questions: ${missing.joinToString()}."
        }
        require(unexpected.isEmpty()) {
            "Answers reference unknown questions: ${unexpected.joinToString()}."
        }
    }

    private fun validateAnswerForQuestion(question: Question, content: AnswerContent) {
        when (val qc = question.content) {
            is QuestionContent.MultipleChoices -> validateMultipleChoiceAnswer(qc, content)
            is QuestionContent.Essay -> validateEssayAnswer(content)
            is QuestionContent.RatingScale -> validateRatingAnswer(qc, content)
            is QuestionContent.KeywordListing -> validateKeywordAnswer(qc, content)
        }
    }

    private fun validateMultipleChoiceAnswer(question: QuestionContent.MultipleChoices, content: AnswerContent) {
        require(content is AnswerContent.Choice) { "Expected multiple choice answer." }

        require(content.selectedIndexes.isNotEmpty()) { "Multiple choice answers must select at least one option." }
        val unique = content.selectedIndexes.toSet()
        require(unique.size == content.selectedIndexes.size) { "Multiple choice selected indexes must be unique." }

        val range = 0..question.options.lastIndex
        require(unique.all { it in range }) {
            "Selected choice indexes $unique are outside the allowed range $range."
        }

        if (content.selectedValues.isNotEmpty()) {
            require(content.selectedValues.size == content.selectedIndexes.size) {
                "selectedValues must match the number of selectedIndexes."
            }
            content.selectedIndexes.forEachIndexed { idx, selectedIndex ->
                val expectedValue = question.options[selectedIndex]
                val providedValue = content.selectedValues[idx]
                require(providedValue.isNotBlank()) { "selectedValues must not contain blank entries." }
                require(providedValue == expectedValue) {
                    "selectedValues[$idx] does not match option at index $selectedIndex."
                }
            }
        }
    }

    private fun validateEssayAnswer(content: AnswerContent) {
        require(content is AnswerContent.Essay) { "Expected essay answer." }
        require(content.text.isNotBlank()) { "Essay answer must not be blank." }
    }

    private fun validateRatingAnswer(question: QuestionContent.RatingScale, content: AnswerContent) {
        require(content is AnswerContent.Rating) { "Expected rating answer." }
        require(content.value in question.min..question.max) {
            "Rating ${content.value} must be between ${question.min} and ${question.max}."
        }
    }

    private fun validateKeywordAnswer(question: QuestionContent.KeywordListing, content: AnswerContent) {
        require(content is AnswerContent.KeywordList) { "Expected keyword list answer." }
        require(content.keywords.size >= question.minRequired) {
            "At least ${question.minRequired} keywords are required."
        }
        require(content.keywords.all { it.isNotBlank() }) { "Keywords must not contain blank entries." }
    }
}
