package com.dapascript.mever.feature.quicktool.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.dapascript.mever.core.common.util.state.ApiState
import com.dapascript.mever.core.common.util.state.UiState
import com.dapascript.mever.core.data.model.local.ContentEntity
import com.dapascript.mever.core.data.repository.MeverRepository
import com.dapascript.mever.core.data.repository.SubscriptionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class QuickToolImageFinderViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    @Mock
    lateinit var repository: MeverRepository

    @Mock
    lateinit var subscriptionRepository: SubscriptionRepository

    private val fakeContents = listOf(
        ContentEntity(downloadUrl = "https://img1.jpg", status = true, id = "1"),
        ContentEntity(downloadUrl = "https://img2.jpg", status = true, id = "2")
    )

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
        // stub for init{} call in the ViewModel (DEBUG=false path uses empty string query)
        whenever(repository.getImageSearch(any())).thenReturn(
            flowOf(ApiState.Success(fakeContents))
        )
        whenever(subscriptionRepository.isProActive).thenReturn(MutableStateFlow(false))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `exploreResponseState is StateInitial before coroutines run`() {
        val vm = QuickToolImageFinderViewModel(repository, subscriptionRepository)
        assertTrue(vm.imageFinderResponseState.value is UiState.StateInitial)
    }

    @Test
    fun `getExploreContents emits StateSuccess on successful API response`() = runTest {
        whenever(repository.getImageSearch("nature")).thenReturn(
            flowOf(ApiState.Loading, ApiState.Success(fakeContents))
        )
        val vm = QuickToolImageFinderViewModel(repository, subscriptionRepository)
        val states = mutableListOf<UiState<List<ContentEntity>>>()
        val job = launch { vm.imageFinderResponseState.collect { states.add(it) } }
        vm.getImageFinderSearch("nature")
        advanceUntilIdle()
        job.cancel()
        assertTrue(states.any { it is UiState.StateSuccess })
        assertEquals(
            fakeContents,
            (states.first { it is UiState.StateSuccess } as UiState.StateSuccess).data
        )
    }

    @Test
    fun `getExploreContents emits StateFailed on error response`() = runTest {
        whenever(repository.getImageSearch("fail")).thenReturn(
            flowOf(ApiState.Error(Throwable("Network error")))
        )
        val vm = QuickToolImageFinderViewModel(repository, subscriptionRepository)
        val states = mutableListOf<UiState<List<ContentEntity>>>()
        val job = launch { vm.imageFinderResponseState.collect { states.add(it) } }
        vm.getImageFinderSearch("fail")
        advanceUntilIdle()
        job.cancel()
        assertTrue(states.any { it is UiState.StateFailed })
        assertEquals(
            "Network error",
            (states.first { it is UiState.StateFailed } as UiState.StateFailed).message
        )
    }

    @Test
    fun `getExploreContents emits StateLoading on loading response`() = runTest {
        whenever(repository.getImageSearch("tech")).thenReturn(
            flowOf(ApiState.Loading)
        )
        val vm = QuickToolImageFinderViewModel(repository, subscriptionRepository)
        vm.getImageFinderSearch("tech")
        advanceUntilIdle()
        assertTrue(vm.imageFinderResponseState.value is UiState.StateLoading)
    }

    @Test
    fun `query default value is empty string`() {
        val vm = QuickToolImageFinderViewModel(repository, subscriptionRepository)
        assertEquals("", vm.query)
    }

    @Test
    fun `query can be updated`() {
        val vm = QuickToolImageFinderViewModel(repository, subscriptionRepository)
        vm.query = "wallpaper"
        assertEquals("wallpaper", vm.query)
    }
}