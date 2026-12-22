package live.vitalist.poeziipentrucopii.database

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.sql.SQLException
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PoeziiDatabaseTest {
    private val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)

    init {
        execute("PRAGMA foreign_keys = ON")
        PoeziiDatabase.Schema.synchronous().create(driver)
        execute("INSERT INTO sections VALUES ('winter', 'Iarna', 0)")
        execute("""
            INSERT INTO poem_headers (poem_key, title, language, version)
            VALUES ('iarna', 'Iarna', 'ro', 1)
        """)
    }

    @AfterTest
    fun close() = driver.close()

    @Test
    fun onlyOneSectionsVersionIsAllowed() {
        execute("INSERT INTO sections_version VALUES (1, 12)")
        assertFailsWith<SQLException> { execute("INSERT INTO sections_version VALUES (2, 13)") }
    }

    @Test
    fun sectionsCanShareAPoemBeforeItIsDownloaded() {
        execute("INSERT INTO sections VALUES ('popular', 'Popular', 1)")
        execute("INSERT INTO section_poems VALUES ('winter', 'colind', 0)")
        execute("INSERT INTO section_poems VALUES ('popular', 'colind', 1)")
        assertFailsWith<SQLException> {
            execute("INSERT INTO section_poems VALUES ('winter', 'colind', 1)")
        }
        execute("DELETE FROM sections WHERE section_key = 'winter'")
        assertEquals(1L, count("section_poems WHERE section_key = 'popular'"))
        assertEquals(0L, count("section_poems WHERE section_key = 'winter'"))
    }

    @Test
    fun allowsDistinctRecordingsForOneVoice() {
        val first = "INSERT INTO poem_audios VALUES ('iarna', 'antonia', 'aaa', NULL)"
        assertFailsWith<SQLException> { execute(first) }
        execute("INSERT INTO poem_contents VALUES ('iarna', 'Vers', NULL)")
        execute(first)
        execute("INSERT INTO poem_audios VALUES ('iarna', 'antonia', 'bbb', NULL)")
        assertFailsWith<SQLException> { execute(first) }
        assertEquals(2L, count("poem_audios"))
    }

    @Test
    fun deletingSectionKeepsPoemAndDeletingPoemRemovesDependents() {
        execute("INSERT INTO section_poems VALUES ('winter', 'iarna', 0)")
        execute("INSERT INTO favorites VALUES ('iarna')")
        execute("INSERT INTO poem_contents VALUES ('iarna', 'Vers', NULL)")
        execute("INSERT INTO poem_audios VALUES ('iarna', 'antonia', 'aaa', NULL)")
        execute("DELETE FROM sections")
        assertEquals(1L, count("poem_headers"))

        execute("DELETE FROM poem_headers")
        assertEquals(0L, count("favorites"))
        assertEquals(0L, count("poem_contents"))
        assertEquals(0L, count("poem_audios"))
    }

    @Test
    fun migrationKeepsRecordingsUntilContentIsDeleted() {
        execute("DROP TABLE poem_audios")
        execute("""
            CREATE TABLE poem_audios (
                poem_key TEXT REFERENCES poem_headers(poem_key) ON DELETE CASCADE,
                voice_id TEXT, sha256 TEXT, verse_end_ms TEXT,
                PRIMARY KEY (poem_key, voice_id, sha256)
            )
        """)
        execute("INSERT INTO favorites VALUES ('iarna')")
        execute("INSERT INTO poem_contents VALUES ('iarna', 'Vers', NULL)")
        execute("INSERT INTO poem_audios VALUES ('iarna', 'antonia', 'aaa', NULL)")
        PoeziiDatabase.Schema.synchronous().migrate(driver, 2, 3)
        assertEquals(1L, count("poem_audios"))
        execute("DELETE FROM poem_contents")
        assertEquals(0L, count("poem_audios"))
        assertEquals(1L, count("favorites"))
    }

    private fun execute(sql: String) {
        driver.execute(null, sql, 0)
    }

    private fun count(source: String) = driver.executeQuery(
        null, "SELECT count(*) FROM $source", { cursor ->
            cursor.next()
            app.cash.sqldelight.db.QueryResult.Value(cursor.getLong(0))
        }, 0,
    ).value
}
