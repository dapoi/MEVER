package com.dapascript.mever.feature.home.screen

import android.app.Activity.RESULT_OK
import android.content.Context
import android.content.res.Resources
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.StartIntentSenderForResult
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale.Companion.Fit
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle.Event.ON_RESUME
import androidx.lifecycle.Lifecycle.State.RESUMED
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation3.runtime.NavKey
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.base.BaseScreen
import com.dapascript.mever.core.common.ui.attr.MeverButtonAttr.MeverButtonType.Filled
import com.dapascript.mever.core.common.ui.attr.MeverCardAttr.MeverCardArgs
import com.dapascript.mever.core.common.ui.attr.MeverIconAttr.getPlatformIcon
import com.dapascript.mever.core.common.ui.attr.MeverTopBarAttr.ActionMenu
import com.dapascript.mever.core.common.ui.attr.MeverTopBarAttr.TopBarArgs
import com.dapascript.mever.core.common.ui.component.MeverButton
import com.dapascript.mever.core.common.ui.component.MeverCard
import com.dapascript.mever.core.common.ui.component.MeverCardShimmer
import com.dapascript.mever.core.common.ui.component.MeverDeclinedPermissionDialog
import com.dapascript.mever.core.common.ui.component.MeverDialog
import com.dapascript.mever.core.common.ui.component.MeverDownloadLocationDialog
import com.dapascript.mever.core.common.ui.component.MeverEmptyItem
import com.dapascript.mever.core.common.ui.component.MeverFeatureCard
import com.dapascript.mever.core.common.ui.component.MeverIcon
import com.dapascript.mever.core.common.ui.component.MeverPermissionHandler
import com.dapascript.mever.core.common.ui.component.MeverSnackbar
import com.dapascript.mever.core.common.ui.component.MeverTextField
import com.dapascript.mever.core.common.ui.component.MeverTopBar
import com.dapascript.mever.core.common.ui.component.rememberInterstitialAd
import com.dapascript.mever.core.common.ui.component.showShadow
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp10
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1160
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp14
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp150
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp160
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp2
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp32
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp4
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp40
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp48
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp5
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp6
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp720
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.ui.theme.Dimens.DpHalf
import com.dapascript.mever.core.common.ui.theme.MeverRed
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.util.DeviceType.PHONE
import com.dapascript.mever.core.common.util.isWideTablet
import com.dapascript.mever.core.common.util.FadeSide.Bottom
import com.dapascript.mever.core.common.util.FadeSide.Top
import com.dapascript.mever.core.common.util.InAppUpdateManager
import com.dapascript.mever.core.common.util.LocalActivity
import com.dapascript.mever.core.common.util.LocalDeviceType
import com.dapascript.mever.core.common.util.PlatformType.ALL
import com.dapascript.mever.core.common.util.PlatformType.YOUTUBE
import com.dapascript.mever.core.common.util.changeToCurrentDate
import com.dapascript.mever.core.common.util.deeplink.DeeplinkNotificationManager.NOTIFICATION_ID
import com.dapascript.mever.core.common.util.fadingEdge
import com.dapascript.mever.core.common.util.getDoodleHeaderDrawable
import com.dapascript.mever.core.common.util.getExtensionFromUrl
import com.dapascript.mever.core.common.util.getPlatformType
import com.dapascript.mever.core.common.util.getStoragePermission
import com.dapascript.mever.core.common.util.highlightText
import com.dapascript.mever.core.common.util.isMusic
import com.dapascript.mever.core.common.util.isVideo
import com.dapascript.mever.core.common.util.navigateToAppSettings
import com.dapascript.mever.core.common.util.navigateToMeverFolder
import com.dapascript.mever.core.common.util.navigateToMusic
import com.dapascript.mever.core.common.util.onClickWithAds
import com.dapascript.mever.core.common.util.onCustomClick
import com.dapascript.mever.core.common.util.pasteFromClipboard
import com.dapascript.mever.core.common.util.shareContent
import com.dapascript.mever.core.common.util.state.collectAsStateValue
import com.dapascript.mever.core.common.util.storage.DownloadLocation
import com.dapascript.mever.core.common.util.storage.StorageUtil.StorageInfo
import com.dapascript.mever.core.common.util.storage.StorageUtil.getStorageInfo
import com.dapascript.mever.core.common.util.storage.StorageUtil.isStorageFull
import com.dapascript.mever.core.common.util.syncFileToGallery
import com.dapascript.mever.core.data.deeplink.event.DeeplinkEvent
import com.dapascript.mever.core.data.deeplink.event.DeeplinkEvent.DownloadResult
import com.dapascript.mever.core.data.deeplink.event.DeeplinkEvent.ImageGenerator
import com.dapascript.mever.core.data.deeplink.event.DeeplinkEvent.SettingQuickDownload
import com.dapascript.mever.core.data.deeplink.event.DeeplinkEvent.SharedUrl
import com.dapascript.mever.core.navigation.helper.Navigator
import com.dapascript.mever.core.navigation.route.CollectionScreenRoute.CollectionContentDetailRoute
import com.dapascript.mever.core.navigation.route.CollectionScreenRoute.CollectionContentDetailRoute.Content
import com.dapascript.mever.core.navigation.route.CollectionScreenRoute.CollectionLandingRoute
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolAiImageGeneratorResultRoute
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolLandingRoute
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolLandingRoute.FeatureCard
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolLandingRoute.FeatureCard.QuickToolType.AI_IMAGE
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolLandingRoute.FeatureCard.QuickToolType.ART_IMAGE
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolLandingRoute.FeatureCard.QuickToolType.AUDIO_EXTRACTOR
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolLandingRoute.FeatureCard.QuickToolType.FIND_IMAGE
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolLandingRoute.FeatureCard.QuickToolType.MEDIA_OPTIMIZER
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolLandingRoute.FeatureCard.QuickToolType.REMOVE_BG
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolLandingRoute.FeatureCard.QuickToolType.WA
import com.dapascript.mever.core.navigation.route.SettingScreenRoute.SettingLandingRoute
import com.dapascript.mever.core.navigation.route.SettingScreenRoute.SettingQuickDownloadRoute
import com.dapascript.mever.feature.home.screen.component.HandleBottomSheetDownload
import com.dapascript.mever.feature.home.screen.component.HandleBottomSheetPlatformSupport
import com.dapascript.mever.feature.home.screen.component.HandleBottomSheetYouTubeQuality
import com.dapascript.mever.feature.home.viewmodel.HomeLandingViewModel
import com.google.android.play.core.install.model.AppUpdateType.FLEXIBLE
import com.google.android.play.core.install.model.UpdateAvailability.UPDATE_AVAILABLE
import com.ketch.DownloadModel
import com.ketch.Status.FAILED
import com.ketch.Status.PAUSED
import com.ketch.Status.SUCCESS
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.Default
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import java.io.File
import java.lang.System.currentTimeMillis
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import androidx.compose.foundation.layout.Arrangement.Center as ArrangementCenter
import com.dapascript.mever.feature.home.screen.attr.HomeLandingScreenAttr.DisplayedPlatforms
import com.dapascript.mever.feature.home.screen.attr.HomeLandingScreenAttr.OtherPlatformsCount
import com.dapascript.mever.feature.home.screen.attr.HomeLandingScreenAttr.ZeroPaddingValues
import com.dapascript.mever.feature.home.R as FeatureHomeR

@Composable
internal fun HomeLandingScreen(
    navigator: Navigator,
    viewModel: HomeLandingViewModel = hiltViewModel(),
) = with(viewModel) {
    val deviceType = LocalDeviceType.current

    BaseScreen(
        hideDefaultTopBar = true,
        useStatusBarsPadding = false,
        lockOrientation = deviceType == PHONE,
        onBackHandler = { navigator.navigateBack() }
    ) {
        var isUpdateReady by remember { mutableStateOf(false) }
        var isUpdateRefused by rememberSaveable { mutableStateOf(false) }
        val activity = LocalActivity.current
        val context = LocalContext.current
        val resources = LocalResources.current
        val isAnyDownloadActive = isAnyDownloadActive.collectAsStateValue()
        val getButtonClickCount = getButtonClickCount.collectAsStateValue()
        val adsThresholdValue = adsThreshold.collectAsStateValue()
        val scope = rememberCoroutineScope()
        val lifecycleOwner = rememberUpdatedState(LocalLifecycleOwner.current)
        val inAppUpdateManager = remember(activity) { InAppUpdateManager(activity) }
        val updateLauncher = rememberLauncherForActivityResult(
            contract = StartIntentSenderForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                snackbarMessage = resources.getString(R.string.update_downloading_in_background)
            } else shouldShowDonationOfferDialog = true
        }
        val lazyListState = rememberLazyListState()
        val syncedItems = remember { mutableSetOf<Int>() }
        val showTopFade by remember {
            derivedStateOf {
                lazyListState.firstVisibleItemIndex > 0 || lazyListState.firstVisibleItemScrollOffset > 0
            }
        }
        val showBottomFade by remember {
            derivedStateOf { lazyListState.canScrollForward }
        }
        var isInPreview by remember { mutableStateOf(false) }
        var isScreenReady by rememberSaveable { mutableStateOf(false) }

        LaunchedEffect(lifecycleOwner.value) {
            lifecycleOwner.value.lifecycle.repeatOnLifecycle(RESUMED) {
                launch {
                    yield()
                    isScreenReady = true
                }
                launch { refreshDatabase() }
            }
        }

        LaunchedEffect(Unit) {
            inAppUpdateManager.registerListener { isUpdateReady = true }
            if (hasCheckedUpdate.not()) {
                inAppUpdateManager.startUpdate(
                    updateType = FLEXIBLE,
                    updateAvailability = UPDATE_AVAILABLE,
                    launcher = updateLauncher,
                    onUpdateNotAvailable = {
                        shouldShowDonationOfferDialog = true
                    }
                )
                hasCheckedUpdate = true
            }
            withContext(IO) { storageInfo = getStorageInfo(context) }
        }

        LaunchedEffect(navigator) {
            navigator.navResult.collect { data ->
                if (data is Int) delete(data)
            }
        }

        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == ON_RESUME) {
                    isInPreview = false
                    if (isUpdateRefused.not()) {
                        inAppUpdateManager.checkForDownloadedUpdate { isUpdateReady = true }
                    }
                }
            }
            lifecycleOwner.value.lifecycle.addObserver(observer)

            onDispose {
                lifecycleOwner.value.lifecycle.removeObserver(observer)
                inAppUpdateManager.unregisterListener()
            }
        }

        MeverDialog(
            showDialog = isUpdateReady && isUpdateRefused.not(),
            image = null,
            title = stringResource(R.string.update_available),
            description = stringResource(R.string.update_has_completed),
            primaryActionLabel = stringResource(R.string.ok),
            secondaryActionLabel = stringResource(R.string.later),
            onClickPrimaryAction = {
                inAppUpdateManager.completeUpdate()
                isUpdateReady = false
            },
            onClickSecondaryAction = {
                isUpdateReady = false
                isUpdateRefused = true
                shouldShowDonationOfferDialog = true
            }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .fadingEdge(
                    side = Top,
                    isVisible = showTopFade
                )
                .fadingEdge(
                    side = Bottom,
                    isVisible = showBottomFade
                )
        ) {
            HomeLandingContent(
                modifier = Modifier
                    .matchParentSize()
                    .padding(horizontal = if (deviceType == PHONE) Dp24 else Dp32),
                viewModel = this@with,
                context = context,
                activity = activity,
                scope = scope,
                navigator = navigator,
                getButtonClickCount = getButtonClickCount,
                adsThreshold = adsThresholdValue,
                showBadge = isAnyDownloadActive,
                isInPreview = isInPreview,
                isScreenReady = isScreenReady,
                lazyListState = lazyListState,
                syncedItems = syncedItems,
                onIsInPreviewChange = { isInPreview = it }
            )
        }
    }
}

@Composable
private fun HomeLandingContent(
    viewModel: HomeLandingViewModel,
    context: Context,
    activity: ComponentActivity,
    scope: CoroutineScope,
    navigator: Navigator,
    getButtonClickCount: Int,
    adsThreshold: Int,
    showBadge: Boolean,
    isInPreview: Boolean,
    isScreenReady: Boolean,
    syncedItems: MutableSet<Int>,
    modifier: Modifier = Modifier,
    lazyListState: LazyListState = rememberLazyListState(),
    onIsInPreviewChange: (Boolean) -> Unit
) = with(viewModel) {
    val downloadList = downloadList.collectAsStateValue()
    val downloaderResponseState = downloaderResponseState.collectAsStateValue()
    val youtubeResolutions = youtubeResolutions.collectAsStateValue()
    val showSupportedPlatform = showSupportedPlatform.collectAsStateValue()
    val downloadLocation = downloadLocation.collectAsStateValue()
    val isImageAiEnabled = isImageAiEnabled.collectAsStateValue()
    val isGoImgEnabled = isGoImgEnabled.collectAsStateValue()
    val deeplinkEvent = deeplinkEvent.collectAsStateValue()
    val isProActive = isProActive.collectAsStateValue()
    val resources = LocalResources.current
    val deviceType = LocalDeviceType.current
    val featuresCard = remember(context, isImageAiEnabled, isGoImgEnabled) {
        getFeatureCards(context, isImageAiEnabled, isGoImgEnabled)
    }
    var showLoading by remember { mutableStateOf(false) }
    var showYoutubeChooseQualityModal by remember { mutableStateOf(false) }
    var randomDonateDialogOffer by remember { mutableIntStateOf(0) }
    var checkStoragePermissions by remember { mutableStateOf<List<String>>(emptyList()) }
    var showDeleteDialog by remember { mutableStateOf<Int?>(null) }
    var showFailedDialog by remember { mutableStateOf<Int?>(null) }
    var showUnsupportedYouTubeDialog by remember { mutableStateOf(false) }
    var showPlatformSupportDialog by remember { mutableStateOf(false) }
    var showDownloadLocationDialog by remember { mutableStateOf(false) }
    var isStorageFull by remember { mutableStateOf(false) }
    var isPlaylistNotSupported by remember { mutableStateOf(false) }
    var loadingItemIndex by remember { mutableStateOf<Int?>(null) }
    var isDownloadProcessing by remember { mutableStateOf(false) }
    val onClickCardAction: (DownloadModel) -> Unit = remember(downloadList, context, navigator) {
        { download ->
            with(download) {
                when (status) {
                    SUCCESS -> {
                        if (isMusic(fileName).not()) {
                            val mediaDownloads = downloadList.orEmpty().filterNot {
                                isMusic(it.fileName) || it.status != SUCCESS
                            }
                            navigator.navigate(
                                CollectionContentDetailRoute(
                                    contents = mediaDownloads.map {
                                        Content(
                                            id = it.id,
                                            isVideo = isVideo(it.path),
                                            media = it.path,
                                            fileName = it.fileName
                                        )
                                    },
                                    initialIndex = mediaDownloads.indexOfFirst { it.id == id }
                                )
                            )
                        } else {
                            navigateToMusic(
                                context = context,
                                file = File(path)
                            )
                        }
                    }

                    FAILED -> showFailedDialog = id
                    PAUSED -> resumeDownload(id)
                    else -> {
                        if (total <= 0L) {
                            snackbarMessage = resources.getString(R.string.cannot_pause_large_file)
                            contentId = id
                        } else pauseDownload(id)
                    }
                }
            }
        }
    }
    val interstitialController = rememberInterstitialAd(isProActive = isProActive) {
        checkStoragePermissions = getStoragePermission()
    }
    val notificationManager = remember(context) {
        NotificationManagerCompat.from(context)
    }

    BackHandler {
        if (showBadge || showLoading) activity.moveTaskToBack(true) else activity.finish()
    }

    LaunchedEffect(downloadList) {
        downloadList
            ?.filter { it.status == SUCCESS && it.id !in syncedItems }
            ?.forEach {
                syncFileToGallery(
                    context,
                    File(it.path)
                )
                syncedItems.add(it.id)
            }
    }

    LaunchedEffect(downloaderResponseState) {
        downloaderResponseState.handleUiState(
            onLoading = { showLoading = true },
            onSuccess = { showLoading = false },
            onFailed = { showLoading = false }
        )
    }

    LaunchedEffect(randomDonateDialogOffer, shouldShowDonationOfferDialog, isProActive) {
        delay(1.seconds)
        if (isProActive.not() && shouldShowDonationOfferDialog) {
            (0..2).random(Random).also { randomValue ->
                randomDonateDialogOffer = randomValue
                shouldShowDonationOfferDialog = false
            }
        }
    }

    if (checkStoragePermissions.isNotEmpty()) {
        MeverPermissionHandler(
            permissions = checkStoragePermissions,
            onGranted = {
                checkStoragePermissions = emptyList()
                checkStateBeforeDownload(
                    urlSocialMediaState = urlSocialMediaState,
                    storageInfo = storageInfo,
                    onActionStorageFull = {
                        isStorageFull = true
                        errorMessage = resources.getString(R.string.storage_full)
                    },
                    onActionIsContentPlaylist = {
                        isPlaylistNotSupported = true
                        errorMessage = resources.getString(R.string.playlist_not_supported)
                    },
                    onActionIsContentYT = {
                        if (youtubeResolutions.isNotEmpty()) showYoutubeChooseQualityModal = true
                        else showUnsupportedYouTubeDialog = true
                    },
                    onActionDownload = { getApiDownloader() }
                )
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

    HandleDeeplinkEvent(
        viewModel = viewModel,
        context = context,
        navigator = navigator,
        getButtonClickCount = getButtonClickCount,
        adsThreshold = adsThreshold,
        isProActive = isProActive,
        deeplinkEvent = deeplinkEvent,
        onShowAds = { interstitialController.showAd() },
        onRequestStoragePermission = { checkStoragePermissions = getStoragePermission() }
    )

    HandleBottomSheetDownload(
        modifier = Modifier.wrapContentSize(),
        listContent = contents,
        isDownloadProcessing = isDownloadProcessing,
        isInPreview = isInPreview,
        loadingItemIndex = loadingItemIndex,
        isProActive = isProActive,
        downloadLocation = downloadLocation,
        onClickSavedLocation = { showDownloadLocationDialog = true },
        onClickDownload = { urls ->
            isDownloadProcessing = true
            scope.launch {
                val byUrl = contents.associateBy { it.downloadUrl }
                val semaphore = Semaphore(3)

                try {
                    supervisorScope {
                        val preparedTasks = urls.map { url ->
                            async(IO) {
                                semaphore.withPermit {
                                    runCatching {
                                        val content = byUrl[url] ?: return@runCatching null
                                        val extension = getExtensionFromUrl(
                                            url = url,
                                            extensionFromResponse = content.type
                                        ) ?: run {
                                            val type = content.type.lowercase()
                                            when {
                                                type.contains("video") || url.contains("mp4") -> ".mp4"
                                                type.contains("image") || url.contains("jpg") || url.contains(
                                                    "jpeg"
                                                ) -> ".jpg"

                                                type.contains("audio") || url.contains("mp3") -> ".mp3"
                                                else -> ".jpg"
                                            }
                                        }
                                        Triple(url, content, extension)
                                    }.getOrNull()
                                }
                            }
                        }

                        preparedTasks.forEachIndexed { index, task ->
                            val result = task.await()
                            if (result != null) {
                                val [url, content, extension] = result
                                val timeStamp = changeToCurrentDate(currentTimeMillis())
                                val fileName = content.fileName.ifEmpty {
                                    "MEVER_${timeStamp}_${index}${extension}"
                                }

                                startDownload(
                                    url = url,
                                    fileName = fileName,
                                    thumbnail = content.thumbnail
                                )
                                delay(100.milliseconds)
                            }
                        }
                    }
                } finally {
                    notificationManager.cancel(NOTIFICATION_ID)
                    isDownloadProcessing = false
                    contents = emptyList()
                }
            }
        },
        onClickPreview = { index ->
            loadingItemIndex = index
            scope.launch {
                try {
                    val processedContents = withContext(Default) {
                        contents.getOrNull(index)?.let { content ->
                            val extension = getExtensionFromUrl(
                                url = content.downloadUrl,
                                extensionFromResponse = content.type
                            ).orEmpty()

                            Content(
                                id = index,
                                isPreview = true,
                                isVideo = isVideo(extension),
                                media = content.downloadUrl,
                                fileName = content.fileName
                            )
                        }
                    }

                    if (loadingItemIndex == index && processedContents != null) {
                        onIsInPreviewChange(true)
                        delay(150.milliseconds)
                        navigator.navigate(
                            CollectionContentDetailRoute(
                                contents = listOf(processedContents),
                                initialIndex = index
                            )
                        )
                    }
                } finally {
                    if (loadingItemIndex == index) loadingItemIndex = null
                }
            }
        },
        onClickDismiss = {
            notificationManager.cancel(NOTIFICATION_ID)
            loadingItemIndex = null
            onIsInPreviewChange(false)
            contents = emptyList()
        }
    )

    HandleBottomSheetYouTubeQuality(
        showBottomSheet = showYoutubeChooseQualityModal,
        qualityListProvider = {
            youtubeResolutions.takeIf {
                urlSocialMediaState.text.contains("music").not()
            } ?: listOf(youtubeResolutions.lastOrNull().orEmpty())
        },
        onApplyQuality = { quality ->
            showYoutubeChooseQualityModal = false
            selectedQuality = quality
            getApiDownloader()
        },
        onDismiss = { showYoutubeChooseQualityModal = false }
    )

    HandleBottomSheetPlatformSupport(
        modifier = Modifier.wrapContentSize(),
        showPlatformSupportDialog = showPlatformSupportDialog,
        youtubeResolutions = youtubeResolutions,
        onDismiss = { showPlatformSupportDialog = false }
    )

    MeverDownloadLocationDialog(
        showDialog = showDownloadLocationDialog,
        currentLocation = downloadLocation,
        onOpenFolder = { navigateToMeverFolder(context, downloadLocation) },
        onChangeLocation = {
            navigator.navigate(SettingLandingRoute(showDownloadLocationDialog = true))
        },
        onDismiss = { showDownloadLocationDialog = false }
    )

    MeverDialog(
        showDialog = showUnsupportedYouTubeDialog,
        description = stringResource(R.string.unsupported_yt),
        primaryActionLabel = stringResource(R.string.ok),
        secondaryActionLabel = null,
        onClickPrimaryAction = { showUnsupportedYouTubeDialog = false }
    )

    MeverDialog(
        showDialog = isProActive.not() && randomDonateDialogOffer == 1,
        image = R.drawable.ic_coffee,
        title = stringResource(R.string.thanks),
        description = stringResource(R.string.donation_desc),
        primaryActionLabel = stringResource(R.string.sure),
        secondaryActionLabel = stringResource(R.string.later),
        onClickPrimaryAction = {
            randomDonateDialogOffer = 0
            navigator.navigateToSettingScreen(showQrisDialog = true)
        },
        onClickSecondaryAction = { randomDonateDialogOffer = 0 }
    )

    MeverDialog(
        showDialog = errorMessage.isNotEmpty(),
        title = stringResource(R.string.error_title),
        description = errorMessage,
        secondaryActionLabel = if (isPlaylistNotSupported) null else stringResource(R.string.cancel),
        primaryActionLabel = stringResource(
            if (isStorageFull || isPlaylistNotSupported) R.string.ok else R.string.retry
        ),
        onClickPrimaryAction = {
            when {
                isStorageFull -> isStorageFull = false
                isPlaylistNotSupported -> isPlaylistNotSupported = false
                else -> getApiDownloader()
            }
            errorMessage = ""
            notificationManager.cancel(NOTIFICATION_ID)
        },
        onClickSecondaryAction = {
            isStorageFull = false
            errorMessage = ""
            notificationManager.cancel(NOTIFICATION_ID)
        }
    )

    showDeleteDialog?.let { id ->
        MeverDialog(
            showDialog = true,
            image = null,
            title = stringResource(R.string.delete_title),
            description = stringResource(R.string.delete_desc),
            primaryActionLabel = stringResource(R.string.delete_button),
            onClickPrimaryAction = {
                delete(id)
                showDeleteDialog = null
            },
            onClickSecondaryAction = { showDeleteDialog = null }
        )
    }

    showFailedDialog?.let { id ->
        MeverDialog(
            showDialog = true,
            title = stringResource(R.string.download_failed_title),
            description = stringResource(R.string.download_failed_desc),
            primaryActionLabel = stringResource(R.string.delete_button),
            secondaryActionLabel = stringResource(R.string.retry),
            onDismiss = { showFailedDialog = null },
            onClickPrimaryAction = {
                delete(id)
                showFailedDialog = null
            },
            onClickSecondaryAction = {
                retryDownload(id)
                showFailedDialog = null
            }
        )
    }

    val collectionLabel = stringResource(R.string.collection)
    val topBarArgs = remember(isProActive, resources, showBadge, collectionLabel, navigator) {
        TopBarArgs(
            iconBack = if (isProActive) R.drawable.ic_mever_pro else R.drawable.ic_mever,
            actionMenus = getListActionMenu(
                resources = resources,
                hasDownloadProgress = showBadge
            ).map { [name, resource] ->
                ActionMenu(
                    icon = resource,
                    nameIcon = name,
                    showBadge = showBadge && name == collectionLabel,
                ) {
                    navigator.handleClickActionMenu(
                        resources = resources,
                        name = name
                    )
                }
            }
        )
    }

    CompositionLocalProvider(LocalOverscrollFactory provides null) {
        BoxWithConstraints(
            modifier = modifier,
            contentAlignment = TopCenter
        ) {
            val isWideTablet = isWideTablet(deviceType)
            val contentMaxWidth = when {
                deviceType == PHONE -> maxWidth
                isWideTablet -> Dp1160
                else -> Dp720
            }
            val maxRecentCount = when {
                deviceType == PHONE -> 3
                isWideTablet -> 6
                else -> 4
            }
            val recentDownloads = remember(downloadList, maxRecentCount) {
                downloadList.orEmpty().take(maxRecentCount)
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = contentMaxWidth)
                    .fillMaxWidth(),
                state = lazyListState
            ) {
                item(key = "top_bar", contentType = "top_bar") {
                    MeverTopBar(
                        modifier = Modifier.fillMaxWidth(),
                        topBarArgs = topBarArgs
                    )
                }
                if (deviceType != PHONE) {
                    item(key = "tablet_hero_bento", contentType = "tablet_hero_bento") {
                        TabletHeroDownloaderBanner(
                            isWideTablet = isWideTablet,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = Dp16),
                            downloaderContent = {
                                DownloaderSection(
                                    modifier = Modifier.fillMaxWidth(),
                                    context = context,
                                    isLoading = showLoading,
                                    showSupportedPlatform = showSupportedPlatform,
                                    downloadLocation = downloadLocation,
                                    getButtonClickCount = getButtonClickCount,
                                    adsThreshold = adsThreshold,
                                    onIncrementClickCount = { incrementClickCount() },
                                    urlProvider = { urlSocialMediaState },
                                    onShowAds = { url ->
                                        interstitialController.showAd()
                                        urlSocialMediaState.setTextAndPlaceCursorAtEnd(url)
                                    },
                                    onClickSeeSupportedPlatform = { showPlatformSupportDialog = true },
                                    onClickSavedLocation = { showDownloadLocationDialog = true },
                                    onClickDownload = { url ->
                                        checkStoragePermissions = getStoragePermission()
                                        urlSocialMediaState.setTextAndPlaceCursorAtEnd(url)
                                    }
                                )
                            }
                        )
                    }
                    item(key = "quick_tools", contentType = "quick_tools") {
                        QuickToolsSection(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = Dp24),
                            featuresCard = featuresCard,
                            isPhoneDevice = false,
                            columns = if (isWideTablet) 3 else 2,
                            isProActive = isProActive
                        ) { route -> navigator.navigate(route) }
                    }
                    item(key = "recently_downloaded", contentType = "recently_downloaded") {
                        RecentlyDownloadedSection(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = Dp32)
                                .navigationBarsPadding(),
                            downloadList = recentDownloads,
                            isScreenReady = isScreenReady,
                            columns = if (isWideTablet) 2 else 1,
                            onClickViewAll = { navigator.navigateToCollectionScreen() },
                            onClickDelete = { showDeleteDialog = it.id },
                            onClickShare = {
                                shareContent(context = context, contentPath = it.path)
                            },
                            onClickLong = { showDeleteDialog = it.id },
                            onClickCard = onClickCardAction
                        )
                    }
                } else {
                    item(key = "header", contentType = "header") {
                        HeaderSection(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = Dp6)
                        )
                    }
                    item(key = "downloader", contentType = "downloader") {
                        DownloaderSection(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = Dp16),
                            context = context,
                            isLoading = showLoading,
                            showSupportedPlatform = showSupportedPlatform,
                            downloadLocation = downloadLocation,
                            getButtonClickCount = getButtonClickCount,
                            adsThreshold = adsThreshold,
                            onIncrementClickCount = { incrementClickCount() },
                            urlProvider = { urlSocialMediaState },
                            onShowAds = { url ->
                                interstitialController.showAd()
                                urlSocialMediaState.setTextAndPlaceCursorAtEnd(url)
                            },
                            onClickSeeSupportedPlatform = { showPlatformSupportDialog = true },
                            onClickSavedLocation = { showDownloadLocationDialog = true },
                            onClickDownload = { url ->
                                checkStoragePermissions = getStoragePermission()
                                urlSocialMediaState.setTextAndPlaceCursorAtEnd(url)
                            }
                        )
                    }
                    item(key = "quick_tools", contentType = "quick_tools") {
                        QuickToolsSection(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = Dp32),
                            featuresCard = featuresCard,
                            isPhoneDevice = true,
                            columns = 2,
                            isProActive = isProActive
                        ) { route -> navigator.navigate(route) }
                    }
                    item(key = "recently_downloaded", contentType = "recently_downloaded") {
                        RecentlyDownloadedSection(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = Dp32)
                                .navigationBarsPadding(),
                            downloadList = recentDownloads,
                            isScreenReady = isScreenReady,
                            columns = 1,
                            onClickViewAll = { navigator.navigateToCollectionScreen() },
                            onClickDelete = { showDeleteDialog = it.id },
                            onClickShare = {
                                shareContent(context = context, contentPath = it.path)
                            },
                            onClickLong = { showDeleteDialog = it.id },
                            onClickCard = onClickCardAction
                        )
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = Dp24, end = Dp24, bottom = Dp48)
            .navigationBarsPadding(),
        contentAlignment = BottomCenter
    ) {
        MeverSnackbar(
            message = snackbarMessage,
            actionMessage = if (contentId != null) stringResource(R.string.cancel) else null,
            snackbarColor = if (contentId != null) MeverRed else colors.alwaysPurple,
            onClickSnackbarAction = {
                contentId?.let { delete(it) }
            },
            onClearSnackbar = {
                snackbarMessage = ""
                contentId = null
            }
        )
    }
}

@Composable
private fun TabletHeroDownloaderBanner(
    isWideTablet: Boolean,
    modifier: Modifier = Modifier,
    downloaderContent: @Composable () -> Unit
) {
    if (isWideTablet) {
        Row(
            modifier = modifier,
            verticalAlignment = CenterVertically,
            horizontalArrangement = spacedBy(Dp32)
        ) {
            HeaderSection(modifier = Modifier.weight(0.9f))
            Box(modifier = Modifier.weight(1.1f)) {
                downloaderContent()
            }
        }
    } else {
        Column(
            modifier = modifier,
            verticalArrangement = spacedBy(Dp16)
        ) {
            HeaderSection(modifier = Modifier.fillMaxWidth())
            downloaderContent()
        }
    }
}

@Composable
private fun HeaderSection(modifier: Modifier = Modifier) {
    val deviceType = LocalDeviceType.current
    val titleText = stringResource(R.string.downloader_title)
    val targetText = stringResource(R.string.target_title)
    val highlightColor = colors.alwaysPurple
    val highlightedTitle = remember(titleText, targetText, highlightColor) {
        highlightText(
            text = titleText,
            target = targetText,
            color = highlightColor
        )
    }

    Row(
        modifier = modifier,
        verticalAlignment = CenterVertically,
        horizontalArrangement = SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(if (deviceType == PHONE) 1f else 1.25f),
            verticalArrangement = spacedBy(Dp6)
        ) {
            Text(
                text = highlightedTitle,
                color = colors.blackWhite,
                style = typography.h2
            )
            Text(
                text = stringResource(R.string.downloader_desc),
                style = typography.body3,
                color = colors.alwaysGray
            )
        }
        Image(
            modifier = Modifier
                .weight(if (deviceType == PHONE) 1f else 0.75f)
                .then(
                    if (deviceType != PHONE) Modifier.sizeIn(maxHeight = Dp150) else Modifier
                ),
            painter = painterResource(id = getDoodleHeaderDrawable()),
            contentScale = Fit,
            contentDescription = null
        )
    }
}

@Composable
private fun DownloaderSection(
    context: Context,
    showSupportedPlatform: Boolean,
    downloadLocation: DownloadLocation,
    isLoading: Boolean,
    getButtonClickCount: Int,
    adsThreshold: Int,
    modifier: Modifier = Modifier,
    urlProvider: () -> TextFieldState,
    onIncrementClickCount: () -> Unit,
    onShowAds: (String) -> Unit,
    onClickSeeSupportedPlatform: () -> Unit,
    onClickSavedLocation: () -> Unit,
    onClickDownload: (String) -> Unit
) {
    val urlState = urlProvider()

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(Dp24),
        colors = CardDefaults.cardColors(containerColor = colors.whiteDarkGray),
        elevation = CardDefaults.cardElevation(defaultElevation = Dp2)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Dp16, horizontal = Dp12),
                verticalArrangement = ArrangementCenter
            ) {
                MeverTextField(
                    context = context,
                    state = urlState,
                    modifier = Modifier.fillMaxWidth(),
                    showBackgroundAndShadow = false,
                    leadingContent = {
                        Box(
                            modifier = Modifier
                                .size(Dp40)
                                .clip(CircleShape)
                                .background(colors.lightSoftPurpleDark),
                            contentAlignment = Center
                        ) {
                            Icon(
                                modifier = Modifier.clickable {
                                    pasteFromClipboard(context)?.let { urlState.setTextAndPlaceCursorAtEnd(it) }
                                },
                                painter = painterResource(id = R.drawable.ic_link),
                                tint = colors.alwaysPurple,
                                contentDescription = null
                            )
                        }
                    },
                    trailingContent = {
                        DownloaderActionButton(
                            urlState = urlState,
                            isLoading = isLoading,
                            getButtonClickCount = getButtonClickCount,
                            adsThreshold = adsThreshold,
                            onIncrementClickCount = onIncrementClickCount,
                            onShowAds = onShowAds,
                            onClickDownload = onClickDownload
                        )
                    }
                )
                if (showSupportedPlatform) {
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = Dp16),
                        thickness = DpHalf,
                        color = colors.lightGrayGray
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = CenterVertically,
                        horizontalArrangement = SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.platforms_supported),
                            style = typography.label3,
                            color = colors.alwaysGray
                        )
                        Row(
                            modifier = Modifier.onCustomClick { onClickSeeSupportedPlatform() },
                            verticalAlignment = CenterVertically,
                            horizontalArrangement = spacedBy(Dp16)
                        ) {
                            Row(horizontalArrangement = spacedBy(Dp6)) {
                                DisplayedPlatforms.forEach { type ->
                                    MeverIcon(
                                        icon = getPlatformIcon(type.platformName),
                                        iconShadowColor = colors.purpleTransparent,
                                        iconBackgroundColor = colors.whiteDark,
                                        iconSize = Dp24,
                                        iconPadding = Dp5
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(Dp24)
                                        .showShadow(colors.purpleTransparent)
                                        .background(
                                            color = colors.lightSoftPurpleDark,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Center
                                ) {
                                    Text(
                                        text = "+$OtherPlatformsCount",
                                        textAlign = TextAlign.Center,
                                        style = typography.bodyBold3,
                                        color = colors.alwaysPurple
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.lightSoftPurpleDarkPurple)
                    .onCustomClick { onClickSavedLocation() }
                    .padding(horizontal = Dp16, vertical = Dp10),
                horizontalArrangement = SpaceBetween,
                verticalAlignment = CenterVertically
            ) {
                Row(
                    verticalAlignment = CenterVertically,
                    horizontalArrangement = spacedBy(Dp6)
                ) {
                    Icon(
                        modifier = Modifier.size(Dp14),
                        painter = painterResource(R.drawable.ic_folder),
                        tint = colors.purpleSoftPurple,
                        contentDescription = null
                    )
                    Text(
                        text = stringResource(R.string.saved_to_label),
                        style = typography.label3,
                        color = colors.blackWhite.copy(alpha = 0.65f)
                    )
                }
                Row(
                    verticalAlignment = CenterVertically,
                    horizontalArrangement = spacedBy(Dp4)
                ) {
                    Text(
                        text = downloadLocation.displayPath,
                        style = typography.labelBold2,
                        color = colors.purpleSoftPurple,
                        maxLines = 1
                    )
                    Icon(
                        modifier = Modifier.size(Dp12),
                        imageVector = ImageVector.vectorResource(R.drawable.ic_arrow_started),
                        tint = colors.purpleSoftPurple,
                        contentDescription = null
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloaderActionButton(
    urlState: TextFieldState,
    isLoading: Boolean,
    getButtonClickCount: Int,
    adsThreshold: Int,
    onIncrementClickCount: () -> Unit,
    onShowAds: (String) -> Unit,
    onClickDownload: (String) -> Unit
) {
    val isSupportedUrl by remember(urlState) {
        derivedStateOf { getPlatformType(urlState.text.toString().trim()) != ALL }
    }

    MeverButton(
        modifier = Modifier.size(Dp40),
        title = "",
        buttonType = Filled(
            backgroundColor = colors.alwaysPurple,
            contentColor = colors.alwaysWhiteBlack
        ),
        shape = CircleShape,
        isEnabled = isSupportedUrl && isLoading.not(),
        isLoading = isLoading
    ) {
        val trimmedUrl = urlState.text.toString().trim()
        onClickWithAds(
            buttonClickCount = getButtonClickCount,
            adsThreshold = adsThreshold,
            onIncrementClickCount = onIncrementClickCount,
            onShowAds = { onShowAds(trimmedUrl) },
            onClickAction = { if (isLoading.not()) onClickDownload(trimmedUrl) }
        )
    }
}

@Composable
private fun QuickToolsSection(
    featuresCard: List<FeatureCard>,
    isPhoneDevice: Boolean,
    columns: Int,
    isProActive: Boolean,
    modifier: Modifier = Modifier,
    onClick: (NavKey) -> Unit
) {
    val visibleCount = if (columns >= 3) 3 else 2
    val visibleRows = remember(featuresCard, visibleCount, columns) {
        featuresCard.take(visibleCount).chunked(columns)
    }

    Column(
        modifier = modifier,
        verticalArrangement = spacedBy(Dp16)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Dp8),
            verticalAlignment = CenterVertically,
            horizontalArrangement = SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.quick_tools),
                style = typography.h3,
                color = colors.blackWhite
            )
            if (isPhoneDevice || featuresCard.size > visibleCount) Text(
                modifier = Modifier.onCustomClick {
                    onClick(QuickToolLandingRoute(featureCards = featuresCard))
                },
                text = stringResource(R.string.all_tools),
                style = typography.bodyBold2,
                color = colors.alwaysPurple
            )
        }

        visibleRows.forEach { rowCards ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = spacedBy(Dp16)
            ) {
                rowCards.forEach { data ->
                    MeverFeatureCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        icon = data.icon,
                        title = data.featureName,
                        desc = data.featureDesc,
                        cardColor = data.toolsType.getCardColor(),
                        maxLinesDesc = 2,
                        titleStyle = typography.bodyBold2,
                        descStyle = typography.body3,
                        showProBadge = data.toolsType.isPro && isProActive.not()
                    ) { onClick(data.toolsType.getRoute()) }
                }
                repeat(columns - rowCards.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun RecentlyDownloadedSection(
    downloadList: List<DownloadModel>,
    isScreenReady: Boolean,
    modifier: Modifier = Modifier,
    columns: Int = 1,
    onClickViewAll: () -> Unit,
    onClickDelete: (DownloadModel) -> Unit,
    onClickShare: (DownloadModel) -> Unit,
    onClickLong: (DownloadModel) -> Unit,
    onClickCard: (DownloadModel) -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = spacedBy(Dp24)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = CenterVertically,
            horizontalArrangement = SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.recently_downloaded),
                style = typography.h3,
                color = colors.blackWhite
            )
            if (isScreenReady && downloadList.isNotEmpty()) Text(
                modifier = Modifier.onCustomClick { onClickViewAll() },
                text = stringResource(R.string.view_all),
                style = typography.bodyBold2,
                color = colors.alwaysPurple
            )
        }

        AnimatedVisibility(
            visible = isScreenReady,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val effectiveColumns = columns.coerceAtMost(downloadList.size)
            if (downloadList.isEmpty()) {
                MeverEmptyItem(
                    modifier = Modifier.fillMaxWidth(),
                    imageSize = Dp160,
                    title = stringResource(R.string.no_downloads),
                    description = stringResource(R.string.empty_list_desc),
                    isHorizontal = true
                )
            } else if (effectiveColumns > 1) {
                val downloadRows = remember(downloadList, effectiveColumns) {
                    downloadList.chunked(effectiveColumns)
                }
                Column(verticalArrangement = spacedBy(Dp24)) {
                    downloadRows.forEach { rowDownloads ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = spacedBy(Dp24)
                        ) {
                            rowDownloads.forEach { download ->
                                key(download.id) {
                                    MeverCard(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(Dp12)),
                                        paddingValues = ZeroPaddingValues,
                                        cardArgs = MeverCardArgs(
                                            source = download.url,
                                            tag = download.tag,
                                            fileName = download.fileName,
                                            status = download.status,
                                            progress = download.progress,
                                            total = download.total,
                                            path = download.path,
                                            urlThumbnail = download.metaData,
                                            icon = getPlatformIcon(download.tag),
                                            iconShadowColor = colors.purpleTransparent,
                                            iconBackgroundColor = colors.whiteDark,
                                            iconSize = Dp24,
                                            iconPadding = Dp5
                                        ),
                                        onClickDelete = { onClickDelete(download) },
                                        onClickShare = { onClickShare(download) },
                                        onClickLong = { onClickLong(download) },
                                        onClickCard = { onClickCard(download) }
                                    )
                                }
                            }
                            repeat(effectiveColumns - rowDownloads.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = spacedBy(Dp24)) {
                    downloadList.forEach { download ->
                        key(download.id) {
                            MeverCard(
                                modifier = Modifier.clip(RoundedCornerShape(Dp12)),
                                paddingValues = ZeroPaddingValues,
                                cardArgs = MeverCardArgs(
                                    source = download.url,
                                    tag = download.tag,
                                    fileName = download.fileName,
                                    status = download.status,
                                    progress = download.progress,
                                    total = download.total,
                                    path = download.path,
                                    urlThumbnail = download.metaData,
                                    icon = getPlatformIcon(download.tag),
                                    iconShadowColor = colors.purpleTransparent,
                                    iconBackgroundColor = colors.whiteDark,
                                    iconSize = Dp24,
                                    iconPadding = Dp5
                                ),
                                onClickDelete = { onClickDelete(download) },
                                onClickShare = { onClickShare(download) },
                                onClickLong = { onClickLong(download) },
                                onClickCard = { onClickCard(download) }
                            )
                        }
                    }
                }
            }
        }

        if (isScreenReady.not()) {
            Column(verticalArrangement = spacedBy(Dp24)) {
                repeat(downloadList.size) {
                    MeverCardShimmer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Dp12)),
                        paddingValues = ZeroPaddingValues
                    )
                }
            }
        }
    }
}

@Composable
private fun HandleDeeplinkEvent(
    viewModel: HomeLandingViewModel,
    context: Context,
    navigator: Navigator,
    getButtonClickCount: Int,
    adsThreshold: Int,
    isProActive: Boolean,
    deeplinkEvent: DeeplinkEvent?,
    onShowAds: () -> Unit,
    onRequestStoragePermission: () -> Unit
) = with(viewModel) {
    LaunchedEffect(deeplinkEvent) {
        when (val event = deeplinkEvent) {
            is SharedUrl -> {
                urlSocialMediaState.setTextAndPlaceCursorAtEnd(event.url)
                onClickWithAds(
                    buttonClickCount = getButtonClickCount,
                    adsThreshold = adsThreshold,
                    onIncrementClickCount = { incrementClickCount() },
                    onShowAds = onShowAds,
                    onClickAction = onRequestStoragePermission
                )
            }

            is DownloadResult -> {
                urlSocialMediaState.setTextAndPlaceCursorAtEnd(event.url)
                contents = event.contents
                errorMessage = event.errorMessage
            }

            is ImageGenerator -> {
                navigator.navigate(
                    route = QuickToolAiImageGeneratorResultRoute(
                        prompt = event.prompt,
                        artStyle = event.artStyle,
                        imageResponse = event.imageResponse,
                        isFromDeeplink = true
                    )
                )
            }

            is SettingQuickDownload -> {
                if (isProActive) navigator.navigate(SettingQuickDownloadRoute)
                else Toast.makeText(
                    context,
                    context.getString(R.string.quick_download_pro_required),
                    Toast.LENGTH_LONG
                ).show()
            }

            else -> return@LaunchedEffect
        }
        consumeDeeplinkEvent()
    }
}

private fun getFeatureCards(
    context: Context,
    isImageAiEnabled: Boolean,
    isGoImgEnabled: Boolean
) = with(context) {
    listOfNotNull(
        FeatureCard(
            featureName = getString(R.string.media_optimizer),
            featureDesc = getString(R.string.media_optimizer_desc),
            icon = R.drawable.ic_media_optimizer,
            toolsType = MEDIA_OPTIMIZER
        ),
        FeatureCard(
            featureName = getString(R.string.audio_extractor),
            featureDesc = getString(R.string.audio_extractor_desc),
            icon = R.drawable.ic_audio_extractor,
            toolsType = AUDIO_EXTRACTOR
        ),
        FeatureCard(
            featureName = getString(R.string.remove_bg),
            featureDesc = getString(R.string.remove_bg_desc),
            icon = R.drawable.ic_remove_bg,
            toolsType = REMOVE_BG
        ),
        FeatureCard(
            featureName = getString(R.string.wa_status),
            featureDesc = getString(R.string.wa_status_desc),
            icon = R.drawable.ic_wa,
            toolsType = WA
        ),
        if (isGoImgEnabled) {
            FeatureCard(
                featureName = getString(R.string.images_finder),
                featureDesc = getString(R.string.images_finder_desc),
                icon = R.drawable.ic_find_image,
                toolsType = FIND_IMAGE
            )
        } else null,
        if (isImageAiEnabled) {
            FeatureCard(
                featureName = getString(R.string.ai_image_generator),
                featureDesc = getString(R.string.ai_image_generator_desc),
                icon = R.drawable.ic_awesome,
                toolsType = AI_IMAGE
            )
        } else null,
        FeatureCard(
            featureName = getString(R.string.art_image),
            featureDesc = getString(R.string.art_image_desc),
            icon = R.drawable.ic_art_gallery,
            toolsType = ART_IMAGE
        )
    )
}

private fun checkStateBeforeDownload(
    urlSocialMediaState: TextFieldState,
    storageInfo: StorageInfo?,
    onActionStorageFull: () -> Unit,
    onActionIsContentPlaylist: () -> Unit,
    onActionIsContentYT: () -> Unit,
    onActionDownload: () -> Unit
) = when {
    isStorageFull(storageInfo) -> onActionStorageFull()
    urlSocialMediaState.text.contains("playlist") -> onActionIsContentPlaylist()
    getPlatformType(urlSocialMediaState.text.toString()) == YOUTUBE -> onActionIsContentYT()
    else -> onActionDownload()
}

private fun getListActionMenu(
    resources: Resources,
    hasDownloadProgress: Boolean
) = listOf(
    resources.getString(
        R.string.collection
    ) to if (hasDownloadProgress) FeatureHomeR.drawable.ic_notification
    else FeatureHomeR.drawable.ic_collection,
    resources.getString(
        R.string.settings
    ) to FeatureHomeR.drawable.ic_setting
)

private fun Navigator.handleClickActionMenu(
    resources: Resources,
    name: String
) = when (name) {
    resources.getString(R.string.collection) -> navigateToCollectionScreen()
    resources.getString(R.string.settings) -> navigateToSettingScreen(showQrisDialog = false)
    else -> Unit
}

private fun Navigator.navigateToCollectionScreen() = navigate(CollectionLandingRoute)

private fun Navigator.navigateToSettingScreen(
    showQrisDialog: Boolean
) = navigate(SettingLandingRoute(showQrisDialog))