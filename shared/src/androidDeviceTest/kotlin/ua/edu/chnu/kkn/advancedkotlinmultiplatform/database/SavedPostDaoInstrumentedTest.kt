package ua.edu.chnu.kkn.advancedkotlinmultiplatform.database

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.DaymarkDatabase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.PostReactionsEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.SavedPostEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved.RoomSavedPostRepository
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved.toReactionsEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved.toSavedPostEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved.toTagNames
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Post
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Reactions
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.ToggleSavedPostUseCase

/** Runs the real Room DAOs against SQLite on an Android device or emulator. */
@RunWith(AndroidJUnit4::class)
class SavedPostDaoInstrumentedTest {
    private lateinit var database: DaymarkDatabase

    private val post = post(id = 7, tags = listOf("history", "love"))

    @Before
    fun createDatabase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder<DaymarkDatabase>(context)
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }

    @After
    fun closeDatabase() = database.close()

    private suspend fun save(post: Post) = database.savedPostDao().savePost(
        post = post.toSavedPostEntity(savedAt = post.id.toLong()),
        reactions = post.toReactionsEntity(),
        tagNames = post.toTagNames(),
    )

    @Test
    fun savePost_storesPostWithOneToOneReactions() = runTest {
        save(post)

        val row = database.savedPostDao().observeSavedPostWithReactions().first().single()
        assertEquals(SavedPostEntity(7, "Title 7", "Body 7", authorId = 70, savedAt = 7L, views = 300), row.post)
        assertEquals(PostReactionsEntity(postId = 7, likes = 40, dislikes = 2), row.reactions)
    }

    @Test
    fun savePost_storesOneToManyTags() = runTest {
        save(post)

        val row = database.savedPostDao().observeSavedPostWithTagsList().first().single()
        assertEquals(listOf("history", "love"), row.tags.map { it.tag.name }.sorted())
        assertTrue(row.tags.all { it.link.postId == 7 })
    }

    @Test
    fun sameTagOnTwoPosts_pointsToOneTagRow() = runTest {
        save(post)
        save(post(id = 8, tags = listOf("history")))

        val links = database.postTagDao().observeAll().first()
        val historyIds = database.savedPostDao().observeSavedPostWithTagsList().first()
            .flatMap { it.tags }.filter { it.tag.name == "history" }.map { it.link.tagId }.toSet()
        assertEquals(3, links.size)
        assertEquals(1, historyIds.size)
    }

    @Test
    fun savingTheSamePostAgain_doesNotDuplicateRows() = runTest {
        save(post)
        save(post)

        assertEquals(listOf(7), database.savedPostDao().observeSavedIds().first())
        assertEquals(1, database.postReactionsDao().observeAll().first().size)
        assertEquals(2, database.postTagDao().observeAll().first().size)
    }

    @Test
    fun deleteById_cascadesToReactionsAndTags() = runTest {
        save(post)
        save(post(id = 8))

        database.savedPostDao().deleteById(7)

        assertEquals(listOf(8), database.savedPostDao().observeSavedIds().first())
        assertEquals(listOf(8), database.postReactionsDao().observeAll().first().map { it.postId })
        assertTrue(database.postTagDao().observeAll().first().all { it.postId == 8 })
    }

    @Test
    fun reactionsDao_updateAndDelete() = runTest {
        save(post)
        val reactions = database.postReactionsDao()

        reactions.update(PostReactionsEntity(postId = 7, likes = 99, dislikes = 0))
        assertEquals(99, reactions.observeAll().first().single().likes)

        reactions.deleteById(7)
        assertNull(database.savedPostDao().observeSavedPostWithReactions().first().single().reactions)
    }

    @Test
    fun tagDao_deleteByIdRemovesOnlyThatLink() = runTest {
        save(post)
        val tags = database.postTagDao()
        val first = tags.observeByPostId(7).first().first()

        tags.deleteById(first.id)

        assertEquals(1, tags.observeByPostId(7).first().size)
    }

    @Test
    fun observeAll_ordersNewestSavedFirst() = runTest {
        save(post(id = 1))
        save(post(id = 3))
        save(post(id = 2))

        assertEquals(listOf(3, 2, 1), database.savedPostDao().observeAll().first().map { it.id })
    }

    @Test
    fun repositoryToggle_savesThenDeletes() = runTest {
        val repository = RoomSavedPostRepository(database.savedPostDao(), now = { 1L })
        val toggle = ToggleSavedPostUseCase(repository)

        toggle(post, isSaved = false)
        val saved = repository.observeSavedPosts().first().single()
        assertEquals(listOf("history", "love"), saved.tags)
        assertEquals(300, saved.views)

        toggle(post, isSaved = true)
        assertTrue(repository.observeSavedPostIds().first().isEmpty())
    }

    private companion object {
        fun post(id: Int, tags: List<String> = listOf("history", "love")) = Post(
            body = "Body $id",
            id = id,
            reactions = Reactions(dislikes = 2, likes = 40),
            tags = tags,
            title = "Title $id",
            userId = id * 10,
            views = 300,
        )
    }
}
