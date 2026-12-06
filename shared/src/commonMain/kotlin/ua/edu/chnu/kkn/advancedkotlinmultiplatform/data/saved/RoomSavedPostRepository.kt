package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved

import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.dao.SavedPostDao
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.PostReactionsEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.PostTagEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.SavedPostEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.relation.SavedPostDetails
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Post
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.SavedPost
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.SavedPostRepository

internal class RoomSavedPostRepository(
    private val savedPostDao: SavedPostDao,
) : SavedPostRepository {

    override fun observeSavedPostIds(): Flow<Set<Int>> =
        savedPostDao.observeSavedIds().map { it.toSet() }

    override fun observeSavedPosts(): Flow<List<SavedPost>> =
        savedPostDao.observeSavedPostDetails().map { rows -> rows.map { it.toDomain() } }

    @OptIn(ExperimentalTime::class)
    override suspend fun save(post: Post) {
        savedPostDao.savePost(
            post = SavedPostEntity(
                id = post.id,
                title = post.title,
                body = post.body,
                authorId = post.userId,
                savedAt = Clock.System.now().toEpochMilliseconds(),
                views = post.views,
            ),
            reactions = PostReactionsEntity(
                postId = post.id,
                likes = post.reactions.likes,
                dislikes = post.reactions.dislikes,
            ),
            tags = post.tags.distinct().map { PostTagEntity(postId = post.id, name = it) },
        )
    }

    override suspend fun remove(postId: Int) {
        savedPostDao.deleteById(postId)
    }
}

private fun SavedPostDetails.toDomain() = SavedPost(
    id = post.id,
    title = post.title,
    body = post.body,
    userId = post.authorId,
    likes = reactions?.likes ?: 0,
    dislikes = reactions?.dislikes ?: 0,
    views = post.views,
    tags = tags.map { it.name }.sorted(),
    savedAt = post.savedAt,
)
