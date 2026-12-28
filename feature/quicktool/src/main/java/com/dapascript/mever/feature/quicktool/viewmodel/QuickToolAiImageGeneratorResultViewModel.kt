package com.dapascript.mever.feature.quicktool.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.dapascript.mever.core.common.base.BaseViewModel
import com.dapascript.mever.core.common.util.PlatformType.AI
import com.dapascript.mever.core.common.util.state.UiState
import com.dapascript.mever.core.common.util.state.UiState.StateInitial
import com.dapascript.mever.core.common.util.state.UiState.StateLoading
import com.dapascript.mever.core.common.util.state.UiState.StateSuccess
import com.dapascript.mever.core.data.model.local.ImageAiEntity
import com.dapascript.mever.core.data.repository.MeverRepository
import com.dapascript.mever.feature.quicktool.BuildConfig.DEBUG
import com.dapascript.mever.core.data.repository.SubscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

@HiltViewModel
internal class QuickToolAiImageGeneratorResultViewModel @Inject constructor(
    private val repository: MeverRepository,
    subscriptionRepository: SubscriptionRepository
) : BaseViewModel() {

    val isProActive = subscriptionRepository.isProActive

    var imageResult by mutableStateOf<ImageAiEntity?>(null)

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

    private val _aiResponseState = MutableStateFlow<UiState<ImageAiEntity?>>(StateInitial)
    val aiResponseState = _aiResponseState.asStateFlow()

    private val _aiReportState = MutableStateFlow<UiState<Unit>>(StateInitial)
    val aiReportState = _aiReportState.asStateFlow()

    fun getImageAiGenerator(
        prompt: String,
        artStyle: String
    ) = collectApiAsUiState(
        response = repository.getImageAiGenerator(
            prompt = prompt,
            artStyle = artStyle
        ),
        state = _aiResponseState
    )

    fun postReportAiImage(message: String) {
        if (DEBUG) {
            _aiReportState.value = StateLoading
            viewModelScope.launch {
                delay(1.seconds)
                _aiReportState.value = StateSuccess(Unit)
            }
        } else collectApiAsUiState(
            response = repository.postReportAiImage(message),
            state = _aiReportState
        )
    }

    fun startDownload(url: String, fileName: String) {
        if (url.isBlank()) return
        repository.download(
            url = url,
            fileName = fileName,
            tag = AI.platformName
        )
    }

    fun incrementClickCount() = viewModelScope.launch {
        repository.incrementClickCount()
    }
}