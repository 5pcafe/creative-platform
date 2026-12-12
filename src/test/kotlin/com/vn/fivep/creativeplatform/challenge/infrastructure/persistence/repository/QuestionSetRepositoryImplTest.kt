package com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.repository

import com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.entity.QuestionEntity
import com.vn.fivep.creativeplatform.challenge.infrastructure.persistence.entity.QuestionSetEntity
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy
import java.util.UUID
import kotlin.test.assertEquals

/** Checks how many queries the repository issues, using recording fakes instead of a database. */
class QuestionSetRepositoryImplTest {

    private val sets = List(3) { i ->
        QuestionSetEntity(
            title = "set $i", description = "d", banner = null, objective = "SURVEY",
            status = "PUBLISHED", group = emptySet(), priority = 0, id = UUID.randomUUID(),
        )
    }
    private val questions = sets.flatMap { s ->
        List(2) { p ->
            QuestionEntity(s.id!!, "KEYWORD_LISTING", "q$p", p, """{"minRequired":1}""", id = UUID.randomUUID())
        }
    }

    private val calls = mutableListOf<Pair<String, List<Any?>>>()

    /** A fake of a Spring Data interface: answers the named methods, records every call. */
    private inline fun <reified T> fake(vararg answers: Pair<String, (List<Any?>) -> Any?>): T {
        val byName = answers.toMap()
        return Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, m, args ->
            val a = args?.toList().orEmpty().filterNot { it is kotlin.coroutines.Continuation<*> }
            calls += m.name to a
            byName[m.name]?.invoke(a) ?: error("unexpected call ${m.name}")
        } as T
    }

    private val questionRepo = fake<QuestionR2dbcRepository>(
        "findBySetIds" to { a -> questions.filter { it.questionSetId in (a[0] as List<*>) }.asFlow() },
        "findBySetId" to { a -> questions.filter { it.questionSetId == a[0] }.asFlow() },
    )

    private fun repo(setRepo: QuestionSetR2DBCRepository) = QuestionSetRepositoryImpl(setRepo, questionRepo)

    private fun questionQueries() = calls.count { it.first == "findBySetId" || it.first == "findBySetIds" }

    @Test
    fun `visible published page loads all questions in one query`() = runTest {
        val r = repo(fake("findPublishedVisiblePaged" to { _ -> sets.asFlow() }))

        val page = r.findVisiblePublishedPaged("updatedAt", 20, 0)

        assertEquals(1, questionQueries())
        assertEquals(listOf(2, 2, 2), page.map { it.questions.size })
    }

    @Test
    fun `backoffice page loads all questions in one query`() = runTest {
        val r = repo(fake("findPagedByStatus" to { _ -> sets.asFlow() }))

        val page = r.findPagedByStatus(null, "updatedAt", 20, 0)

        assertEquals(1, questionQueries())
        assertEquals(sets.map { it.id }, page.map { it.id })
    }

    @Test
    fun `page excluding user passes limit and offset to the query`() = runTest {
        val r = repo(fake("findPublishedPageExcludingUserRaw" to { _ -> sets.take(2) }))

        r.findPublishedPageExcludingUser("u1", "updatedAt", limit = 2, offset = 4)

        val args = calls.first { it.first == "findPublishedPageExcludingUserRaw" }.second
        assertEquals(listOf<Any?>("u1", "updatedAt", 2, 4), args)
    }

    @Test
    fun `findByIds loads sets and their questions in two queries`() = runTest {
        val r = repo(fake("findAllById" to { a -> sets.filter { it.id in (a[0] as Iterable<*>) }.asFlow() }))

        val found = r.findByIds(listOf(sets[0].id!!, sets[2].id!!))

        assertEquals(2, calls.size)
        assertEquals(setOf(sets[0].id, sets[2].id), found.map { it.id }.toSet())
        assertEquals(listOf(2, 2), found.map { it.questions.size })
    }
}
