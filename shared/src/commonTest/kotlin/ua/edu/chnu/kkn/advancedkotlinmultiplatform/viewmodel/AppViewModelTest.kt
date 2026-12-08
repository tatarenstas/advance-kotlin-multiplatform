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
import kotlin.test.assertFalse
import kotlinx.coroutines.flow.first
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.common.Result
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.auth.login.LoginUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.posts.create.CreatePostUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.posts.edit.EditPostUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.posts.obtain.ObtainPostsUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.posts.remove.RemovePostUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.fakes.FakeAuthRepository
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.fakes.FakePostRepository
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.AppAction
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.AppEvent
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.AppViewModel

/** The earlier API demo screen (Lab 3). */
@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest {
    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val posts = FakePostRepository()
    private val auth = FakeAuthRepository()

    private fun viewModel() = AppViewModel(
        createPostUseCase = CreatePostUseCase(posts),
        editPostUseCase = EditPostUseCase(posts),
        obtainPostsUseCase = ObtainPostsUseCase(posts),
        removePostUseCase = RemovePostUseCase(posts),
        loginUseCase = LoginUseCase(auth),
    )

    @Test
    fun init_fetchesPostsIntoState() {
        val vm = viewModel()

        assertEquals(listOf(1, 2, 3), vm.state.value.posts.map { it.id })
        assertFalse(vm.state.value.isProgressVisible)
    }

    @Test
    fun update_editsTheFirstPost() {
        val vm = viewModel()
        vm.onAction(AppAction.OnUpdatePost)

        assertEquals("Updated body", posts.updatedPosts.single().body)
        assertEquals(1, posts.updatedPosts.single().id)
        assertEquals("updated 1", vm.state.value.result)
    }

    @Test
    fun delete_removesTheFirstPost() {
        val vm = viewModel()
        vm.onAction(AppAction.OnDeletePost)

        assertEquals(listOf(1), posts.deletedIds)
    }

    @Test
    fun fetchFailure_emitsSnackbarEvent() = runTest {
        posts.allPostsResult = Result.Failure("No connection")
        val vm = viewModel()

        assertEquals(AppEvent.ShowErrorSnackbar("No connection"), vm.events.first())
    }

    @Test
    fun deleteWithoutPosts_emitsSnackbarEvent() = runTest {
        posts.allPostsResult = Result.Failure("No connection")
        val vm = viewModel()
        vm.events.first()

        vm.onAction(AppAction.OnDeletePost)

        assertEquals(AppEvent.ShowErrorSnackbar("Fetch posts before deleting one"), vm.events.first())
    }
}
