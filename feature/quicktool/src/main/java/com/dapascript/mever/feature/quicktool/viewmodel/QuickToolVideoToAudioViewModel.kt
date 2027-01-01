package com.dapascript.mever.feature.quicktool.viewmodel

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.viewModelScope
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.base.BaseViewModel
import com.dapascript.mever.core.common.util.AudioExtractorProcessor
import com.dapascript.mever.core.common.util.changeToCurrentDate
import com.dapascript.mever.core.data.repository.MeverRepository
import com.dapascript.mever.core.data.repository.SubscriptionRepository
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolVideoToAudioAttr.VideoToAudioConversionState
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolVideoToAudioAttr.VideoToAudioUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class QuickToolVideoToAudioViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: MeverRepository,
    subscriptionRepository: SubscriptionRepository
) : BaseViewModel() {

    val isProActive = subscriptionRepository.isProActive

    val getButtonClickCount = repository.getClickCount().stateIn(
        scope = viewModelScope,
        started = WhileSubscribed(),
        initialValue = 0
    )

    val adsThreshold = repository.getAdsThreshold().stateIn(
        scope = viewModelScope,
        started = WhileSubscribed(),
        initialValue = 3
    )

    val outputFileNameState = TextFieldState()

    private val _uiState = MutableStateFlow(VideoToAudioUiState())
    val uiState = _uiState.asStateFlow()

    fun selectVideo(uri: Uri) {
        if (_uiState.value.isConverting) return
        _uiState.update {
            VideoToAudioUiState(isInspecting = true)
        }
        outputFileNameState.clearText()

        viewModelScope.launch {
            AudioExtractorProcessor.inspectVideo(context, uri.toString())
                .onSuccess { metadata ->
                    val defaultName = "MEVER_${changeToCurrentDate(System.currentTimeMillis())}"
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
                            conversionState = VideoToAudioConversionState.Idle
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            selectedVideo = null,
                            isInspecting = false,
                            inspectError = context.getString(R.string.invalid_video_error),
                            conversionState = VideoToAudioConversionState.Idle
                        )
                    }
                }
        }
    }

    fun convertToAudio(onSuccess: () -> Unit = {}) {
        val video = _uiState.value.selectedVideo ?: return
        if (_uiState.value.isConverting || video.hasAudioTrack.not()) return

        val desiredName = outputFileNameState.text.toString().trim()
        _uiState.update {
            it.copy(conversionState = VideoToAudioConversionState.Converting(progress = 0f))
        }

        viewModelScope.launch {
            AudioExtractorProcessor.extractAudio(
                context = context,
                videoUriOrPath = video.uri,
                outputFileName = desiredName.ifBlank { null },
                onProgress = { progress ->
                    _uiState.update { current ->
                        if (current.conversionState is VideoToAudioConversionState.Converting) {
                            current.copy(
                                conversionState = VideoToAudioConversionState.Converting(progress)
                            )
                        } else current
                    }
                }
            ).onSuccess { file ->
                _uiState.update {
                    it.copy(
                        conversionState = VideoToAudioConversionState.Success(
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
                        conversionState = VideoToAudioConversionState.Failed(errorMessage)
                    )
                }
            }
        }
    }

    fun clearVideo() {
        if (_uiState.value.isConverting) return
        outputFileNameState.clearText()
        _uiState.value = VideoToAudioUiState()
    }

    fun incrementClickCount() = viewModelScope.launch {
        repository.incrementClickCount()
    }
}
