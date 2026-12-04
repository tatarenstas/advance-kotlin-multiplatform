package ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.posts.model.responses.Post
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.posts.obtain.ObtainPostsPageUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.ObserveSavedPostIdsUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.ToggleSavedPostUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.paging.PostsPagingSource

internal class PostsViewModel(
    obtainPostsPage: ObtainPostsPageUseCase,
    observeSavedPostIds: ObserveSavedPostIdsUseCase,
    private val toggleSavedPost: ToggleSavedPostUseCase,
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

    /** Ids stored in the database; the feed compares each post against it to pick the icon. */
    val savedPostIds: StateFlow<Set<Int>> = observeSavedPostIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    fun onToggleSaved(post: Post) {
        viewModelScope.launch {
            toggleSavedPost(post, isSaved = post.id in savedPostIds.value)
        }
    }

    private companion object {
        const val PAGE_SIZE = 10
    }
}
