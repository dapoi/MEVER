package com.dapascript.mever.feature.quicktool.screen.attr

import com.dapascript.mever.core.common.util.VideoMetadata
import java.io.File

internal object QuickToolVideoToAudioAttr {
    val SUPPORTED_FORMATS = listOf("MP4", "MKV", "MOV", "WEBM")

    val RESULT_WAVEFORM_WEIGHTS = listOf(
        0.32f, 0.58f, 0.85f, 0.46f, 0.96f, 0.68f, 0.42f, 0.78f,
        0.92f, 0.52f, 0.74f, 0.36f, 0.88f, 0.62f, 0.45f, 0.80f,
        0.55f, 0.95f, 0.64f, 0.38f, 0.72f, 0.48f, 0.84f, 0.40f
    )

    internal sealed interface VideoToAudioConversionState {
        data object Idle : VideoToAudioConversionState
        data class Converting(val progress: Float) : VideoToAudioConversionState
        data class Success(val file: File, val fileSizeBytes: Long) : VideoToAudioConversionState
        data class Failed(val message: String) : VideoToAudioConversionState
    }

    internal data class VideoToAudioUiState(
        val selectedVideo: VideoMetadata? = null,
        val isInspecting: Boolean = false,
        val inspectError: String? = null,
        val conversionState: VideoToAudioConversionState = VideoToAudioConversionState.Idle
    ) {
        val isConverting: Boolean
            get() = conversionState is VideoToAudioConversionState.Converting
    }
}
