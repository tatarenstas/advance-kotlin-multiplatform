package ua.edu.chnu.kkn.advancedkotlinmultiplatform.database

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.DaymarkDatabase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.getRoomDatabase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Post
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Reactions
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved.RoomSavedPostRepository

/**
 * Uses a real database file on the device with the same setup as the app
 * (getRoomDatabase: bundled driver, IO dispatcher, MIGRATION_3_4).
 */
@RunWith(AndroidJUnit4::class)
class DatabaseFileInstrumentedTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var dbFile: File

    @Before
    fun setUp() {
        dbFile = context.getDatabasePath("daymark-instrumented-test.db")
        dbFile.parentFile?.mkdirs()
        deleteDatabaseFiles()
    }

    @After
    fun tearDown() = deleteDatabaseFiles()

    private fun deleteDatabaseFiles() {
        listOf("", "-wal", "-shm", "-journal").forEach { File(dbFile.path + it).delete() }
    }

    private fun openAppDatabase(): DaymarkDatabase =
        getRoomDatabase(Room.databaseBuilder<DaymarkDatabase>(context, dbFile.absolutePath))

    @Test
    fun savedPost_survivesClosingAndReopeningTheFile() = runTest {
        val first = openAppDatabase()
        RoomSavedPostRepository(first.savedPostDao(), now = { 5L }).save(
            Post(
                body = "Body",
                id = 42,
                reactions = Reactions(dislikes = 1, likes = 9),
                tags = listOf("crime"),
                title = "Kept after restart",
                userId = 3,
                views = 12,
            ),
        )
        first.close()

        val reopened = openAppDatabase()
        try {
            val saved = RoomSavedPostRepository(reopened.savedPostDao()).observeSavedPosts().first().single()
            assertEquals("Kept after restart", saved.title)
            assertEquals(listOf("crime"), saved.tags)
            assertEquals(12, saved.views)
        } finally {
            reopened.close()
        }
    }

    /** A file written with the v1 schema (Lab 9) is migrated to the current version on open. */
    @Test
    fun versionOneFile_isMigratedAndReadable() = runTest {
        BundledSQLiteDriver().open(dbFile.absolutePath).use { db ->
            V1_SCHEMA.forEach(db::execSQL)
            db.execSQL(
                "INSERT INTO saved_posts (id, title, body, user_id, saved_at) " +
                    "VALUES (1, 'From version 1', 'Body', 121, 1000)",
            )
            db.execSQL("INSERT INTO post_reactions (post_id, likes, dislikes) VALUES (1, 192, 25)")
            db.execSQL("INSERT INTO post_tags (id, post_id, name) VALUES (1, 1, 'history'), (2, 1, 'american')")
            db.execSQL("PRAGMA user_version = 1")
        }

        val database = openAppDatabase()
        try {
            val saved = RoomSavedPostRepository(database.savedPostDao()).observeSavedPosts().first().single()
            assertEquals("From version 1", saved.title)
            assertEquals(121, saved.userId)
            assertEquals(192, saved.likes)
            assertEquals(0, saved.views)
            assertEquals(listOf("american", "history"), saved.tags)
        } finally {
            database.close()
        }
    }

    private companion object {
        /** Copied from shared/schemas/.../1.json. */
        val V1_SCHEMA = listOf(
            "CREATE TABLE IF NOT EXISTS `saved_posts` (`id` INTEGER NOT NULL, `title` TEXT NOT NULL, " +
                "`body` TEXT NOT NULL, `user_id` INTEGER NOT NULL, `saved_at` INTEGER NOT NULL, PRIMARY KEY(`id`))",
            "CREATE TABLE IF NOT EXISTS `post_reactions` (`post_id` INTEGER NOT NULL, `likes` INTEGER NOT NULL, " +
                "`dislikes` INTEGER NOT NULL, PRIMARY KEY(`post_id`), FOREIGN KEY(`post_id`) " +
                "REFERENCES `saved_posts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
            "CREATE TABLE IF NOT EXISTS `post_tags` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`post_id` INTEGER NOT NULL, `name` TEXT NOT NULL, FOREIGN KEY(`post_id`) " +
                "REFERENCES `saved_posts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_post_tags_post_id_name` ON `post_tags` (`post_id`, `name`)",
            "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)",
            "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '05d542120356df6dedb046ad08d5735b')",
        )
    }
}
