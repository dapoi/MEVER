package com.dapascript.mever.feature.quicktool.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.viewModelScope
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.base.BaseViewModel
import com.dapascript.mever.core.common.util.BackgroundRemovalProcessor
import com.dapascript.mever.core.common.util.PlatformType.AI
import com.dapascript.mever.core.common.util.addBackground
import com.dapascript.mever.core.common.util.changeToCurrentDate
import com.dapascript.mever.core.common.util.decodeResizedBitmap
import com.dapascript.mever.core.common.util.saveBitmapToFile
import com.dapascript.mever.core.common.util.state.ApiState
import com.dapascript.mever.core.common.util.state.UiState
import com.dapascript.mever.core.common.util.state.UiState.StateFailed
import com.dapascript.mever.core.common.util.state.UiState.StateInitial
import com.dapascript.mever.core.common.util.state.UiState.StateLoading
import com.dapascript.mever.core.common.util.state.UiState.StateSuccess
import com.dapascript.mever.core.common.util.storage.DownloadLocation
import com.dapascript.mever.core.common.util.storage.StorageUtil.getDownloadFolder
import com.dapascript.mever.core.data.repository.MeverRepository
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiBackgroundRemovalAttr.BgRemovalType
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiBackgroundRemovalAttr.BgRemovalType.CustomColor
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiBackgroundRemovalAttr.BgRemovalType.CustomImage
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiBackgroundRemovalAttr.BgRemovalType.QuickColor
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiBackgroundRemovalAttr.BgRemovalType.TransparentImage
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiBackgroundRemovalAttr.SaveResult
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiBackgroundRemovalAttr.SaveResult.ImageLocation.GALLERY
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiBackgroundRemovalAttr.SaveResult.ImageLocation.IN_APP
import com.dapascript.mever.core.data.repository.SubscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.timeout
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.lang.System.currentTimeMillis
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

@HiltViewModel
internal class QuickToolAiBackgroundRemovalViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val processor: BackgroundRemovalProcessor,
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

    val downloadLocation = repository.observeDownloadLocation().stateIn(
        scope = viewModelScope,
        started = WhileSubscribed(),
        initialValue = DownloadLocation()
    )

    private val _backgroundRemovalState = MutableStateFlow<UiState<Bitmap>>(StateInitial)
    val backgroundRemovalState = _backgroundRemovalState.asStateFlow()

    private val _saveImageState = MutableStateFlow<UiState<SaveResult>>(StateInitial)
    val saveImageState = _saveImageState.asStateFlow()

    private val _selectedBackground = MutableStateFlow<BgRemovalType>(TransparentImage)
    val selectedBackground = _selectedBackground.asStateFlow()

    fun selectBackground(background: BgRemovalType) {
        _selectedBackground.value = background
    }

    fun loadBackgroundBitmap(uri: Uri) {
        viewModelScope.launch {
            val bitmap = decodeResizedBitmap(context.contentResolver, uri, 1024, 1024)
            if (bitmap != null) {
                _selectedBackground.value = CustomImage(uri, bitmap)
            }
        }
    }

    fun removeBackground(imageUri: Uri) {
        _backgroundRemovalState.value = StateLoading
        viewModelScope.launch {
            try {
                val result = withContext(IO) {
                    processor.removeBackground(context.contentResolver, imageUri)
                }
                _backgroundRemovalState.value = if (result != null) {
                    StateSuccess(result)
                } else {
                    StateFailed(context.getString(R.string.failed_process_ai))
                }
            } catch (e: Exception) {
                _backgroundRemovalState.value = StateFailed(
                    e.message ?: context.getString(R.string.failed_process_ai)
                )
            }
        }
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    fun saveImage(bitmap: Bitmap) {
        if (_saveImageState.value is StateLoading) return
        _saveImageState.value = StateLoading
        val timeStamp = changeToCurrentDate(currentTimeMillis())
        val fileName = "MEVER_$timeStamp.png"
        var merged: Bitmap? = null

        collectApiAsUiState(
            response = flow {
                val mergedBitmap = mergeWithBackground(bitmap)
                merged = mergedBitmap
                emit(mergedBitmap)
            }.flatMapLatest { mergedBitmap ->
                repository.uploadImage(mergedBitmap, fileName)
                    .timeout(10.seconds)
                    .catch { e ->
                        if (e is TimeoutCancellationException) {
                            emit(ApiState.Error(Throwable("Fetch timeout")))
                        } else {
                            throw e
                        }
                    }
            },
            onLoading = { _saveImageState.value = StateLoading },
            onSuccess = { url: String? ->
                if (url != null) {
                    withContext(IO) {
                        repository.download(
                            url = url,
                            fileName = fileName,
                            tag = AI.platformName
                        )
                    }
                    _saveImageState.value = StateSuccess(SaveResult(IN_APP, fileName))
                } else {
                    merged?.let { saveImageLocally(it, fileName) }
                }
            },
            onFailed = {
                merged?.let {
                    saveImageLocally(it, fileName)
                }
            },
            onReset = { _saveImageState.value = StateInitial }
        )
    }

    fun reset() {
        _backgroundRemovalState.value = StateInitial
        _saveImageState.value = StateInitial
        _selectedBackground.value = TransparentImage
    }

    fun incrementClickCount() = viewModelScope.launch {
        repository.incrementClickCount()
    }

    fun saveToCache(bitmap: Bitmap, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val mergedBitmap = mergeWithBackground(bitmap)
            withContext(IO) {
                context.cacheDir.listFiles { file ->
                    file.name.startsWith("temp_bg_removal_") && file.name.endsWith(".png")
                }?.forEach { it.delete() }
            }

            val fileName = "temp_bg_removal_${currentTimeMillis()}.png"
            val cacheFile = File(context.cacheDir, fileName)
            val isSuccess = withContext(IO) {
                saveBitmapToFile(mergedBitmap, cacheFile, true)
            }
            if (isSuccess) {
                onResult(cacheFile.absolutePath)
            } else {
                onResult(null)
            }
        }
    }

    private suspend fun mergeWithBackground(bitmap: Bitmap) = withContext(IO) {
        when (val bg = _selectedBackground.value) {
            is CustomColor -> bitmap.addBackground(bg.color)
            is QuickColor -> bitmap.addBackground(bg.color)
            is CustomImage -> bg.bitmap?.let {
                bitmap.addBackground(it)
            } ?: bitmap

            else -> bitmap
        }
    }

    private suspend fun saveImageLocally(bitmap: Bitmap, fileName: String) {
        val location = repository.observeDownloadLocation().first()
        val destFile = File(getDownloadFolder(location), fileName)
        val isSuccess = withContext(IO) {
            saveBitmapToFile(bitmap, destFile, true)
        }

        if (isSuccess) {
            _saveImageState.value = StateSuccess(SaveResult(GALLERY, fileName))
        } else {
            _saveImageState.value = StateFailed(context.getString(R.string.failed_save_image))
        }
    }
}