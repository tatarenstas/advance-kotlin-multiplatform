package ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved

import kotlinx.coroutines.flow.Flow
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Post

/** Ids of everything in the database, used to draw filled/outlined bookmark icons in the feed. */
internal class ObserveSavedPostIdsUseCase(private val repository: SavedPostRepository) {
    operator fun invoke(): Flow<Set<Int>> = repository.observeSavedPostIds()
}

internal class ObserveSavedPostsUseCase(private val repository: SavedPostRepository) {
    operator fun invoke(): Flow<List<SavedPost>> = repository.observeSavedPosts()
}

/** First tap stores the post, the next tap deletes it again. */
internal class ToggleSavedPostUseCase(private val repository: SavedPostRepository) {
    suspend operator fun invoke(post: Post, isSaved: Boolean) {
        if (isSaved) repository.remove(post.id) else repository.save(post)
    }
}

internal class RemoveSavedPostUseCase(private val repository: SavedPostRepository) {
    suspend operator fun invoke(postId: Int) = repository.remove(postId)
}
