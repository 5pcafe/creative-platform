package com.vn.fivep.creativeplatform.challenge.domain.service

import com.vn.fivep.creativeplatform.challenge.domain.model.*
import org.junit.jupiter.api.Test
import java.util.UUID
import kotlin.test.assertEquals

class ChallengeScoringTest {

    private val essayId = UUID.randomUUID()
    private val keywordId = UUID.randomUUID()
    private val ratingIds = List(6) { UUID.randomUUID() }
    private val choiceId = UUID.randomUUID()

    private fun set(objective: QuestionSetObjective) = QuestionSet(
        title = "t", description = "d", objective = objective, status = QuestionSetStatus.PUBLISHED,
        group = emptySet(), createdAt = null, updatedAt = null,
        questions = listOf(
            Question(essayId, QuestionType.ESSAY, "essay", 0, QuestionContent.Essay(userInstruction = "write")),
            Question(keywordId, QuestionType.KEYWORD_LISTING, "keywords", 1, QuestionContent.KeywordListing(3)),
            Question(choiceId, QuestionType.MULTIPLE_CHOICES, "choice", 2, QuestionContent.MultipleChoices(listOf("a", "b"), listOf(0))),
        ) + ratingIds.mapIndexed { i, id ->
            Question(id, QuestionType.RATING_SCALE, "rate $i", 3 + i, QuestionContent.RatingScale(1, 5))
        },
    )

    private val essay = Answer(essayId, AnswerContent.Essay("my idea"))
    private val keywords = Answer(keywordId, AnswerContent.KeywordList(listOf("a", "b", "c")))
    private fun ratings(n: Int) = ratingIds.take(n).map { Answer(it, AnswerContent.Rating(4)) }

    @Test
    fun `sums rating participation, rubric grades and objective adjustment`() {
        // 5 ratings * 0.2 = 1, essay 3, keywords 3, adjustment +1 => 8 (within CREATIVE 7..9)
        val total = ChallengeScoring.total(
            set(QuestionSetObjective.CREATIVE),
            ratings(5) + essay + keywords,
            grades = listOf(QuestionGrade(essayId, 3), QuestionGrade(keywordId, 3)),
            objectiveAdjustment = 1,
        )
        assertEquals(8, total)
    }

    @Test
    fun `huge model grade cannot push total above objective max`() {
        // 5 ratings = 1, essay 500 -> 3, keywords 500 -> 3, adjustment +1 => 8 -> capped at TOP_OF_MIND max 6
        val total = ChallengeScoring.total(
            set(QuestionSetObjective.TOP_OF_MIND),
            ratings(5) + essay + keywords,
            grades = listOf(QuestionGrade(essayId, 500), QuestionGrade(keywordId, 500)),
            objectiveAdjustment = 1,
        )
        assertEquals(QuestionSetObjective.TOP_OF_MIND.pointMax, total)
    }

    @Test
    fun `each rubric grade is limited to 0 to 3`() {
        // essay 10 -> 3, keywords -2 -> 0; 5 ratings = 1; adjustment +1 => 5 -> floored to CREATIVE min 7
        // without per-grade limits it would be 1 + 10 - 2 + 1 = 10 -> 9
        val total = ChallengeScoring.total(
            set(QuestionSetObjective.CREATIVE),
            ratings(5) + essay + keywords,
            grades = listOf(QuestionGrade(essayId, 10), QuestionGrade(keywordId, -2)),
            objectiveAdjustment = 1,
        )
        assertEquals(7, total)
    }

    @Test
    fun `objective adjustment is limited to minus 1 to plus 1`() {
        // 5 ratings = 1, essay 3, keywords 3, adjustment 5 -> 1 => 8 (unlimited would be 12 -> 9)
        val total = ChallengeScoring.total(
            set(QuestionSetObjective.CREATIVE),
            ratings(5) + essay + keywords,
            grades = listOf(QuestionGrade(essayId, 3), QuestionGrade(keywordId, 3)),
            objectiveAdjustment = 5,
        )
        assertEquals(8, total)
    }

    @Test
    fun `grades for unanswered, unknown or non-rubric questions are ignored`() {
        // only the essay is answered and gradable => 1 (SURVEY 1..3)
        val total = ChallengeScoring.total(
            set(QuestionSetObjective.SURVEY),
            listOf(essay),
            grades = listOf(
                QuestionGrade(essayId, 1),
                QuestionGrade(keywordId, 3),        // not answered
                QuestionGrade(UUID.randomUUID(), 3), // not in the set
                QuestionGrade(ratingIds[0], 3),     // rating questions are not model-graded
            ),
            objectiveAdjustment = 0,
        )
        assertEquals(1, total)
    }

    @Test
    fun `answered rubric question without a grade counts as zero`() {
        // essay ungraded = 0; 6 ratings * 0.2 = 1.2 -> rounded up to 2 (SURVEY 1..3)
        val total = ChallengeScoring.total(
            set(QuestionSetObjective.SURVEY),
            ratings(6) + essay,
            grades = emptyList(),
            objectiveAdjustment = 0,
        )
        assertEquals(2, total)
    }

    @Test
    fun `multiple choice answers count as participation like ratings`() {
        // 5 ratings + 1 choice = 6 * 0.2 = 1.2 -> 2 (SURVEY 1..3); ignoring the choice would give 1
        val total = ChallengeScoring.total(
            set(QuestionSetObjective.SURVEY),
            ratings(5) + Answer(choiceId, AnswerContent.Choice(listOf(0))),
            grades = emptyList(),
            objectiveAdjustment = 0,
        )
        assertEquals(2, total)
    }

    @Test
    fun `empty submission gets the objective minimum`() {
        val total = ChallengeScoring.total(set(QuestionSetObjective.SURVEY), emptyList(), emptyList(), objectiveAdjustment = -1)
        assertEquals(QuestionSetObjective.SURVEY.pointMin, total)
    }
}
