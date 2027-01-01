package com.dapascript.mever.feature.quicktool.viewmodel

import android.content.Context
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.util.MediaInspectInfo
import com.dapascript.mever.core.common.util.MediaKind
import com.dapascript.mever.core.common.util.MediaOptimizerEngine
import com.dapascript.mever.core.common.util.MediaOptimizerProcessor
import com.dapascript.mever.core.common.util.OptimizationPreset
import com.dapascript.mever.core.common.util.OptimizationResult
import com.dapascript.mever.core.common.util.storage.DownloadLocation
import com.dapascript.mever.core.data.repository.MeverRepository
import com.dapascript.mever.core.data.repository.SubscriptionRepository
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolMediaOptimizerAttr.MediaOptimizationState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class QuickToolMediaOptimizerViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    @Mock
    lateinit var context: Context

    @Mock
    lateinit var repository: MeverRepository

    @Mock
    lateinit var subscriptionRepository: SubscriptionRepository

    private lateinit var viewModel: QuickToolMediaOptimizerViewModel

    private val sampleVideoInfo = MediaInspectInfo(
        uri = "content://media/video/1",
        fileName = "reel_1080p.mp4",
        mediaKind = MediaKind.VIDEO,
        mimeType = "video/mp4",
        width = 1080,
        height = 1920,
        durationMs = 30_000L,
        fileSizeBytes = 32L * 1024L * 1024L,
        videoBitrate = 8_500_000,
        videoCodecLabel = "HEVC",
        thumbnail = null
    )

    private val samplePhotoInfo = MediaInspectInfo(
        uri = "content://media/photo/1",
        fileName = "photo_4k.jpg",
        mediaKind = MediaKind.PHOTO,
        mimeType = "image/jpeg",
        width = 3000,
        height = 4000,
        durationMs = 0L,
        fileSizeBytes = 5L * 1024L * 1024L,
        videoBitrate = 0,
        videoCodecLabel = "JPEG",
        thumbnail = null
    )

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
        whenever(repository.observeDownloadLocation()).thenReturn(flowOf(DownloadLocation()))
        whenever(subscriptionRepository.isProActive).thenReturn(MutableStateFlow(true))
        whenever(context.getString(R.string.invalid_media_error)).thenReturn("Invalid media")
        whenever(context.getString(R.string.optimization_failed)).thenReturn("Optimization failed")
        viewModel = QuickToolMediaOptimizerViewModel(context, repository, subscriptionRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is idle with Balanced preset`() {
        val state = viewModel.uiState.value
        assertNull(state.selectedMedia)
        assertFalse(state.isInspecting)
        assertEquals(OptimizationPreset.BALANCED, state.selectedPreset)
        assertEquals(MediaOptimizationState.Idle, state.optimizationState)
    }

    @Test
    fun `selectMedia populates inspect info on success`() = runTest {
        viewModel.engine = fakeEngine(inspectResult = Result.success(sampleVideoInfo))

        viewModel.selectMedia("content://media/video/1")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isInspecting)
        assertEquals(sampleVideoInfo, state.selectedMedia)
        assertNull(state.inspectError)
        assertTrue((state.estimatedOutputBytes ?: 0L) > 0L)
        assertTrue(state.estimatedSavedPercent > 0)
    }

    @Test
    fun `selectMedia sets inspectError on failure`() = runTest {
        viewModel.engine = fakeEngine(inspectResult = Result.failure(IllegalStateException("bad")))

        viewModel.selectMedia("content://media/broken")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isInspecting)
        assertNull(state.selectedMedia)
        assertEquals("Invalid media", state.inspectError)
    }

    @Test
    fun `startOptimization transitions to Success and updates result`() = runTest {
        val result = OptimizationResult(
            file = File("/tmp/MEVER_HD_test.mp4"),
            outputWidth = 720,
            outputHeight = 1280,
            originalSizeBytes = sampleVideoInfo.fileSizeBytes,
            outputSizeBytes = 10L * 1024L * 1024L,
            mediaKind = MediaKind.VIDEO,
            savedPercent = 69
        )
        viewModel.engine = fakeEngine(
            inspectResult = Result.success(sampleVideoInfo),
            optimizeResult = Result.success(result)
        )

        viewModel.selectMedia(sampleVideoInfo.uri)
        advanceUntilIdle()

        var callbackInvoked = false
        viewModel.startOptimization { callbackInvoked = true }
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(callbackInvoked)
        assertEquals(MediaOptimizationState.Success(result), state.optimizationState)
    }

    @Test
    fun `startOptimization transitions to Failed on engine error`() = runTest {
        viewModel.engine = fakeEngine(
            inspectResult = Result.success(sampleVideoInfo),
            optimizeResult = Result.failure(RuntimeException("encoder error"))
        )

        viewModel.selectMedia(sampleVideoInfo.uri)
        advanceUntilIdle()

        viewModel.startOptimization()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(MediaOptimizationState.Failed("Optimization failed"), state.optimizationState)
    }

    @Test
    fun `selectPreset resets completed state back to Idle`() = runTest {
        val result = OptimizationResult(
            file = File("/tmp/MEVER_HD_test.mp4"),
            outputWidth = 720,
            outputHeight = 1280,
            originalSizeBytes = sampleVideoInfo.fileSizeBytes,
            outputSizeBytes = 10L * 1024L * 1024L,
            mediaKind = MediaKind.VIDEO,
            savedPercent = 69
        )
        viewModel.engine = fakeEngine(
            inspectResult = Result.success(sampleVideoInfo),
            optimizeResult = Result.success(result)
        )

        viewModel.selectMedia(sampleVideoInfo.uri)
        advanceUntilIdle()
        viewModel.startOptimization()
        advanceUntilIdle()

        viewModel.selectPreset(OptimizationPreset.COMPACT)
        assertEquals(OptimizationPreset.COMPACT, viewModel.uiState.value.selectedPreset)
        assertEquals(MediaOptimizationState.Idle, viewModel.uiState.value.optimizationState)
    }

    @Test
    fun `processor bitrate and resolution calculations stay within preset targets`() {
        val balancedShort = MediaOptimizerProcessor.calculateTargetShortSide(
            sampleVideoInfo,
            OptimizationPreset.BALANCED
        )
        assertEquals(720, balancedShort)

        val highQualityShort = MediaOptimizerProcessor.calculateTargetShortSide(
            sampleVideoInfo,
            OptimizationPreset.HIGH_QUALITY
        )
        assertEquals(1080, highQualityShort)

        val balancedEstimated = MediaOptimizerProcessor.estimateOutputSizeBytes(
            sampleVideoInfo,
            OptimizationPreset.BALANCED
        )
        assertTrue(balancedEstimated < 16L * 1024L * 1024L)

        val photoEstimated = MediaOptimizerProcessor.estimateOutputSizeBytes(
            samplePhotoInfo,
            OptimizationPreset.BALANCED
        )
        assertTrue(photoEstimated < samplePhotoInfo.fileSizeBytes)

        // Regression test: long low-bitrate video must never inflate when compressing
        val longLowBitrateVideo = sampleVideoInfo.copy(
            durationMs = 240_000L,
            fileSizeBytes = (17.21 * 1024 * 1024).toLong(),
            videoBitrate = 0
        )
        val compactEstimated = MediaOptimizerProcessor.estimateOutputSizeBytes(
            longLowBitrateVideo,
            OptimizationPreset.COMPACT
        )
        assertTrue(compactEstimated < longLowBitrateVideo.fileSizeBytes)
        assertTrue(compactEstimated <= 9L * 1024L * 1024L)

        // Saved percent must never be negative if output exceeds original size
        assertEquals(0, MediaOptimizerProcessor.calculateSavedPercent(1_000_000L, 1_200_000L))
        assertEquals(50, MediaOptimizerProcessor.calculateSavedPercent(1_000_000L, 500_000L))
    }

    private fun fakeEngine(
        inspectResult: Result<MediaInspectInfo>,
        optimizeResult: Result<OptimizationResult> = Result.failure(UnsupportedOperationException())
    ) = object : MediaOptimizerEngine {
        override suspend fun inspectMedia(context: Context, uriOrPath: String) = inspectResult

        override suspend fun optimizeMedia(
            context: Context,
            info: MediaInspectInfo,
            preset: OptimizationPreset,
            downloadLocation: DownloadLocation,
            onProgress: (Float) -> Unit
        ): Result<OptimizationResult> {
            onProgress(0.5f)
            onProgress(1f)
            return optimizeResult
        }
    }
}
