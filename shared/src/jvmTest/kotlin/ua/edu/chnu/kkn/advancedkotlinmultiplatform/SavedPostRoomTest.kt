package ua.edu.chnu.kkn.advancedkotlinmultiplatform

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.DaymarkDatabase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Post
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Reactions
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved.RoomSavedPostRepository
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.ToggleSavedPostUseCase

class SavedPostRoomTest {
    private lateinit var database: DaymarkDatabase

    @BeforeTest
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder<DaymarkDatabase>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }

    @AfterTest
    fun tearDown() = database.close()

    private val post = Post(
        body = "Body",
        id = 7,
        reactions = Reactions(dislikes = 2, likes = 40),
        tags = listOf("history", "love", "history"),
        title = "Title",
        userId = 3,
        views = 100,
    )

    @Test
    fun savingStoresPostWithOneToOneAndOneToManyRelations() = runBlocking {
        RoomSavedPostRepository(database.savedPostDao()).save(post)
        val dao = database.savedPostDao()

        val withReactions = dao.observeSavedPostWithReactions().first().single()
        assertEquals(40, withReactions.reactions?.likes)
        assertEquals(2, withReactions.reactions?.dislikes)

        val withTags = dao.observeSavedPostWithTagsList().first().single()
        assertEquals(listOf("history", "love"), withTags.tags.map { it.tag.name }.sorted())
    }

    @Test
    fun secondToggleDeletesPostAndCascadesChildRows() = runBlocking {
        val repository = RoomSavedPostRepository(database.savedPostDao())
        val toggle = ToggleSavedPostUseCase(repository)

        toggle(post, isSaved = false)
        assertEquals(setOf(7), repository.observeSavedPostIds().first())

        toggle(post, isSaved = true)
        assertTrue(repository.observeSavedPostIds().first().isEmpty())
        assertTrue(database.postReactionsDao().observeAll().first().isEmpty())
        assertTrue(database.postTagDao().observeAll().first().isEmpty())
    }
}
