package ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved

import kotlinx.coroutines.flow.Flow
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Post

internal interface SavedPostRepository {
    fun observeSavedPostIds(): Flow<Set<Int>>
    fun observeSavedPosts(): Flow<List<SavedPost>>
    suspend fun save(post: Post)
    suspend fun remove(postId: Int)
}
