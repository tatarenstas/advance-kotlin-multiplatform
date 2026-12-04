package ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.ObserveSavedPostsUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.RemoveSavedPostUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.SavedPost

internal sealed interface SavedPostsState {
    data object Loading : SavedPostsState
    data class Content(val posts: List<SavedPost>) : SavedPostsState
}

/** Second tab: shows the result of the SQL query over the local database. */
internal class SavedPostsViewModel(
    observeSavedPosts: ObserveSavedPostsUseCase,
    private val removeSavedPost: RemoveSavedPostUseCase,
) : ViewModel() {
    val state: StateFlow<SavedPostsState> = observeSavedPosts()
        .map<List<SavedPost>, SavedPostsState> { SavedPostsState.Content(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SavedPostsState.Loading)

    fun onRemove(postId: Int) {
        viewModelScope.launch { removeSavedPost(postId) }
    }
}
