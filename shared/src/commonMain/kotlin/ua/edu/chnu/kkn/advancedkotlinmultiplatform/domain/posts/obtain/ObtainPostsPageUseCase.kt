package ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.posts.obtain

import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.common.Result
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Posts
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.posts.PostRepository

/** Loads one server page; pagination mechanics stay in the presentation PagingSource. */
internal class ObtainPostsPageUseCase(
    private val postRepository: PostRepository,
) {
    suspend operator fun invoke(limit: Int, skip: Int): Result<Posts> =
        postRepository.getPosts(limit = limit, skip = skip)
}
