package com.dapascript.mever.feature.collection.screen

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.activity.SystemBarStyle.Companion.dark
import androidx.activity.SystemBarStyle.Companion.light
import androidx.activity.enableEdgeToEdge
import androidx.annotation.OptIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.SnackbarDuration.Long
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.media3.common.util.UnstableApi
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.base.BaseScreen
import com.dapascript.mever.core.common.ui.component.MeverDeclinedPermissionDialog
import com.dapascript.mever.core.common.ui.component.MeverDialog
import com.dapascript.mever.core.common.ui.component.MeverPermissionHandler
import com.dapascript.mever.core.common.ui.component.MeverPhotoViewer
import com.dapascript.mever.core.common.ui.component.MeverSnackbar
import com.dapascript.mever.core.common.ui.component.MeverVideoPlayer
import com.dapascript.mever.core.common.ui.component.rememberInterstitialAd
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp40
import com.dapascript.mever.core.common.ui.theme.MeverDark
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr
import com.dapascript.mever.core.common.ui.theme.MeverTransparent
import com.dapascript.mever.core.common.util.AudioExtractorProcessor
import com.dapascript.mever.core.common.util.LocalActivity
import com.dapascript.mever.core.common.util.getStoragePermission
import com.dapascript.mever.core.common.util.navigateToAppSettings
import com.dapascript.mever.core.common.util.navigateToMusic
import com.dapascript.mever.core.common.util.navigateToSystemGallery
import com.dapascript.mever.core.common.util.onClickWithAds
import com.dapascript.mever.core.common.util.shareContent
import com.dapascript.mever.core.common.util.state.collectAsStateValue
import com.dapascript.mever.core.common.util.storage.StorageUtil.getStorageInfo
import com.dapascript.mever.core.common.util.storage.StorageUtil.isStorageFull
import com.dapascript.mever.core.navigation.helper.Navigator
import com.dapascript.mever.core.navigation.route.CollectionScreenRoute.CollectionContentDetailRoute
import com.dapascript.mever.feature.collection.viewmodel.CollectionContentDetailViewModel
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.absoluteValue

@SuppressLint("FrequentlyChangingValue")
@OptIn(UnstableApi::class)
@Composable
internal fun CollectionContentDetailScreen(
    navigator: Navigator,
    args: CollectionContentDetailRoute,
    viewModel: CollectionContentDetailViewModel = hiltViewModel(),
) = with(viewModel) {
    val isPipEnabled = isPipEnabled.collectAsStateValue()
    val isProActive = isProActive.collectAsStateValue()
    val getButtonClickCount = getButtonClickCount.collectAsStateValue()
    val adsThreshold = adsThreshold.collectAsStateValue()
    var isFullScreen by rememberSaveable { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var snackbarMessage by remember { mutableStateOf("") }
    var lastExtractedAudioFile by remember { mutableStateOf<File?>(null) }
    var checkStoragePermissions by remember { mutableStateOf<List<String>>(emptyList()) }
    val pagerState = rememberPagerState(args.initialIndex) { args.contents.size }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val context = LocalContext.current
    val activity = LocalActivity.current
    val resources = LocalResources.current
    val interstitialAd = rememberInterstitialAd(isProActive = isProActive) { checkStoragePermissions = getStoragePermission() }
    val isDarkMode = MeverThemeAttr.isDarkMode

    BaseScreen(
        hideDefaultTopBar = true,
        useStatusBarsPadding = false,
        lockOrientation = false,
        onBackHandler = { navigator.navigateBack() }
    ) {
        DisposableEffect(isDarkMode) {
            activity.enableEdgeToEdge(
                statusBarStyle = dark(scrim = MeverTransparent.toArgb()),
                navigationBarStyle = dark(scrim = MeverTransparent.toArgb())
            )
            onDispose {
                activity.enableEdgeToEdge(
                    statusBarStyle = if (isDarkMode) {
                        dark(scrim = MeverTransparent.toArgb())
                    } else {
                        light(
                            scrim = MeverTransparent.toArgb(),
                            darkScrim = MeverDark.toArgb()
                        )
                    },
                    navigationBarStyle = if (isDarkMode) {
                        dark(scrim = MeverTransparent.toArgb())
                    } else {
                        light(
                            scrim = MeverTransparent.toArgb(),
                            darkScrim = MeverDark.toArgb()
                        )
                    }
                )
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            MeverDialog(
                showDialog = errorMessage.isNotEmpty(),
                description = errorMessage,
                primaryActionLabel = stringResource(R.string.ok),
                onClickPrimaryAction = {
                    errorMessage = ""
                    navigator.navigateBack(result = imageUrl)
                },
                onClickSecondaryAction = { errorMessage = "" }
            )

            if (checkStoragePermissions.isNotEmpty()) {
                val storageInfo = remember { getStorageInfo(context) }
                MeverPermissionHandler(
                    permissions = checkStoragePermissions,
                    onGranted = {
                        checkStoragePermissions = emptyList()
                        if (isStorageFull(storageInfo)) {
                            errorMessage = resources.getString(R.string.storage_full)
                        } else navigator.navigateBack(result = imageUrl)
                    },
                    onDenied = { isPermanentlyDeclined, retry ->
                        MeverDeclinedPermissionDialog(
                            isPermissionsDeclined = isPermanentlyDeclined,
                            onGoToSetting = {
                                checkStoragePermissions = emptyList()
                                navigateToAppSettings(activity)
                            },
                            onRetry = { retry() },
                            onDismiss = { checkStoragePermissions = emptyList() }
                        )
                    }
                )
            }

            HorizontalPager(
                modifier = Modifier.fillMaxSize(),
                state = pagerState,
                userScrollEnabled = isFullScreen.not(),
                beyondViewportPageCount = 1,
                key = { page -> args.contents[page].id }
            ) { page ->
                val itemModifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                            .absoluteValue
                            .coerceIn(0f, 1f)
                        val scale = lerp(
                            start = 1f,
                            stop = 0.85f,
                            fraction = pageOffset
                        )
                        scaleX = scale
                        scaleY = scale
                        alpha = lerp(
                            start = 1f,
                            stop = 0.5f,
                            fraction = pageOffset
                        )
                    }
                val content = args.contents[page]

                with(content) {
                    if (isVideo) MeverVideoPlayer(
                        modifier = itemModifier,
                        fileName = fileName,
                        video = media,
                        isPreview = isPreview,
                        isPageVisible = pagerState.currentPage == page,
                        isScrolling = pagerState.isScrollInProgress,
                        isAutoplayTarget = args.initialIndex == page || args.contents[page].isPreview,
                        isFullScreen = isFullScreen,
                        isPipEnabled = isPipEnabled,
                        isDeletable = isDeletable,
                        onFullScreenChange = { isFullScreen = it },
                        onClickDelete = { navigator.navigateBack(result = id) },
                        onClickShare = {
                            shareContent(
                                context = context,
                                contentPath = media
                            )
                        },
                        onClickBack = { navigator.navigateBack() },
                        onClickExtractAudio = {
                            scope.launch {
                                Toast.makeText(context, R.string.extracting_audio, Toast.LENGTH_SHORT).show()
                                AudioExtractorProcessor.extractAudio(context, media)
                                    .onSuccess { file ->
                                        lastExtractedAudioFile = file
                                        snackbarMessage = resources.getString(R.string.audio_extracted_success)
                                    }
                                    .onFailure {
                                        snackbarMessage = resources.getString(R.string.audio_extraction_failed)
                                    }
                            }
                        }
                    ) else MeverPhotoViewer(
                        modifier = itemModifier,
                        fileName = fileName,
                        image = media,
                        isDownloadable = isDownloadable,
                        isPreview = isPreview,
                        isDeletable = isDeletable,
                        onClickDelete = { navigator.navigateBack(result = id) },
                        onClickShare = {
                            shareContent(
                                context = context,
                                contentPath = media
                            )
                        },
                        onClickBack = { navigator.navigateBack() },
                        onClickDownload = { url ->
                            onClickWithAds(
                                buttonClickCount = getButtonClickCount,
                                adsThreshold = adsThreshold,
                                onIncrementClickCount = {
                                    incrementClickCount()
                                    imageUrl = url
                                },
                                onShowAds = { interstitialAd.showAd() },
                                onClickAction = { checkStoragePermissions = getStoragePermission() }
                            )
                        }
                    )
                }
            }

            MeverSnackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .widthIn(max = 560.dp)
                    .padding(start = Dp24, end = Dp24, bottom = Dp40),
                message = snackbarMessage,
                duration = Long,
                actionMessage = stringResource(R.string.view),
                onClickSnackbarAction = {
                    lastExtractedAudioFile?.let { file ->
                        navigateToMusic(context, file)
                    } ?: navigateToSystemGallery(context)
                },
                onClearSnackbar = {
                    snackbarMessage = ""
                    lastExtractedAudioFile = null
                }
            )
        }
    }
}
