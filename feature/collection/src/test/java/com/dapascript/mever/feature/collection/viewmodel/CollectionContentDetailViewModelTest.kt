package com.dapascript.mever.feature.collection.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.dapascript.mever.core.data.repository.MeverRepository
import com.dapascript.mever.core.data.source.local.MeverDataStore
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
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class CollectionContentDetailViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    @Mock
    lateinit var repository: MeverRepository

    @Mock
    lateinit var subscriptionRepository: SubscriptionRepository

    private lateinit var viewModel: CollectionContentDetailViewModel

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)

        whenever(repository.getPreference(MeverDataStore.KEY_PIP, true)).thenReturn(flowOf(true))
        whenever(repository.getClickCount()).thenReturn(flowOf(1))
        whenever(repository.getAdsThreshold()).thenReturn(flowOf(3))
        whenever(subscriptionRepository.isProActive).thenReturn(MutableStateFlow(false))

        viewModel = CollectionContentDetailViewModel(repository, subscriptionRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `isPipEnabled initial value is true`() = runTest {
        advanceUntilIdle()
        assertTrue(viewModel.isPipEnabled.value)
    }

    @Test
    fun `getButtonClickCount collects value from dataStore`() = runTest {
        val values = mutableListOf<Int>()
        val job = launch { viewModel.getButtonClickCount.collect { values.add(it) } }
        advanceUntilIdle()
        assertTrue(values.contains(1))
        job.cancel()
    }

    @Test
    fun `adsThreshold initial value is 3`() = runTest {
        advanceUntilIdle()
        assertEquals(3, viewModel.adsThreshold.value)
    }

    @Test
    fun `incrementClickCount calls repository incrementClickCount`() = runTest {
        viewModel.incrementClickCount()
        advanceUntilIdle()
        verify(repository).incrementClickCount()
    }
}