package com.dapascript.mever.feature.setting.viewmodel

import android.content.Context
import android.media.MediaScannerConnection
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.dapascript.mever.core.common.base.BaseViewModel
import com.dapascript.mever.core.common.ui.theme.ThemePalette
import com.dapascript.mever.core.common.ui.theme.ThemePalette.CLASSIC
import com.dapascript.mever.core.common.ui.theme.ThemeType
import com.dapascript.mever.core.common.ui.theme.ThemeType.System
import com.dapascript.mever.core.common.util.getAppVersion
import com.dapascript.mever.core.common.util.storage.DownloadLocation
import com.dapascript.mever.core.common.util.storage.StorageUtil.getDownloadFolder
import com.dapascript.mever.core.data.repository.MeverRepository
import com.dapascript.mever.core.data.repository.SubscriptionRepository
import com.dapascript.mever.core.data.source.local.MeverDataStore.Companion.KEY_SHOW_MEDIA
import com.dapascript.mever.core.data.source.local.MeverDataStore.Companion.KEY_PIP
import com.dapascript.mever.core.data.source.local.MeverDataStore.Companion.KEY_QUICK_NOTIF
import com.dapascript.mever.core.data.source.local.MeverDataStore.Companion.KEY_THEME
import com.dapascript.mever.core.data.source.local.MeverDataStore.Companion.KEY_THEME_PALETTE
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
internal class SettingLandingViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: MeverRepository,
    private val subscriptionRepository: SubscriptionRepository
) : BaseViewModel() {
    private val _isInitialLoading = MutableStateFlow(true)
    val isInitialLoading = _isInitialLoading.asStateFlow()

    val isProActive = subscriptionRepository.isProActive

    var languageCode by mutableStateOf("en")
    var appVersion by mutableStateOf("")

    val themeType = repository.getPreference(KEY_THEME, System.name).map { name ->
        try {
            ThemeType.valueOf(name)
        } catch (_: IllegalArgumentException) {
            System
        }
    }.stateIn(
        scope = viewModelScope,
        started = WhileSubscribed(),
        initialValue = System
    )

    val themePalette = repository.getPreference(KEY_THEME_PALETTE, CLASSIC.name).map { name ->
        try {
            ThemePalette.valueOf(name)
        } catch (_: IllegalArgumentException) {
            CLASSIC
        }
    }.stateIn(
        scope = viewModelScope,
        started = WhileSubscribed(),
        initialValue = CLASSIC
    )

    val isPipEnabled = repository.getPreference(KEY_PIP, true).stateIn(
        scope = viewModelScope,
        started = WhileSubscribed(),
        initialValue = true
    )

    val isQuickNotifEnabled = repository.getPreference(KEY_QUICK_NOTIF, false).stateIn(
        scope = viewModelScope,
        started = WhileSubscribed(),
        initialValue = false
    )

    val isMediaVisible = repository.getPreference(KEY_SHOW_MEDIA, true).stateIn(
        scope = viewModelScope,
        started = WhileSubscribed(),
        initialValue = true
    )

    val downloadLocation = repository.observeDownloadLocation().stateIn(
        scope = viewModelScope,
        started = WhileSubscribed(),
        initialValue = DownloadLocation()
    )

    init {
        viewModelScope.launch {
            val version = withContext(IO) { getAppVersion(context) }
            appVersion = version
            delay(200.milliseconds)
            _isInitialLoading.value = false
        }
    }

    fun savePipState(isPipEnabled: Boolean) = viewModelScope.launch {
        repository.savePreference(KEY_PIP, isPipEnabled)
    }

    fun saveDownloadLocation(location: DownloadLocation) = viewModelScope.launch {
        repository.saveDownloadLocation(location)
        if (isMediaVisible.value.not()) {
            withContext(IO) {
                val folder = getDownloadFolder(location)
                val noMediaFile = File(folder, ".nomedia")
                if (noMediaFile.exists().not()) {
                    runCatching { noMediaFile.createNewFile() }
                }
            }
        }
    }

    fun turnOffMediaVisibility(isMediaVisible: Boolean) = viewModelScope.launch {
        repository.savePreference(KEY_SHOW_MEDIA, isMediaVisible)
        withContext(IO) {
            val meverFolder = getDownloadFolder(downloadLocation.value)
            val noMediaFile = File(meverFolder, ".nomedia")
            if (isMediaVisible) {
                if (noMediaFile.exists()) {
                    try {
                        noMediaFile.delete()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            } else {
                if (noMediaFile.exists().not()) {
                    try {
                        noMediaFile.createNewFile()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            val files = meverFolder.listFiles()?.map { it.absolutePath }?.toTypedArray()
            if (files.isNullOrEmpty().not()) {
                MediaScannerConnection.scanFile(context, files, null, null)
            }
        }
    }

    fun checkSubscriptionEntitlement() {
        subscriptionRepository.checkEntitlement()
    }
}