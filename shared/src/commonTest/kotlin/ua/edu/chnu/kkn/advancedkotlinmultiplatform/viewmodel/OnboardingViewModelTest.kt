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
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.domain.onboarding.CompleteOnboardingUseCase
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.fakes.FakeOnboardingRepository
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.OnboardingAction
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.OnboardingEvent
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.presentation.OnboardingViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {
    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun complete_savesFlagAndEmitsCompleted() = runTest {
        val repository = FakeOnboardingRepository()
        val vm = OnboardingViewModel(CompleteOnboardingUseCase(repository))

        vm.onAction(OnboardingAction.Complete)

        assertTrue(repository.completed)
        assertEquals(OnboardingEvent.Completed, vm.events.first())
        assertFalse(vm.state.value.isCompleting)
    }

    @Test
    fun complete_secondTapWhileSavingIsIgnored() = runTest {
        val gate = CompletableDeferred<Unit>()
        val repository = FakeOnboardingRepository(gate = gate)
        val vm = OnboardingViewModel(CompleteOnboardingUseCase(repository))

        vm.onAction(OnboardingAction.Complete)
        assertTrue(vm.state.value.isCompleting)
        vm.onAction(OnboardingAction.Complete)

        gate.complete(Unit)
        assertEquals(1, repository.completeCalls)
        assertFalse(vm.state.value.isCompleting)
    }
}
