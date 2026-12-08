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
import androidx.paging.testing.asSnapshot
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.launch
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.saved.toSavedPost
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.posts.obtain.ObtainPostsPageUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.ObserveSavedPostIdsUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.saved.ToggleSavedPostUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.fakes.FakePostRepository
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.fakes.FakeSavedPostRepository
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.fakes.testPost
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.PostsViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class PostsViewModelTest {
    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val postRepository = FakePostRepository(total = 25)
    private val savedRepository = FakeSavedPostRepository()

    private fun viewModel() = PostsViewModel(
        obtainPostsPage = ObtainPostsPageUseCase(postRepository),
        observeSavedPostIds = ObserveSavedPostIdsUseCase(savedRepository),
        toggleSavedPost = ToggleSavedPostUseCase(savedRepository),
    )

    @Test
    fun posts_firstSnapshotIsTheFirstApiPage() = runTest {
        val items = viewModel().posts.asSnapshot()

        assertEquals((1..10).toList(), items.map { it.id })
        assertEquals(10 to 0, postRepository.pageRequests.first())
    }

    @Test
    fun posts_scrollingLoadsFollowingPagesUntilTheEnd() = runTest {
        val items = viewModel().posts.asSnapshot { appendScrollWhile { true } }

        assertEquals((1..25).toList(), items.map { it.id })
        assertEquals(listOf(0, 10, 20), postRepository.pageRequests.map { it.second })
    }

    @Test
    fun savedPostIds_reflectWhatIsAlreadyInTheDatabase() = runTest {
        savedRepository.posts.value = listOf(testPost(3).toSavedPost(1L), testPost(8).toSavedPost(2L))
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.savedPostIds.collect {} }

        assertEquals(setOf(3, 8), vm.savedPostIds.value)
    }

    @Test
    fun toggle_unsavedPostIsSavedAndIconStateUpdates() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.savedPostIds.collect {} }

        vm.onToggleSaved(testPost(5))

        assertEquals(listOf(5), savedRepository.saveCalls.map { it.id })
        assertTrue(savedRepository.removeCalls.isEmpty())
        assertEquals(setOf(5), vm.savedPostIds.value)
    }

    @Test
    fun toggle_savedPostIsRemoved() = runTest {
        savedRepository.posts.value = listOf(testPost(5).toSavedPost(1L))
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.savedPostIds.collect {} }

        vm.onToggleSaved(testPost(5))

        assertEquals(listOf(5), savedRepository.removeCalls)
        assertTrue(savedRepository.saveCalls.isEmpty())
        assertEquals(emptySet(), vm.savedPostIds.value)
    }
}
