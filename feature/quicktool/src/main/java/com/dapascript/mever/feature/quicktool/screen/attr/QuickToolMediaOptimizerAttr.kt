package com.dapascript.mever.feature.quicktool.screen.attr

import androidx.compose.runtime.Immutable
import com.dapascript.mever.core.common.util.MediaInspectInfo
import com.dapascript.mever.core.common.util.MediaOptimizerProcessor
import com.dapascript.mever.core.common.util.OptimizationPreset
import com.dapascript.mever.core.common.util.OptimizationPreset.BALANCED
import com.dapascript.mever.core.common.util.OptimizationPreset.COMPACT
import com.dapascript.mever.core.common.util.OptimizationPreset.HIGH_QUALITY
import com.dapascript.mever.core.common.util.OptimizationResult

object QuickToolMediaOptimizerAttr {

    val OPTIMIZATION_PRESETS = listOf(HIGH_QUALITY, BALANCED, COMPACT)

    @Immutable
    sealed interface MediaOptimizationState {
        data object Idle : MediaOptimizationState
        data class Optimizing(val progress: Float = 0f) : MediaOptimizationState
        data class Success(val result: OptimizationResult) : MediaOptimizationState
        data class Failed(val message: String) : MediaOptimizationState
    }

    @Immutable
    data class MediaOptimizerUiState(
        val selectedMedia: MediaInspectInfo? = null,
        val isInspecting: Boolean = false,
        val inspectError: String? = null,
        val selectedPreset: OptimizationPreset = BALANCED,
        val optimizationState: MediaOptimizationState = MediaOptimizationState.Idle
    ) {
        val isOptimizing: Boolean
            get() = optimizationState is MediaOptimizationState.Optimizing

        val estimatedOutputBytes: Long?
            get() = selectedMedia?.let { info ->
                MediaOptimizerProcessor.estimateOutputSizeBytes(
                    info = info,
                    preset = selectedPreset
                )
            }

        val estimatedSavedPercent: Int
            get() {
                val original = selectedMedia?.fileSizeBytes ?: return 0
                val estimated = estimatedOutputBytes ?: return 0
                return MediaOptimizerProcessor.calculateSavedPercent(original, estimated)
            }
    }
}
