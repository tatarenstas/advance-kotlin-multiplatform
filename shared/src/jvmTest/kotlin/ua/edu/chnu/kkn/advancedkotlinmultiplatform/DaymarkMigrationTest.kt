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
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import androidx.room3.Room
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.DaymarkDatabase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.getRoomDatabase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.migration.MIGRATION_3_4
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved.RoomSavedPostRepository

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

    @Test
    fun migrate3To4_tagTextBecomesTagIdAndRowIdsStay() = runBlocking {
        helper.createDatabase(3).use { db ->
            db.execSQL(
                "INSERT INTO saved_posts (id, title, body, author_id, saved_at, views) VALUES " +
                    "(10, 'A', 'a', 1, 1, 0), (11, 'B', 'b', 2, 2, 0)",
            )
            // Ids are deliberately not sequential to prove they are copied, not regenerated.
            db.execSQL(
                "INSERT INTO post_tags (id, post_id, name) VALUES " +
                    "(5, 10, 'history'), (9, 10, 'love'), (42, 11, 'history')",
            )
        }

        helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4)).use { db ->
            // Two distinct names -> two dictionary rows.
            assertEquals(2L, db.queryLong("SELECT COUNT(*) FROM tags"))
            assertEquals(
                listOf("5|10|history", "9|10|love", "42|11|history"),
                db.queryRows(
                    "SELECT pt.id || '|' || pt.post_id || '|' || t.name FROM post_tags pt " +
                        "JOIN tags t ON t.id = pt.tag_id ORDER BY pt.id",
                ),
            )
            // Both posts that share "history" point to the same tags row.
            assertEquals(
                db.queryLong("SELECT tag_id FROM post_tags WHERE id = 5"),
                db.queryLong("SELECT tag_id FROM post_tags WHERE id = 42"),
            )
            // The link to saved_posts still cascades.
            db.execSQL("PRAGMA foreign_keys = ON")
            db.execSQL("DELETE FROM saved_posts WHERE id = 10")
            assertEquals(listOf("42"), db.queryRows("SELECT id FROM post_tags"))
        }
    }

    /** End to end: a version 1 file with data is migrated through 2 and 3 to 4 and read by the app code. */
    @Test
    fun migrate1To4_dataCreatedInV1IsVisibleInV4() = runBlocking {
        helper.createDatabase(1).use { db ->
            db.execSQL(
                "INSERT INTO saved_posts (id, title, body, user_id, saved_at) " +
                    "VALUES (1, 'His mother had always taught him', 'Body', 121, 1000)",
            )
            db.execSQL("INSERT INTO post_reactions (post_id, likes, dislikes) VALUES (1, 192, 25)")
            db.execSQL(
                "INSERT INTO post_tags (id, post_id, name) VALUES " +
                    "(1, 1, 'history'), (2, 1, 'american'), (3, 1, 'crime')",
            )
        }

        helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4)).use { db ->
            assertEquals(121L, db.queryLong("SELECT author_id FROM saved_posts WHERE id = 1"))
            assertEquals(0L, db.queryLong("SELECT views FROM saved_posts WHERE id = 1"))
            assertEquals(listOf("1", "2", "3"), db.queryRows("SELECT id FROM post_tags ORDER BY id"))
        }

        // Open the same file exactly as the app does and read it through the repository.
        val database = getRoomDatabase(Room.databaseBuilder<DaymarkDatabase>(name = databasePath.toString()))
        try {
            val saved = RoomSavedPostRepository(database.savedPostDao()).observeSavedPosts().first().single()
            assertEquals(1, saved.id)
            assertEquals("His mother had always taught him", saved.title)
            assertEquals(121, saved.userId)
            assertEquals(192, saved.likes)
            assertEquals(25, saved.dislikes)
            assertEquals(0, saved.views)
            assertEquals(listOf("american", "crime", "history"), saved.tags)
            assertTrue(saved.savedAt == 1000L)
        } finally {
            database.close()
        }
    }
}

internal fun SQLiteConnection.queryRows(sql: String): List<String> =
    prepare(sql).use { statement ->
        buildList { while (statement.step()) add(statement.getText(0)) }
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
