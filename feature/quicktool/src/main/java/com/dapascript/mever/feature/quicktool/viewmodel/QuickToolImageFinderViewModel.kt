package com.dapascript.mever.feature.quicktool.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.dapascript.mever.core.common.base.BaseViewModel
import com.dapascript.mever.core.common.util.PlatformType.EXPLORE
import com.dapascript.mever.core.common.util.state.UiState
import com.dapascript.mever.core.common.util.state.UiState.StateInitial
import com.dapascript.mever.core.data.model.local.ContentEntity
import com.dapascript.mever.core.data.repository.MeverRepository
import com.dapascript.mever.feature.quicktool.BuildConfig.DEBUG
import com.dapascript.mever.core.data.repository.SubscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
internal class QuickToolImageFinderViewModel @Inject constructor(
    private val repository: MeverRepository,
    subscriptionRepository: SubscriptionRepository
) : BaseViewModel() {

    val isProActive = subscriptionRepository.isProActive

    var query by mutableStateOf("")
    var contents by mutableStateOf<List<ContentEntity>?>(null)

    private val _imageFinderResponseState = MutableStateFlow<UiState<List<ContentEntity>>>(StateInitial)
    val imageFinderResponseState = _imageFinderResponseState.asStateFlow()

    fun getImageFinderSearch(query: String) = collectApiAsUiState(
        response = repository.getImageSearch(query),
        state = _imageFinderResponseState
    )

    init {
        getImageFinderSearch(if (DEBUG) randomQuery() else "")
    }

    fun randomQuery() = setOf(
        "technology",
        "cute animal",
        "automotive",
        "nature",
        "waifu"
    ).random()

    fun startDownload(
        url: String,
        fileName: String
    ) {
        if (url.isBlank()) return
        repository.download(
            url = url,
            fileName = fileName,
            tag = EXPLORE.platformName
        )
    }
}