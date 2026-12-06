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
import com.dapascript.mever.core.common.util.storage.StorageUtil.getMeverFolder
import com.dapascript.mever.core.data.repository.MeverRepository
import com.dapascript.mever.core.data.repository.SubscriptionRepository
import com.dapascript.mever.core.data.source.local.MeverDataStore.Companion.KEY_HIDE_MEDIA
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

    val isHideMediaEnabled = repository.getPreference(KEY_HIDE_MEDIA, false).stateIn(
        scope = viewModelScope,
        started = WhileSubscribed(),
        initialValue = false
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

    fun saveHideMediaState(isHideMediaEnabled: Boolean) = viewModelScope.launch {
        repository.savePreference(KEY_HIDE_MEDIA, isHideMediaEnabled)
        withContext(IO) {
            val meverFolder = getMeverFolder()
            val noMediaFile = File(meverFolder, ".nomedia")
            if (isHideMediaEnabled) {
                if (!noMediaFile.exists()) {
                    try {
                        noMediaFile.createNewFile()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            } else {
                if (noMediaFile.exists()) {
                    try {
                        noMediaFile.delete()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            val files = meverFolder.listFiles()?.map { it.absolutePath }?.toTypedArray()
            if (!files.isNullOrEmpty()) {
                MediaScannerConnection.scanFile(context, files, null, null)
            }
        }
    }

    fun checkSubscriptionEntitlement() {
        subscriptionRepository.checkEntitlement()
    }
}