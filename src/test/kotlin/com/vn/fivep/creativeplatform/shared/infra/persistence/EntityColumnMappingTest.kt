package com.vn.fivep.creativeplatform.shared.infra.persistence

import org.junit.jupiter.api.Test
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider
import org.springframework.core.type.filter.AnnotationTypeFilter
import org.springframework.data.r2dbc.convert.MappingR2dbcConverter
import org.springframework.data.r2dbc.convert.R2dbcCustomConversions
import org.springframework.data.r2dbc.dialect.PostgresDialect
import org.springframework.data.r2dbc.mapping.OutboundRow
import org.springframework.data.r2dbc.mapping.R2dbcMappingContext
import org.springframework.data.relational.core.mapping.Table
import org.springframework.objenesis.ObjenesisStd
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Guards against entities that write a column twice. Spring Data 4 maps an overridden
 * BaseEntity property that also carries its own @Column as a second column, so the
 * INSERT lists e.g. "updated_at" twice and Postgres rejects it.
 */
class EntityColumnMappingTest {

    private val entityTypes: List<Class<*>> =
        ClassPathScanningCandidateComponentProvider(false)
            .apply { addIncludeFilter(AnnotationTypeFilter(Table::class.java)) }
            .findCandidateComponents("com.vn.fivep.creativeplatform")
            .map { Class.forName(it.beanClassName) }

    @Test
    fun `no entity writes the same column twice`() {
        val conversions = R2dbcCustomConversions.of(PostgresDialect.INSTANCE, emptyList<Any>())
        val context = R2dbcMappingContext().apply {
            setSimpleTypeHolder(conversions.simpleTypeHolder)
            setInitialEntitySet(entityTypes.toSet())
            afterPropertiesSet()
        }
        val converter = MappingR2dbcConverter(context, conversions)
        val objenesis = ObjenesisStd()

        val problems = entityTypes.mapNotNull { type ->
            val row = OutboundRow()
            converter.write(objenesis.newInstance(type), row)
            val dupes = row.keys.map { it.reference }.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
            if (dupes.isEmpty()) null else "${type.simpleName}: $dupes"
        }

        assertTrue(entityTypes.size >= 20, "expected to find the app's entities, found ${entityTypes.size}")
        assertEquals(emptyList(), problems)
    }
}
