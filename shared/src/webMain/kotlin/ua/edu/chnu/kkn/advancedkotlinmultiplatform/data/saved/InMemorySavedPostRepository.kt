package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved

import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Post
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.SavedPost
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.SavedPostRepository

/**
 * Browser fallback: the bundled SQLite driver used by Room is not available for JS/Wasm,
 * so on the web saved posts only live for the current page session.
 */
internal class InMemorySavedPostRepository : SavedPostRepository {
    private val posts = MutableStateFlow<Map<Int, SavedPost>>(emptyMap())

    override fun observeSavedPostIds(): Flow<Set<Int>> = posts.map { it.keys }

    override fun observeSavedPosts(): Flow<List<SavedPost>> =
        posts.map { it.values.sortedByDescending(SavedPost::savedAt) }

    @OptIn(ExperimentalTime::class)
    override suspend fun save(post: Post) {
        val saved = SavedPost(
            id = post.id,
            title = post.title,
            body = post.body,
            userId = post.userId,
            likes = post.reactions.likes,
            dislikes = post.reactions.dislikes,
            views = post.views,
            tags = post.tags.distinct().sorted(),
            savedAt = Clock.System.now().toEpochMilliseconds(),
        )
        posts.update { it + (post.id to saved) }
    }

    override suspend fun remove(postId: Int) {
        posts.update { it - postId }
    }
}
