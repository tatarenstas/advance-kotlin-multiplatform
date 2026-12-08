package ua.edu.chnu.kkn.advancedkotlinmultiplatform.mappers

import kotlin.test.Test
import kotlin.test.assertEquals
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.PostReactionsEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.PostTagEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.SavedPostEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.TagEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.relation.PostTagWithName
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.relation.SavedPostDetails
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved.toDomain
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved.toReactionsEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved.toSavedPost
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved.toSavedPostEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved.toTagNames
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.SavedPost
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.fakes.testPost

class SavedPostMappersTest {
    private val post = testPost(id = 7, tags = listOf("love", "history"), likes = 40, dislikes = 2, views = 305)

    @Test
    fun postToEntity_mapsUserIdToAuthorIdAndKeepsViews() {
        assertEquals(
            SavedPostEntity(id = 7, title = "Title 7", body = "Body 7", authorId = 70, savedAt = 1234L, views = 305),
            post.toSavedPostEntity(savedAt = 1234L),
        )
    }

    @Test
    fun postToReactionsEntity_usesPostIdAsKey() {
        assertEquals(PostReactionsEntity(postId = 7, likes = 40, dislikes = 2), post.toReactionsEntity())
    }

    @Test
    fun postToTagNames_trimsDropsBlanksAndDuplicatesKeepingOrder() {
        val messy = testPost(id = 1, tags = listOf(" crime ", "history", "", "crime", "  ", "history"))

        assertEquals(listOf("crime", "history"), messy.toTagNames())
    }

    @Test
    fun postToTagNames_emptyListStaysEmpty() {
        assertEquals(emptyList(), testPost(id = 1, tags = emptyList()).toTagNames())
    }

    @Test
    fun detailsToDomain_flattensRelationsAndSortsTags() {
        val details = SavedPostDetails(
            post = SavedPostEntity(id = 7, title = "T", body = "B", authorId = 70, savedAt = 99L, views = 5),
            reactions = PostReactionsEntity(postId = 7, likes = 40, dislikes = 2),
            tags = listOf(
                PostTagWithName(PostTagEntity(id = 1, postId = 7, tagId = 2), TagEntity(id = 2, name = "love")),
                PostTagWithName(PostTagEntity(id = 2, postId = 7, tagId = 1), TagEntity(id = 1, name = "history")),
            ),
        )

        assertEquals(
            SavedPost(
                id = 7, title = "T", body = "B", userId = 70, likes = 40, dislikes = 2,
                views = 5, tags = listOf("history", "love"), savedAt = 99L,
            ),
            details.toDomain(),
        )
    }

    @Test
    fun detailsToDomain_missingReactionsBecomeZero() {
        val details = SavedPostDetails(
            post = SavedPostEntity(id = 1, title = "T", body = "B", authorId = 2, savedAt = 0L),
            reactions = null,
            tags = emptyList(),
        )

        val domain = details.toDomain()
        assertEquals(0, domain.likes)
        assertEquals(0, domain.dislikes)
        assertEquals(0, domain.views)
        assertEquals(emptyList(), domain.tags)
    }

    @Test
    fun postToSavedPost_matchesTheDatabaseRoundTrip() {
        val direct = post.toSavedPost(savedAt = 1234L)
        val viaRows = SavedPostDetails(
            post = post.toSavedPostEntity(savedAt = 1234L),
            reactions = post.toReactionsEntity(),
            tags = post.toTagNames().mapIndexed { index, name ->
                PostTagWithName(PostTagEntity(id = index + 1L, postId = 7, tagId = index + 1L), TagEntity(index + 1L, name))
            },
        ).toDomain()

        assertEquals(viaRows, direct)
    }
}
