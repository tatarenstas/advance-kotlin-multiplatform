package ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.Flow
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Post
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.posts.obtain.ObtainPostsPageUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.paging.PostsPagingSource

internal class PostsViewModel(
    obtainPostsPage: ObtainPostsPageUseCase,
) : ViewModel() {
    val posts: Flow<PagingData<Post>> = Pager(
        config = PagingConfig(
            pageSize = PAGE_SIZE,
            initialLoadSize = PAGE_SIZE,
            prefetchDistance = 3,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { PostsPagingSource(obtainPostsPage) },
    ).flow.cachedIn(viewModelScope)

    private companion object {
        const val PAGE_SIZE = 10
    }
}
