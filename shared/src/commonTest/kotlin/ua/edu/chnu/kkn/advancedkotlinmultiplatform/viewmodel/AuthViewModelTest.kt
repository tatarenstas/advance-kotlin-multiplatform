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
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.common.Result
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.auth.login.LoginUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.fakes.FakeAuthRepository
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.AuthAction
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.AuthEvent
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.AuthViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {
    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val repository = FakeAuthRepository()
    private fun viewModel() = AuthViewModel(LoginUseCase(repository))

    private fun AuthViewModel.typeCredentials(username: String, password: String) {
        onAction(AuthAction.UsernameChanged(username))
        onAction(AuthAction.PasswordChanged(password))
    }

    @Test
    fun typing_updatesState() {
        val vm = viewModel()
        vm.typeCredentials("emilys", "secret1")

        assertEquals("emilys", vm.state.value.username)
        assertEquals("secret1", vm.state.value.password)
    }

    @Test
    fun submit_emptyFormShowsBothErrorsAndDoesNotCallApi() {
        val vm = viewModel()
        vm.onAction(AuthAction.Submit)

        assertEquals("Enter a username", vm.state.value.usernameError)
        assertEquals("Enter a password", vm.state.value.passwordError)
        assertTrue(repository.loginCalls.isEmpty())
    }

    @Test
    fun submit_shortPasswordIsRejected() {
        val vm = viewModel()
        vm.typeCredentials("emilys", "12345")
        vm.onAction(AuthAction.Submit)

        assertNull(vm.state.value.usernameError)
        assertEquals("Password must contain at least 6 characters", vm.state.value.passwordError)
        assertTrue(repository.loginCalls.isEmpty())
    }

    @Test
    fun typing_clearsTheErrorOfThatField() {
        val vm = viewModel()
        vm.onAction(AuthAction.Submit)
        vm.onAction(AuthAction.UsernameChanged("e"))

        assertNull(vm.state.value.usernameError)
        assertEquals("Enter a password", vm.state.value.passwordError)
    }

    @Test
    fun submit_successTrimsUsernameAndEmitsAuthenticated() = runTest {
        val vm = viewModel()
        vm.typeCredentials("  emilys ", "emilyspass")
        vm.onAction(AuthAction.Submit)

        assertEquals(listOf("emilys" to "emilyspass"), repository.loginCalls)
        assertEquals(AuthEvent.Authenticated, vm.events.first())
        assertFalse(vm.state.value.isLoading)
    }

    @Test
    fun submit_failureEmitsErrorMessage() = runTest {
        repository.loginResult = Result.Failure("Invalid credentials")
        val vm = viewModel()
        vm.typeCredentials("emilys", "wrongpass")
        vm.onAction(AuthAction.Submit)

        assertEquals(AuthEvent.ShowError("Invalid credentials"), vm.events.first())
        assertFalse(vm.state.value.isLoading)
    }
}
