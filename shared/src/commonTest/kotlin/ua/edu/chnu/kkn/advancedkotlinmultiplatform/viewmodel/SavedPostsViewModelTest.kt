package ua.edu.chnu.kkn.advancedkotlinmultiplatform.viewmodel

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.assertEquals
import kotlinx.coroutines.launch
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved.toSavedPost
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.ObserveSavedPostsUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.RemoveSavedPostUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.fakes.FakeSavedPostRepository
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.fakes.testPost
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.SavedPostsState
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.SavedPostsViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class SavedPostsViewModelTest {
    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val first = testPost(1).toSavedPost(1L)
    private val second = testPost(2).toSavedPost(2L)
    private val repository = FakeSavedPostRepository(initial = listOf(first, second))

    private fun viewModel() = SavedPostsViewModel(
        observeSavedPosts = ObserveSavedPostsUseCase(repository),
        removeSavedPost = RemoveSavedPostUseCase(repository),
    )

    @Test
    fun state_isLoadingUntilTheQueryIsCollected() {
        assertEquals(SavedPostsState.Loading, viewModel().state.value)
    }

    @Test
    fun state_showsDatabaseRows() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }

        assertEquals(SavedPostsState.Content(listOf(first, second)), vm.state.value)
    }

    @Test
    fun state_followsDatabaseChanges() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }

        repository.posts.value = emptyList()

        assertEquals(SavedPostsState.Content(emptyList()), vm.state.value)
    }

    @Test
    fun onRemove_deletesThatPost() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }

        vm.onRemove(1)

        assertEquals(listOf(1), repository.removeCalls)
        assertEquals(SavedPostsState.Content(listOf(second)), vm.state.value)
    }
}
