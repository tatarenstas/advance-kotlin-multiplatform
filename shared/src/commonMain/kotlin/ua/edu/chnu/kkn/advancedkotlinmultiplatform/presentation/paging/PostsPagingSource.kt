package ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import co.touchlab.kermit.Logger
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.common.Result
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Post
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.posts.obtain.ObtainPostsPageUseCase

internal class PostsPagingSource(
    private val obtainPostsPage: ObtainPostsPageUseCase,
) : PagingSource<Int, Post>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Post> {
        val skip = params.key ?: FIRST_PAGE_OFFSET
        Logger.withTag("PostsPaging").d { "Loading posts: skip=$skip, limit=${params.loadSize}" }

        return when (val result = obtainPostsPage(limit = params.loadSize, skip = skip)) {
            is Result.Success -> {
                val page = result.data
                val nextSkip = page.skip + page.posts.size
                LoadResult.Page(
                    data = page.posts,
                    prevKey = if (skip == FIRST_PAGE_OFFSET) null else maxOf(FIRST_PAGE_OFFSET, skip - params.loadSize),
                    nextKey = if (page.posts.isEmpty() || nextSkip >= page.total) null else nextSkip,
                )
            }
            is Result.Failure -> LoadResult.Error(PostsLoadException(result.errorMessage))
        }
    }

    // A refresh deliberately starts at offset 0, as required by the task.
    override fun getRefreshKey(state: PagingState<Int, Post>): Int? = null

    private companion object {
        const val FIRST_PAGE_OFFSET = 0
    }
}

internal class PostsLoadException(message: String) : Exception(message)
