package ua.edu.chnu.kkn.advancedkotlinmultiplatform

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.deleteIfExists
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.DaymarkDatabase

/**
 * Validates every schema step against the exported JSON files in `shared/schemas`
 * (Gradle runs JVM tests with the `shared` module as the working directory).
 */
class DaymarkMigrationTest {
    private val databasePath: Path = Files.createTempFile("daymark-migration", ".db")

    private val helper = MigrationTestHelper(
        schemaDirectoryPath = Path("schemas"),
        databasePath = databasePath,
        driver = BundledSQLiteDriver(),
        databaseClass = DaymarkDatabase::class,
    )

    @AfterTest
    fun tearDown() {
        databasePath.deleteIfExists()
    }

    @Test
    fun migrate1To2_existingRowsGetDefaultViews() = runBlocking {
        helper.createDatabase(1).use { db ->
            db.execSQL(
                "INSERT INTO saved_posts (id, title, body, user_id, saved_at) " +
                    "VALUES (1, 'His mother had always taught him', 'Body', 121, 1000)",
            )
        }

        helper.runMigrationsAndValidate(2).use { db ->
            assertEquals(0L, db.queryLong("SELECT views FROM saved_posts WHERE id = 1"))
            assertEquals("Body", db.queryText("SELECT body FROM saved_posts WHERE id = 1"))
        }
    }

    @Test
    fun migrate2To3_dataMovesToRenamedColumn() = runBlocking {
        helper.createDatabase(2).use { db ->
            db.execSQL(
                "INSERT INTO saved_posts (id, title, body, user_id, saved_at, views) " +
                    "VALUES (2, 'Title', 'Body', 77, 2000, 305)",
            )
        }

        helper.runMigrationsAndValidate(3).use { db ->
            assertEquals(77L, db.queryLong("SELECT author_id FROM saved_posts WHERE id = 2"))
            assertEquals(305L, db.queryLong("SELECT views FROM saved_posts WHERE id = 2"))
        }
    }
}

internal fun SQLiteConnection.queryLong(sql: String): Long =
    prepare(sql).use { statement ->
        check(statement.step()) { "No rows for: $sql" }
        statement.getLong(0)
    }

internal fun SQLiteConnection.queryText(sql: String): String =
    prepare(sql).use { statement ->
        check(statement.step()) { "No rows for: $sql" }
        statement.getText(0)
    }
