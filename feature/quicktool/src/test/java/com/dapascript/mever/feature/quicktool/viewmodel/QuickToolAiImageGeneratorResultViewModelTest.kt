package com.dapascript.mever.feature.quicktool.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.dapascript.mever.core.common.util.state.UiState
import com.dapascript.mever.core.data.model.local.ImageAiEntity
import com.dapascript.mever.core.data.repository.MeverRepository
import com.dapascript.mever.core.data.repository.SubscriptionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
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
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class QuickToolAiImageGeneratorResultViewModelTest {
    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    @Mock
    lateinit var repository: MeverRepository

    @Mock
    lateinit var subscriptionRepository: SubscriptionRepository

    private lateinit var viewModel: QuickToolAiImageGeneratorResultViewModel

    private val fakeImageAi = ImageAiEntity(
        imagesUrl = "https://example.com/fake_image.png",
        fileName = "fake_image.png"
    )

    /** Helper to reflectively get the backing _aiResponseState flow */
    @Suppress("UNCHECKED_CAST")
    private fun backingFlow(): MutableStateFlow<UiState<ImageAiEntity>> {
        val field = QuickToolAiImageGeneratorResultViewModel::class.java.getDeclaredField("_aiResponseState")
        field.isAccessible = true
        return field.get(viewModel) as MutableStateFlow<UiState<ImageAiEntity>>
    }

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)

        whenever(repository.getClickCount()).thenReturn(flowOf(0))
        whenever(repository.getAdsThreshold()).thenReturn(flowOf(3))
        whenever(subscriptionRepository.isProActive).thenReturn(MutableStateFlow(false))

        // Empty SavedStateHandle - args is lazy and only accessed when getImageAiGenerator() is called.
        // We test state directly via the backing flow, avoiding the toRoute() navigation internals.
        viewModel = QuickToolAiImageGeneratorResultViewModel(repository, subscriptionRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `aiResponseState is StateInitial by default`() {
        assertTrue(viewModel.aiResponseState.value is UiState.StateInitial)
    }

    @Test
    fun `aiResponseState emits StateLoading when set via backing flow`() = testScope.runTest {
        val states = mutableListOf<UiState<ImageAiEntity?>>()
        val job = launch { viewModel.aiResponseState.collect { states.add(it) } }
        backingFlow().value = UiState.StateLoading
        advanceUntilIdle()
        job.cancel()
        assertTrue(states.any { it is UiState.StateLoading })
    }

    @Test
    fun `aiResponseState emits StateSuccess when set via backing flow`() = testScope.runTest {
        val states = mutableListOf<UiState<ImageAiEntity?>>()
        val job = launch { viewModel.aiResponseState.collect { states.add(it) } }
        backingFlow().value = UiState.StateSuccess(fakeImageAi)
        advanceUntilIdle()
        job.cancel()
        assertTrue(states.any { it is UiState.StateSuccess })
        assertEquals(
            fakeImageAi,
            (states.first { it is UiState.StateSuccess } as UiState.StateSuccess).data)
    }

    @Test
    fun `aiResponseState emits StateFailed when set via backing flow`() = testScope.runTest {
        val states = mutableListOf<UiState<ImageAiEntity?>>()
        val job = launch { viewModel.aiResponseState.collect { states.add(it) } }
        backingFlow().value = UiState.StateFailed("AI error")
        advanceUntilIdle()
        job.cancel()
        assertTrue(states.any { it is UiState.StateFailed })
        assertEquals(
            "AI error",
            (states.first { it is UiState.StateFailed } as UiState.StateFailed).message)
    }

    @Test
    fun `startDownload does nothing when url is empty`() {
        viewModel.startDownload("", "fake_image.png")
        verify(repository, never()).download(any(), any(), any(), any())
    }

    @Test
    fun `startDownload does nothing when url is blank whitespace`() {
        viewModel.startDownload("   ", "fake_image.png")
        verify(repository, never()).download(any(), any(), any(), any())
    }

    @Test
    fun `startDownload calls repository download when url is valid`() {
        viewModel.startDownload("https://example.com/fake_image.png", "fake_image.png")
        verify(repository).download(
            url = "https://example.com/fake_image.png",
            fileName = "fake_image.png",
            tag = "AI",
            thumbnail = ""
        )
    }

    @Test
    fun `aiResponseState starts as StateInitial and is distinct from StateLoading`() {
        assertTrue(viewModel.aiResponseState.value !is UiState.StateLoading)
    }
}