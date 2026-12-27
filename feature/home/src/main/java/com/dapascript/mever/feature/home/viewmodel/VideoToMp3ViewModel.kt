package com.dapascript.mever.feature.home.viewmodel

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.viewModelScope
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.base.BaseViewModel
import com.dapascript.mever.core.common.util.AudioExtractorProcessor
import com.dapascript.mever.core.common.util.VideoMetadata
import com.dapascript.mever.core.common.util.sanitizeFilename
import com.dapascript.mever.core.data.repository.SubscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

internal sealed interface VideoToMp3ConversionState {
    data object Idle : VideoToMp3ConversionState
    data class Converting(val progress: Float) : VideoToMp3ConversionState
    data class Success(val file: File, val fileSizeBytes: Long) : VideoToMp3ConversionState
    data class Failed(val message: String) : VideoToMp3ConversionState
}

internal data class VideoToMp3UiState(
    val selectedVideo: VideoMetadata? = null,
    val isInspecting: Boolean = false,
    val inspectError: String? = null,
    val conversionState: VideoToMp3ConversionState = VideoToMp3ConversionState.Idle
) {
    val isConverting: Boolean
        get() = conversionState is VideoToMp3ConversionState.Converting

    val convertedFile: File?
        get() = (conversionState as? VideoToMp3ConversionState.Success)?.file
}

@HiltViewModel
internal class VideoToMp3ViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    subscriptionRepository: SubscriptionRepository
) : BaseViewModel() {

    val isProActive = subscriptionRepository.isProActive

    val outputFileNameState = TextFieldState()

    private val _uiState = MutableStateFlow(VideoToMp3UiState())
    val uiState = _uiState.asStateFlow()

    fun selectVideo(uri: Uri) {
        if (_uiState.value.isConverting) return
        _uiState.update {
            VideoToMp3UiState(isInspecting = true)
        }
        outputFileNameState.clearText()

        viewModelScope.launch {
            AudioExtractorProcessor.inspectVideo(context, uri.toString())
                .onSuccess { metadata ->
                    val defaultName = sanitizeFilename(
                        metadata.fileName.substringBeforeLast(".")
                    ).ifBlank { "Audio_${System.currentTimeMillis()}" }
                    outputFileNameState.setTextAndPlaceCursorAtEnd(defaultName)
                    _uiState.update {
                        it.copy(
                            selectedVideo = metadata,
                            isInspecting = false,
                            inspectError = if (metadata.hasAudioTrack) {
                                null
                            } else {
                                context.getString(R.string.no_audio_track_error)
                            },
                            conversionState = VideoToMp3ConversionState.Idle
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            selectedVideo = null,
                            isInspecting = false,
                            inspectError = context.getString(R.string.invalid_video_error),
                            conversionState = VideoToMp3ConversionState.Idle
                        )
                    }
                }
        }
    }

    fun convertToAudio(onSuccess: () -> Unit = {}) {
        val video = _uiState.value.selectedVideo ?: return
        if (_uiState.value.isConverting || !video.hasAudioTrack) return

        val desiredName = outputFileNameState.text.toString().trim()
        _uiState.update {
            it.copy(conversionState = VideoToMp3ConversionState.Converting(progress = 0f))
        }

        viewModelScope.launch {
            AudioExtractorProcessor.extractAudio(
                context = context,
                videoUriOrPath = video.uri,
                outputFileName = desiredName.ifBlank { null },
                onProgress = { progress ->
                    _uiState.update { current ->
                        if (current.conversionState is VideoToMp3ConversionState.Converting) {
                            current.copy(
                                conversionState = VideoToMp3ConversionState.Converting(progress)
                            )
                        } else current
                    }
                }
            ).onSuccess { file ->
                _uiState.update {
                    it.copy(
                        conversionState = VideoToMp3ConversionState.Success(
                            file = file,
                            fileSizeBytes = file.length()
                        )
                    )
                }
                onSuccess()
            }.onFailure { throwable ->
                val errorMessage = when {
                    throwable.message?.contains("No audio track", ignoreCase = true) == true -> {
                        context.getString(R.string.no_audio_track_error)
                    }
                    else -> context.getString(R.string.audio_extraction_failed)
                }
                _uiState.update {
                    it.copy(
                        conversionState = VideoToMp3ConversionState.Failed(errorMessage)
                    )
                }
            }
        }
    }

    fun clearVideo() {
        if (_uiState.value.isConverting) return
        outputFileNameState.clearText()
        _uiState.value = VideoToMp3UiState()
    }
}
