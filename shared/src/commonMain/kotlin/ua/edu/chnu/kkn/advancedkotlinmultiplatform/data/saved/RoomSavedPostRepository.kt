package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved

import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.dao.SavedPostDao
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Post
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.SavedPost
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.SavedPostRepository

@OptIn(ExperimentalTime::class)
internal class RoomSavedPostRepository(
    private val savedPostDao: SavedPostDao,
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : SavedPostRepository {

    override fun observeSavedPostIds(): Flow<Set<Int>> =
        savedPostDao.observeSavedIds().map { it.toSet() }

    override fun observeSavedPosts(): Flow<List<SavedPost>> =
        savedPostDao.observeSavedPostDetails().map { rows -> rows.map { it.toDomain() } }

    override suspend fun save(post: Post) {
        savedPostDao.savePost(
            post = post.toSavedPostEntity(savedAt = now()),
            reactions = post.toReactionsEntity(),
            tagNames = post.toTagNames(),
        )
    }

    override suspend fun remove(postId: Int) {
        savedPostDao.deleteById(postId)
    }
}
