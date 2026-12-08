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
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.auth.session.IsAuthenticatedUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.onboarding.HasCompletedOnboardingUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.fakes.FakeAuthRepository
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.fakes.FakeOnboardingRepository
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.AppRoute
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.StartViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class StartViewModelTest {
    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val onboarding = FakeOnboardingRepository()
    private val auth = FakeAuthRepository()

    private fun viewModel() = StartViewModel(
        hasCompletedOnboarding = HasCompletedOnboardingUseCase(onboarding),
        isAuthenticated = IsAuthenticatedUseCase(auth),
    )

    @Test
    fun firstLaunch_goesToOnboarding() {
        auth.authenticated = true
        assertEquals(AppRoute.Onboarding, viewModel().route.value)
    }

    @Test
    fun onboardedWithoutToken_goesToSignIn() {
        onboarding.completed = true
        assertEquals(AppRoute.SignIn, viewModel().route.value)
    }

    @Test
    fun onboardedAndSignedIn_goesToHome() {
        onboarding.completed = true
        auth.authenticated = true
        assertEquals(AppRoute.Home, viewModel().route.value)
    }

    @Test
    fun refresh_recalculatesRoute() = runTest {
        val vm = viewModel()
        onboarding.completed = true
        auth.authenticated = true

        vm.refreshStartRoute()

        assertEquals(AppRoute.Home, vm.route.value)
    }
}
