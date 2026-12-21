package live.vitalist.poeziipentrucopii.database

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.sql.SQLException
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.produceIn
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import live.vitalist.poeziipentrucopii.features.sections.data.SectionLocalDataSource
import live.vitalist.poeziipentrucopii.features.sections.domain.Section

class SectionLocalDataSourceTest {
    private val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    private val db = PoeziiDatabase(driver)
    private val local = SectionLocalDataSource(db, Dispatchers.IO)
    private val winter = Section("winter", "Iarna", listOf("z", "b"))

    init {
        driver.execute(null, "PRAGMA foreign_keys = ON", 0)
        PoeziiDatabase.Schema.synchronous().create(driver)
    }

    @AfterTest
    fun close() = driver.close()

    @Test
    fun replacesAllSectionsAndPreservesOrder() = runBlocking {
        withTimeout(5000) {
            val rows = local.observeSections().produceIn(this)
            assertTrue(rows.receive().isEmpty())
            val spring = Section("spring", "Primavara", emptyList())
            local.replaceSections(1, listOf(winter, spring))
            assertEquals(listOf("z", "b", null), rows.receive().map { it.poem_key })
            local.replaceSections(2, listOf(spring))
            assertEquals("spring", rows.receive().single().section_key)
            rows.cancel()
            local.replaceSections(1, listOf(winter))
            assertEquals("spring", local.observeSections().first().single().section_key)
            assertEquals(2L, local.version())
        }
    }

    @Test
    fun duplicatePoemRollsBackSectionsAndVersion() = runBlocking {
        local.replaceSections(1, listOf(winter))
        val invalid = winter.copy(poemKeys = listOf("a", "a"))
        assertFailsWith<SQLException> { local.replaceSections(2, listOf(invalid)) }
        assertEquals(1L, local.version())
        assertEquals(winter.poemKeys, local.observeSections().first().map { it.poem_key })
    }
}
