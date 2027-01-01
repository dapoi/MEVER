package com.dapascript.mever.feature.quicktool.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.base.BaseViewModel
import com.dapascript.mever.core.common.util.MediaOptimizerEngine
import com.dapascript.mever.core.common.util.MediaOptimizerProcessor
import com.dapascript.mever.core.common.util.OptimizationPreset
import com.dapascript.mever.core.common.util.storage.DownloadLocation
import com.dapascript.mever.core.data.repository.MeverRepository
import com.dapascript.mever.core.data.repository.SubscriptionRepository
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolMediaOptimizerAttr.MediaOptimizationState
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolMediaOptimizerAttr.MediaOptimizerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class QuickToolMediaOptimizerViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: MeverRepository,
    subscriptionRepository: SubscriptionRepository
) : BaseViewModel() {

    internal var engine: MediaOptimizerEngine = MediaOptimizerProcessor

    val isProActive = subscriptionRepository.isProActive

    val downloadLocation = repository.observeDownloadLocation().stateIn(
        scope = viewModelScope,
        started = WhileSubscribed(),
        initialValue = DownloadLocation()
    )

    private val _uiState = MutableStateFlow(MediaOptimizerUiState())
    val uiState = _uiState.asStateFlow()

    private var inspectJob: Job? = null
    private var activeJob: Job? = null

    fun selectMedia(uri: Uri) = selectMedia(uri.toString())

    internal fun selectMedia(uriOrPath: String) {
        if (_uiState.value.isOptimizing) return
        inspectJob?.cancel()
        _uiState.update { current ->
            current.copy(
                isInspecting = true,
                inspectError = null,
                optimizationState = MediaOptimizationState.Idle
            )
        }

        inspectJob = viewModelScope.launch {
            try {
                engine.inspectMedia(context, uriOrPath)
                    .onSuccess { info ->
                        _uiState.update { current ->
                            current.copy(
                                selectedMedia = info,
                                isInspecting = false,
                                inspectError = null,
                                optimizationState = MediaOptimizationState.Idle
                            )
                        }
                    }
                    .onFailure { throwable ->
                        if (throwable is CancellationException) {
                            _uiState.update { current ->
                                current.copy(isInspecting = false)
                            }
                        } else {
                            _uiState.update { current ->
                                current.copy(
                                    selectedMedia = null,
                                    isInspecting = false,
                                    inspectError = context.getString(R.string.invalid_media_error),
                                    optimizationState = MediaOptimizationState.Idle
                                )
                            }
                        }
                    }
            } catch (_: CancellationException) {
                _uiState.update { current ->
                    current.copy(isInspecting = false)
                }
            }
        }
    }

    fun selectPreset(preset: OptimizationPreset) {
        if (_uiState.value.isOptimizing) return
        _uiState.update { current ->
            current.copy(
                selectedPreset = preset,
                optimizationState = if (current.optimizationState is MediaOptimizationState.Success ||
                    current.optimizationState is MediaOptimizationState.Failed
                ) {
                    MediaOptimizationState.Idle
                } else {
                    current.optimizationState
                }
            )
        }
    }

    fun startOptimization(onSuccess: () -> Unit = {}) {
        val state = _uiState.value
        val media = state.selectedMedia ?: return
        if (state.isOptimizing) return

        _uiState.update {
            it.copy(optimizationState = MediaOptimizationState.Optimizing(progress = 0f))
        }

        activeJob?.cancel()
        activeJob = viewModelScope.launch {
            try {
                val targetLocation = repository.observeDownloadLocation().first()
                engine.optimizeMedia(
                    context = context,
                    info = media,
                    preset = state.selectedPreset,
                    downloadLocation = targetLocation,
                    onProgress = { progress ->
                        _uiState.update { current ->
                            if (current.optimizationState is MediaOptimizationState.Optimizing) {
                                current.copy(
                                    optimizationState = MediaOptimizationState.Optimizing(progress)
                                )
                            } else {
                                current
                            }
                        }
                    }
                ).onSuccess { result ->
                    _uiState.update {
                        it.copy(optimizationState = MediaOptimizationState.Success(result))
                    }
                    onSuccess()
                }.onFailure { throwable ->
                    if (throwable is CancellationException) {
                        _uiState.update {
                            it.copy(optimizationState = MediaOptimizationState.Idle)
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                optimizationState = MediaOptimizationState.Failed(
                                    context.getString(R.string.optimization_failed)
                                )
                            )
                        }
                    }
                }
            } catch (_: CancellationException) {
                _uiState.update {
                    it.copy(optimizationState = MediaOptimizationState.Idle)
                }
            }
        }
    }

    fun cancelOptimization() {
        inspectJob?.cancel()
        inspectJob = null
        activeJob?.cancel()
        activeJob = null
        _uiState.update { current ->
            current.copy(
                isInspecting = false,
                optimizationState = if (current.isOptimizing) {
                    MediaOptimizationState.Idle
                } else {
                    current.optimizationState
                }
            )
        }
    }

    fun clearMedia() {
        if (_uiState.value.isOptimizing) return
        inspectJob?.cancel()
        inspectJob = null
        _uiState.update { current ->
            MediaOptimizerUiState(selectedPreset = current.selectedPreset)
        }
    }

    override fun onCleared() {
        inspectJob?.cancel()
        activeJob?.cancel()
    }
}
