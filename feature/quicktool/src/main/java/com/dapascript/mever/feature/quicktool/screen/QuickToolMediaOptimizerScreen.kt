package com.dapascript.mever.feature.quicktool.screen

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageAndVideo
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment.Companion.BottomEnd
import androidx.compose.ui.Alignment.Companion.BottomStart
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.End
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.Alignment.Companion.TopEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale.Companion.Crop
import androidx.compose.ui.layout.ContentScale.Companion.Fit
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.base.BaseScreen
import com.dapascript.mever.core.common.ui.attr.MeverButtonAttr.MeverButtonType.Filled
import com.dapascript.mever.core.common.ui.attr.MeverButtonAttr.MeverButtonType.Outlined
import com.dapascript.mever.core.common.ui.attr.MeverTopBarAttr.TopBarArgs
import com.dapascript.mever.core.common.ui.component.MeverButton
import com.dapascript.mever.core.common.ui.component.MeverDialog
import com.dapascript.mever.core.common.ui.component.MeverProBadge
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp10
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1160
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp120
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp14
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp18
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp2
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp20
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp28
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp3
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp32
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp4
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp40
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp48
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp6
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp64
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp720
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.util.isWideTablet
import com.dapascript.mever.core.common.ui.theme.MeverBlack
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.isDarkMode
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.ui.theme.MeverWhite
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp32
import com.dapascript.mever.core.common.util.DeviceType.PHONE
import com.dapascript.mever.core.common.util.LocalDeviceType
import com.dapascript.mever.core.common.util.MediaInspectInfo
import com.dapascript.mever.core.common.util.MediaKind
import com.dapascript.mever.core.common.util.MediaOptimizerProcessor
import com.dapascript.mever.core.common.util.OptimizationPreset
import com.dapascript.mever.core.common.util.OptimizationPreset.BALANCED
import com.dapascript.mever.core.common.util.OptimizationPreset.COMPACT
import com.dapascript.mever.core.common.util.OptimizationPreset.HIGH_QUALITY
import com.dapascript.mever.core.common.util.OptimizationResult
import com.dapascript.mever.core.common.util.convertToTimeFormat
import com.dapascript.mever.core.common.util.getTwoDecimals
import com.dapascript.mever.core.common.util.navigateToMeverFolder
import com.dapascript.mever.core.common.util.storage.DownloadLocation
import com.dapascript.mever.core.common.util.onCustomClick
import com.dapascript.mever.core.common.util.shareContent
import com.dapascript.mever.core.common.util.state.collectAsStateValue
import com.dapascript.mever.core.navigation.helper.Navigator
import com.dapascript.mever.core.navigation.route.CollectionScreenRoute.CollectionContentDetailRoute
import com.dapascript.mever.core.navigation.route.CollectionScreenRoute.CollectionContentDetailRoute.Content
import com.dapascript.mever.core.navigation.route.SettingScreenRoute.SettingPaywallRoute
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolMediaOptimizerAttr.MediaOptimizationState
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolMediaOptimizerAttr.MediaOptimizationState.Failed
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolMediaOptimizerAttr.MediaOptimizationState.Idle
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolMediaOptimizerAttr.MediaOptimizationState.Optimizing
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolMediaOptimizerAttr.MediaOptimizationState.Success
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolMediaOptimizerAttr.MediaOptimizerUiState
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolMediaOptimizerAttr.OPTIMIZATION_PRESETS
import com.dapascript.mever.feature.quicktool.viewmodel.QuickToolMediaOptimizerViewModel
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.Arrangement.Center as ArrangementCenter

@Composable
internal fun QuickToolMediaOptimizerScreen(
    navigator: Navigator,
    viewModel: QuickToolMediaOptimizerViewModel = hiltViewModel()
) = with(viewModel) {
    val context = LocalContext.current
    val uiState = uiState.collectAsStateValue()
    val isProActive = isProActive.collectAsStateValue()
    val downloadLocation = downloadLocation.collectAsStateValue()
    var showCancelExitConfirmation by remember { mutableStateOf(value = false) }
    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = PickVisualMedia()
    ) { uri ->
        uri?.let { selectMedia(it) }
    }
    val isBusy = uiState.isOptimizing || uiState.isInspecting
    val onPickMedia = remember(isBusy, mediaPickerLauncher) {
        {
            if (isBusy.not()) {
                mediaPickerLauncher.launch(PickVisualMediaRequest(ImageAndVideo))
            }
        }
    }
    val onBack = remember(isBusy, navigator) {
        {
            if (isBusy) {
                showCancelExitConfirmation = true
            } else {
                navigator.navigateBack()
            }
        }
    }
    val onOptimize = remember(isProActive, navigator, viewModel) {
        {
            if (isProActive) {
                startOptimization()
            } else {
                navigator.navigate(SettingPaywallRoute)
            }
        }
    }
    val onPreviewMedia = remember(navigator) {
        { mediaUriOrPath: String, isVideo: Boolean ->
            navigator.navigate(
                CollectionContentDetailRoute(
                    contents = listOf(
                        Content(
                            id = mediaUriOrPath.hashCode(),
                            isVideo = isVideo,
                            fileName = "",
                            media = mediaUriOrPath,
                            isPreview = true,
                            isDeletable = false,
                            isDownloadable = false
                        )
                    ),
                    initialIndex = 0
                )
            )
        }
    }
    val onShareGeneral = remember(context) {
        { file: File ->
            shareContent(
                context = context,
                contentPath = file.absolutePath
            )
        }
    }

    MeverDialog(
        showDialog = showCancelExitConfirmation,
        image = null,
        title = stringResource(R.string.cancel_fetch_title),
        description = stringResource(R.string.cancel_fetch_desc),
        primaryActionLabel = stringResource(R.string.yes),
        onClickPrimaryAction = {
            showCancelExitConfirmation = false
            cancelOptimization()
            navigator.navigateBack()
        },
        onClickSecondaryAction = { showCancelExitConfirmation = false }
    )

    MediaOptimizerContent(
        uiState = uiState,
        isProActive = isProActive,
        downloadLocation = downloadLocation,
        onBack = onBack,
        onPickMedia = onPickMedia,
        onSelectPreset = ::selectPreset,
        onOptimize = onOptimize,
        onCancelOptimize = ::cancelOptimization,
        onClear = ::clearMedia,
        onPreviewMedia = onPreviewMedia,
        onShareGeneral = onShareGeneral
    )
}

@Composable
internal fun MediaOptimizerContent(
    uiState: MediaOptimizerUiState,
    isProActive: Boolean,
    downloadLocation: DownloadLocation,
    onBack: () -> Unit,
    onPickMedia: () -> Unit,
    onSelectPreset: (OptimizationPreset) -> Unit,
    onOptimize: () -> Unit,
    onCancelOptimize: () -> Unit,
    onClear: () -> Unit,
    onPreviewMedia: (mediaUriOrPath: String, isVideo: Boolean) -> Unit,
    onShareGeneral: (File) -> Unit
) {
    val deviceType = LocalDeviceType.current
    val listState = rememberLazyListState()
    val isCollapsed by remember(listState) {
        derivedStateOf {
            (listState.firstVisibleItemIndex > 0) || (listState.firstVisibleItemScrollOffset > 40)
        }
    }

    BaseScreen(
        lockOrientation = deviceType == PHONE,
        topBarArgs = TopBarArgs(
            title = if (isCollapsed) stringResource(R.string.media_optimizer) else ""
        ),
        onBackHandler = onBack
    ) {
        MediaOptimizerBody(
            uiState = uiState,
            isProActive = isProActive,
            downloadLocation = downloadLocation,
            listState = listState,
            isCollapsed = isCollapsed,
            onPickMedia = onPickMedia,
            onSelectPreset = onSelectPreset,
            onOptimize = onOptimize,
            onCancelOptimize = onCancelOptimize,
            onClear = onClear,
            onPreviewMedia = onPreviewMedia,
            onShareGeneral = onShareGeneral
        )
    }
}

@Composable
internal fun MediaOptimizerBody(
    uiState: MediaOptimizerUiState,
    isProActive: Boolean,
    downloadLocation: DownloadLocation,
    listState: LazyListState,
    isCollapsed: Boolean,
    onPickMedia: () -> Unit,
    onSelectPreset: (OptimizationPreset) -> Unit,
    onOptimize: () -> Unit,
    onCancelOptimize: () -> Unit,
    onClear: () -> Unit,
    onPreviewMedia: (mediaUriOrPath: String, isVideo: Boolean) -> Unit,
    onShareGeneral: (File) -> Unit
) {
    val deviceType = LocalDeviceType.current
    val canScrollDown by remember(listState) { derivedStateOf { listState.canScrollForward } }
    val headerAlpha by remember(listState) {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 0f
            else (1f - (listState.firstVisibleItemScrollOffset / 100f)).coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(uiState.optimizationState::class, uiState.selectedMedia?.uri) {
        if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
            listState.animateScrollToItem(0)
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }
            .distinctUntilChanged()
            .filter { it.not() }
            .collect {
                if (listState.firstVisibleItemIndex == 0) {
                    val headerSize = listState.layoutInfo.visibleItemsInfo
                        .firstOrNull { it.index == 0 }?.size ?: 0
                    val offset = listState.firstVisibleItemScrollOffset
                    if (headerSize > 0 && offset in 1 until headerSize) {
                        val target = if (offset < 50) 0 else 1
                        listState.animateScrollToItem(target)
                    }
                }
            }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = Dp64)
    ) {
        val isPhone = deviceType == PHONE
        val isWideTablet = isWideTablet(deviceType)
        val horizontalPadding = if (isPhone) Dp24 else Dp32
        val contentMaxWidth = if (isWideTablet) Dp1160 else Dp720

        Column(modifier = Modifier.fillMaxSize()) {
            if (isCollapsed) {
                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(),
                    thickness = Dp1,
                    color = colors.blackWhite.copy(alpha = 0.12f)
                )
            }

            CompositionLocalProvider(LocalOverscrollFactory provides null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = TopCenter
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxHeight()
                            .then(
                                if (isPhone) Modifier.fillMaxWidth()
                                else Modifier
                                    .widthIn(max = contentMaxWidth)
                                    .fillMaxWidth()
                            ),
                        state = listState,
                        contentPadding = PaddingValues(bottom = uiState.getBottomPadding())
                    ) {
                        item(key = "header", contentType = "header") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        top = Dp16,
                                        start = horizontalPadding,
                                        end = horizontalPadding,
                                        bottom = Dp4
                                    )
                                    .graphicsLayer {
                                        alpha = headerAlpha
                                        translationY = (1f - headerAlpha) * -20f
                                    },
                                verticalArrangement = spacedBy(Dp6)
                            ) {
                                Row(
                                    verticalAlignment = CenterVertically,
                                    horizontalArrangement = spacedBy(Dp10)
                                ) {
                                    Text(
                                        text = stringResource(R.string.media_optimizer),
                                        style = typography.h2.copy(fontSize = Sp32),
                                        color = colors.blackWhite
                                    )
                                    if (isProActive.not()) {
                                        MeverProBadge()
                                    }
                                }
                                Text(
                                    text = stringResource(R.string.media_optimizer_desc),
                                    style = typography.body2,
                                    color = colors.grayMutedGray
                                )
                            }
                        }

                        item(key = "studio_content", contentType = "studio_content") {
                            if (isWideTablet) {
                                TabletStudioLayout(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = horizontalPadding, end = horizontalPadding, top = Dp16),
                                    uiState = uiState,
                                    isProActive = isProActive,
                                    downloadLocation = downloadLocation,
                                    onPickMedia = onPickMedia,
                                    onSelectPreset = onSelectPreset,
                                    onOptimize = onOptimize,
                                    onCancelOptimize = onCancelOptimize,
                                    onClear = onClear,
                                    onPreviewMedia = onPreviewMedia,
                                    onShareGeneral = onShareGeneral
                                )
                            } else {
                                PhoneStudioLayout(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = horizontalPadding, end = horizontalPadding, top = Dp16),
                                    uiState = uiState,
                                    downloadLocation = downloadLocation,
                                    onPickMedia = onPickMedia,
                                    onClear = onClear,
                                    onSelectPreset = onSelectPreset,
                                    onPreviewMedia = onPreviewMedia
                                )
                            }
                        }
                    }
                }
            }

            if (isWideTablet.not()) {
                BottomOptimizerDock(
                    uiState = uiState,
                    isProActive = isProActive,
                    showDivider = canScrollDown,
                    isTablet = isPhone.not(),
                    onPickMedia = onPickMedia,
                    onOptimize = onOptimize,
                    onCancelOptimize = onCancelOptimize,
                    onClear = onClear,
                    onShareGeneral = onShareGeneral
                )
            }
        }
    }
}

@Composable
private fun PhoneStudioLayout(
    uiState: MediaOptimizerUiState,
    downloadLocation: DownloadLocation,
    onPickMedia: () -> Unit,
    onClear: () -> Unit,
    onSelectPreset: (OptimizationPreset) -> Unit,
    onPreviewMedia: (mediaUriOrPath: String, isVideo: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = spacedBy(Dp16)
    ) {
        MediaPreviewStage(
            media = uiState.selectedMedia,
            isInspecting = uiState.isInspecting,
            optimizationState = uiState.optimizationState,
            onPickMedia = onPickMedia,
            onClear = onClear,
            onPreviewMedia = onPreviewMedia
        )
        MediaStudioControls(
            uiState = uiState,
            downloadLocation = downloadLocation,
            onSelectPreset = onSelectPreset
        )
    }
}

@Composable
private fun TabletStudioLayout(
    uiState: MediaOptimizerUiState,
    isProActive: Boolean,
    downloadLocation: DownloadLocation,
    onPickMedia: () -> Unit,
    onSelectPreset: (OptimizationPreset) -> Unit,
    onOptimize: () -> Unit,
    onCancelOptimize: () -> Unit,
    onClear: () -> Unit,
    onPreviewMedia: (mediaUriOrPath: String, isVideo: Boolean) -> Unit,
    onShareGeneral: (File) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = spacedBy(Dp24),
        verticalAlignment = CenterVertically
    ) {
        MediaPreviewStage(
            modifier = Modifier.weight(1.05f),
            media = uiState.selectedMedia,
            isInspecting = uiState.isInspecting,
            optimizationState = uiState.optimizationState,
            onPickMedia = onPickMedia,
            onClear = onClear,
            onPreviewMedia = onPreviewMedia
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = spacedBy(Dp16)
        ) {
            MediaStudioControls(
                uiState = uiState,
                downloadLocation = downloadLocation,
                onSelectPreset = onSelectPreset
            )
            OptimizerActionButtons(
                uiState = uiState,
                isProActive = isProActive,
                onPickMedia = onPickMedia,
                onOptimize = onOptimize,
                onCancelOptimize = onCancelOptimize,
                onClear = onClear,
                onShareGeneral = onShareGeneral
            )
        }
    }
}

@Composable
private fun MediaStudioControls(
    uiState: MediaOptimizerUiState,
    downloadLocation: DownloadLocation,
    onSelectPreset: (OptimizationPreset) -> Unit
) {
    val haptic = LocalHapticFeedback.current

    val onPresetSelected = remember(haptic, onSelectPreset) {
        { preset: OptimizationPreset ->
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onSelectPreset(preset)
        }
    }

    if (uiState.inspectError != null) {
        ErrorBannerCard(message = uiState.inspectError)
    }

    val selectedMedia = uiState.selectedMedia
    if (selectedMedia == null) {
        if (uiState.isInspecting.not()) {
            MediaOptimizerIdleStepsCard()
        }
        return
    }

    LaunchedEffect(uiState.optimizationState is Success) {
        if (uiState.optimizationState is Success) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    AnimatedContent(
        targetState = uiState.optimizationState,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        contentKey = { it::class },
        label = "studio_controls_state"
    ) { state ->
        Column(verticalArrangement = spacedBy(Dp16)) {
            when (state) {
                is Optimizing -> {
                    LiveComparisonCard(
                        uiState = uiState,
                        footerHint = stringResource(R.string.optimizing_keep_open_hint)
                    )
                }

                is Success -> {
                    ResultComparisonCard(
                        result = state.result,
                        downloadLocation = downloadLocation
                    )
                }

                is Failed -> {
                    ErrorBannerCard(message = state.message)
                    PresetSelectorCard(
                        media = selectedMedia,
                        selectedPreset = uiState.selectedPreset,
                        onSelectPreset = onPresetSelected
                    )
                }

                Idle -> {
                    PresetSelectorCard(
                        media = selectedMedia,
                        selectedPreset = uiState.selectedPreset,
                        onSelectPreset = onPresetSelected
                    )
                }
            }
        }
    }
}

@Composable
private fun MediaPreviewStage(
    media: MediaInspectInfo?,
    isInspecting: Boolean,
    optimizationState: MediaOptimizationState,
    onPickMedia: () -> Unit,
    onClear: () -> Unit,
    onPreviewMedia: (mediaUriOrPath: String, isVideo: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBusy = isInspecting || optimizationState is Optimizing
    val successResult = (optimizationState as? Success)?.result
    val isSuccess = successResult != null
    val showDropzone = media == null && isInspecting.not()
    val cornerRadius = Dp24
    val cardShape = RoundedCornerShape(cornerRadius)

    val optimizedPhotoBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = successResult?.file?.absolutePath,
        key2 = successResult?.mediaKind
    ) {
        val outputFile = successResult?.file
        value = if (outputFile != null && successResult.mediaKind == MediaKind.PHOTO) {
            withContext(IO) { decodePreviewImageBitmap(outputFile) }
        } else {
            null
        }
    }

    val optimizedBitmap = optimizedPhotoBitmap
    val isPhotoBeforeAfter = isSuccess &&
            media?.mediaKind == MediaKind.PHOTO &&
            optimizedBitmap != null

    if (showDropzone) {
        val accentColor = colors.purpleSoftPurple
        val dashedColor = accentColor.copy(alpha = if (isDarkMode) 0.42f else 0.3f)
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            if (isDarkMode) colors.lightPurpleDarkPurple else colors.lightSoftPurpleDark,
                            if (isDarkMode) colors.whiteDarkGray else accentColor.copy(alpha = 0.08f)
                        )
                    )
                )
                .dashedRoundRectBorder(
                    cornerRadius = cornerRadius,
                    color = dashedColor,
                    strokeWidth = Dp1 + Dp1 / 2
                )
                .onCustomClick(enabled = isBusy.not()) { onPickMedia() },
            contentAlignment = Center
        ) {
            EmptyStudioHeroCard()
        }
        return
    }

    val containerShape = RoundedCornerShape(Dp20)
    val isPortrait = media != null && media.height > media.width
    val accent = colors.alwaysPurple
    val fallbackBrush = remember(accent) {
        Brush.linearGradient(
            colors = listOf(
                accent.copy(alpha = 0.28f),
                MeverBlack
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(colors.whiteDarkGray)
            .border(
                width = Dp1,
                color = colors.blackWhite.copy(alpha = 0.09f),
                shape = containerShape
            )
    ) {
        // Clean, unobstructed media preview area (tap anytime to view fullscreen)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isPortrait) {
                        Modifier.height(if (isSuccess) 320.dp else 280.dp)
                    } else {
                        Modifier
                            .heightIn(max = if (isSuccess) 248.dp else 210.dp)
                            .aspectRatio(if (isSuccess) 16f / 10f else 16f / 9f)
                    }
                )
                .background(MeverBlack)
                .onCustomClick(enabled = isBusy.not() && isPhotoBeforeAfter.not() && media != null) {
                    val outputFile = successResult?.file
                    if (outputFile != null) {
                        onPreviewMedia(
                            outputFile.absolutePath,
                            successResult.mediaKind == MediaKind.VIDEO
                        )
                    } else if (media != null) {
                        onPreviewMedia(
                            media.uri,
                            media.mediaKind == MediaKind.VIDEO
                        )
                    }
                },
            contentAlignment = Center
        ) {
            if (media != null) {
                val thumbnail = media.thumbnail
                val originalBitmap = remember(thumbnail) {
                    thumbnail?.takeIf { it.isRecycled.not() }?.asImageBitmap()
                }

                if (isPhotoBeforeAfter && originalBitmap != null) {
                    BeforeAfterPhotoCompare(
                        originalBitmap = originalBitmap,
                        optimizedBitmap = optimizedBitmap,
                        isPortrait = isPortrait,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (originalBitmap != null) {
                    if (isPortrait) {
                        Image(
                            bitmap = originalBitmap,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .blur(radius = Dp10, edgeTreatment = BlurredEdgeTreatment.Rectangle)
                                .alpha(0.55f),
                            contentScale = Crop
                        )
                    }
                    Image(
                        bitmap = originalBitmap,
                        contentDescription = media.fileName,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = if (isPortrait) Fit else Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(fallbackBrush),
                        contentAlignment = Center
                    ) {
                        if (isBusy.not()) {
                            Icon(
                                modifier = Modifier.size(Dp48),
                                painter = painterResource(R.drawable.ic_media_optimizer),
                                tint = MeverWhite.copy(alpha = 0.85f),
                                contentDescription = null
                            )
                        }
                    }
                }

                if (isBusy.not() && isPhotoBeforeAfter.not()) {
                    Row(
                        modifier = Modifier
                            .align(TopEnd)
                            .padding(Dp12)
                            .clip(CircleShape)
                            .background(MeverBlack.copy(alpha = 0.64f))
                            .padding(horizontal = Dp10, vertical = Dp6),
                        horizontalArrangement = spacedBy(Dp6),
                        verticalAlignment = CenterVertically
                    ) {
                        Icon(
                            modifier = Modifier.size(Dp16),
                            imageVector = ImageVector.vectorResource(
                                if (media.mediaKind == MediaKind.VIDEO) R.drawable.ic_play
                                else R.drawable.ic_fullscreen
                            ),
                            tint = MeverWhite,
                            contentDescription = null
                        )
                        Text(
                            text = stringResource(
                                if (media.mediaKind == MediaKind.VIDEO) R.string.preview_10s
                                else R.string.preview
                            ),
                            style = typography.labelBold2,
                            color = MeverWhite
                        )
                    }
                }
            }

            if (isInspecting) {
                StageInspectingOverlay(
                    modifier = Modifier.matchParentSize(),
                    text = stringResource(R.string.inspecting_media)
                )
            } else if (optimizationState is Optimizing) {
                StageOptimizingOverlay(
                    modifier = Modifier.matchParentSize(),
                    progress = optimizationState.progress
                )
            }
        }

        // Clean structured metadata & actions footer below the preview
        // On Success for videos, all metrics live in ResultComparisonCard so we avoid duplicate/empty footer space.
        if (media != null && (isSuccess.not() || isPhotoBeforeAfter)) {
            val meaningfulName = remember(media.fileName) { isMeaningfulFileName(media.fileName) }
            val metaSummary = remember(
                meaningfulName,
                media.mediaKind,
                media.durationMs,
                media.fileSizeBytes,
                media.width,
                media.height
            ) {
                buildList {
                    if (meaningfulName && media.mediaKind == MediaKind.VIDEO && media.durationMs > 0L) {
                        add(convertToTimeFormat(media.durationMs))
                    }
                    if (media.fileSizeBytes > 0L) {
                        add(formatFileSize(media.fileSizeBytes))
                    }
                    if (media.resolutionLabel != "—") {
                        add(media.resolutionLabel)
                    }
                }.joinToString(" • ")
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dp16, vertical = Dp12),
                horizontalArrangement = SpaceBetween,
                verticalAlignment = CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = spacedBy(Dp2)
                ) {
                    val primaryTitle = when {
                        isPhotoBeforeAfter -> stringResource(R.string.drag_to_compare)
                        meaningfulName -> media.fileName
                        media.mediaKind == MediaKind.VIDEO && media.durationMs > 0L ->
                            "${stringResource(R.string.media_type_video)} • ${
                                convertToTimeFormat(media.durationMs)
                            }"

                        media.mediaKind == MediaKind.VIDEO -> stringResource(R.string.media_type_video)
                        else -> stringResource(R.string.media_type_photo)
                    }

                    Text(
                        text = primaryTitle,
                        style = typography.bodyBold2,
                        color = colors.blackWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (isPhotoBeforeAfter.not() && metaSummary.isNotEmpty()) {
                        Text(
                            text = metaSummary,
                            style = typography.label3,
                            color = colors.grayMutedGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (isBusy.not()) {
                    successResult?.file?.let { outputFile ->
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colors.lightPurpleDarkPurple)
                                .border(
                                    width = Dp1,
                                    color = colors.purpleSoftPurple.copy(alpha = if (isDarkMode) 0.34f else 0.22f),
                                    shape = CircleShape
                                )
                                .onCustomClick {
                                    onPreviewMedia(
                                        outputFile.absolutePath,
                                        successResult.mediaKind == MediaKind.VIDEO
                                    )
                                }
                                .padding(horizontal = Dp12, vertical = Dp6),
                            horizontalArrangement = spacedBy(Dp6),
                            verticalAlignment = CenterVertically
                        ) {
                            Icon(
                                modifier = Modifier.size(Dp14),
                                painter = painterResource(R.drawable.ic_fullscreen),
                                tint = colors.purpleSoftPurple,
                                contentDescription = null
                            )
                            Text(
                                text = stringResource(R.string.preview),
                                style = typography.labelBold2,
                                color = colors.purpleSoftPurple
                            )
                        }
                    } ?: Row(
                        horizontalArrangement = spacedBy(Dp8),
                        verticalAlignment = CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colors.lightPurpleDarkPurple)
                                .border(
                                    width = Dp1,
                                    color = colors.purpleSoftPurple.copy(alpha = if (isDarkMode) 0.34f else 0.22f),
                                    shape = CircleShape
                                )
                                .onCustomClick { onPickMedia() }
                                .padding(horizontal = Dp12, vertical = Dp6),
                            horizontalArrangement = spacedBy(Dp6),
                            verticalAlignment = CenterVertically
                        ) {
                            Icon(
                                modifier = Modifier.size(Dp14),
                                painter = painterResource(R.drawable.ic_refresh),
                                tint = colors.purpleSoftPurple,
                                contentDescription = null
                            )
                            Text(
                                text = stringResource(R.string.change_video),
                                style = typography.labelBold2,
                                color = colors.purpleSoftPurple
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(Dp28)
                                .clip(CircleShape)
                                .background(colors.lightRedDarkRed)
                                .border(
                                    width = Dp1,
                                    color = colors.redSoftRed.copy(alpha = if (isDarkMode) 0.35f else 0.25f),
                                    shape = CircleShape
                                )
                                .onCustomClick { onClear() },
                            contentAlignment = Center
                        ) {
                            Icon(
                                modifier = Modifier.size(Dp14),
                                painter = painterResource(R.drawable.ic_clear),
                                tint = colors.redSoftRed,
                                contentDescription = stringResource(R.string.cancel)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BeforeAfterPhotoCompare(
    originalBitmap: ImageBitmap,
    optimizedBitmap: ImageBitmap,
    isPortrait: Boolean,
    modifier: Modifier = Modifier
) {
    var splitFraction by remember { mutableFloatStateOf(0.72f) }
    var hasDragged by remember { mutableStateOf(false) }
    val introAnim = remember { Animatable(0.72f) }
    val scale = if (isPortrait) Fit else Crop

    // Subtle intro glide once so users discover the interactive compare handle
    LaunchedEffect(originalBitmap, optimizedBitmap) {
        introAnim.snapTo(0.72f)
        introAnim.animateTo(
            targetValue = 0.5f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
        ) {
            if (hasDragged.not()) {
                splitFraction = value
            }
        }
    }

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    hasDragged = true
                    if (size.width > 0) {
                        splitFraction = (splitFraction + dragAmount / size.width.toFloat())
                            .coerceIn(0.08f, 0.92f)
                    }
                }
            }
    ) {
        if (isPortrait) {
            Image(
                bitmap = optimizedBitmap,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(radius = Dp10, edgeTreatment = BlurredEdgeTreatment.Rectangle)
                    .alpha(0.55f),
                contentScale = Crop
            )
        }

        // Right side: Optimized photo
        Image(
            bitmap = optimizedBitmap,
            contentDescription = stringResource(R.string.optimized_output_label),
            modifier = Modifier.fillMaxSize(),
            contentScale = scale
        )

        // Left side: Original photo clipped in Draw phase with cached Path objects
        Image(
            bitmap = originalBitmap,
            contentDescription = stringResource(R.string.original_label),
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val leftChevron = Path()
                    val rightChevron = Path()
                    val chevronStroke = Stroke(
                        width = 1.8.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val shadowLineWidth = 3.5.dp.toPx()
                    val lineWidth = 2.dp.toPx()
                    val handleRadius = 16.dp.toPx()
                    val handleShadowRadius = handleRadius + 2.dp.toPx()
                    val chevronSize = 4.dp.toPx()
                    val chevronOffset = 4.5.dp.toPx()
                    val shadowColor = MeverBlack.copy(alpha = 0.28f)
                    val handleShadowColor = MeverBlack.copy(alpha = 0.22f)

                    onDrawWithContent {
                        val splitX = size.width * splitFraction
                        clipRect(right = splitX) {
                            this@onDrawWithContent.drawContent()
                        }
                        drawLine(
                            color = shadowColor,
                            start = Offset(splitX, 0f),
                            end = Offset(splitX, size.height),
                            strokeWidth = shadowLineWidth
                        )
                        drawLine(
                            color = MeverWhite,
                            start = Offset(splitX, 0f),
                            end = Offset(splitX, size.height),
                            strokeWidth = lineWidth
                        )
                        val centerY = size.height / 2f
                        drawCircle(
                            color = handleShadowColor,
                            radius = handleShadowRadius,
                            center = Offset(splitX, centerY)
                        )
                        drawCircle(
                            color = MeverWhite,
                            radius = handleRadius,
                            center = Offset(splitX, centerY)
                        )
                        leftChevron.rewind()
                        leftChevron.moveTo(
                            splitX - chevronOffset + chevronSize * 0.45f,
                            centerY - chevronSize
                        )
                        leftChevron.lineTo(
                            splitX - chevronOffset - chevronSize * 0.55f,
                            centerY
                        )
                        leftChevron.lineTo(
                            splitX - chevronOffset + chevronSize * 0.45f,
                            centerY + chevronSize
                        )
                        rightChevron.rewind()
                        rightChevron.moveTo(
                            splitX + chevronOffset - chevronSize * 0.45f,
                            centerY - chevronSize
                        )
                        rightChevron.lineTo(
                            splitX + chevronOffset + chevronSize * 0.55f,
                            centerY
                        )
                        rightChevron.lineTo(
                            splitX + chevronOffset - chevronSize * 0.45f,
                            centerY + chevronSize
                        )
                        drawPath(path = leftChevron, color = MeverBlack, style = chevronStroke)
                        drawPath(path = rightChevron, color = MeverBlack, style = chevronStroke)
                    }
                },
            contentScale = scale
        )

        // Subtle drag hint pill at top-center until user interacts
        AnimatedVisibility(
            visible = hasDragged.not(),
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(220)),
            modifier = Modifier
                .align(TopCenter)
                .padding(top = Dp10)
        ) {
            StagePill(text = stringResource(R.string.drag_to_compare))
        }

        // Corner labels
        Box(
            modifier = Modifier
                .align(BottomStart)
                .padding(Dp10)
        ) {
            StagePill(text = stringResource(R.string.original_label))
        }
        Box(
            modifier = Modifier
                .align(BottomEnd)
                .padding(Dp10)
        ) {
            StagePill(text = stringResource(R.string.optimized_output_label))
        }
    }
}

@Composable
private fun EmptyStudioHeroCard() {
    val accentColor = colors.alwaysPurple
    val outerHalo = accentColor.copy(alpha = if (isDarkMode) 0.14f else 0.08f)
    val innerHalo = accentColor.copy(alpha = if (isDarkMode) 0.24f else 0.14f)
    val infiniteTransition = rememberInfiniteTransition(label = "optimizer_empty_pulse")
    val haloScale = infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dp24, vertical = Dp28),
        horizontalAlignment = CenterHorizontally,
        verticalArrangement = ArrangementCenter
    ) {
        Box(
            modifier = Modifier
                .size(112.dp)
                .drawBehind {
                    val scale = haloScale.value
                    val center = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(
                        color = outerHalo,
                        radius = (size.minDimension / 2f) * scale,
                        center = center
                    )
                    drawCircle(
                        color = innerHalo,
                        radius = (size.minDimension * 0.38f) * (0.98f + (scale - 0.94f) * 0.5f),
                        center = center
                    )
                },
            contentAlignment = Center
        ) {
            Box(
                modifier = Modifier
                    .size(Dp64)
                    .clip(CircleShape)
                    .background(accentColor),
                contentAlignment = Center
            ) {
                Icon(
                    modifier = Modifier.size(Dp28),
                    painter = painterResource(R.drawable.ic_media_optimizer),
                    tint = colors.alwaysWhiteBlack,
                    contentDescription = null
                )
            }
        }

        Spacer(modifier = Modifier.height(Dp16))
        Text(
            text = stringResource(R.string.pick_media_title),
            style = typography.h4,
            color = colors.blackWhite,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(Dp6))
        Text(
            text = stringResource(R.string.media_optimizer_hint_idle),
            style = typography.body3,
            color = colors.grayMutedGray,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(Dp18))
        Row(
            horizontalArrangement = spacedBy(Dp8),
            verticalAlignment = CenterVertically
        ) {
            listOf(
                stringResource(R.string.media_type_video),
                stringResource(R.string.media_type_photo)
            ).forEach { badge ->
                Surface(
                    shape = CircleShape,
                    color = if (isDarkMode) colors.whiteDark.copy(alpha = 0.65f) else colors.whiteDarkGray,
                    border = BorderStroke(Dp1, colors.blackWhite.copy(alpha = if (isDarkMode) 0.14f else 0.09f))
                ) {
                    Text(
                        modifier = Modifier.padding(horizontal = Dp12, vertical = Dp4),
                        text = badge,
                        style = typography.labelBold3,
                        color = colors.blackWhite.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveComparisonCard(
    uiState: MediaOptimizerUiState,
    footerHint: String? = null
) {
    val media = uiState.selectedMedia ?: return
    val shape = RoundedCornerShape(Dp24)
    val accent = colors.purpleSoftPurple
    val outputFormatLabel = buildOutputFormatLabel(media, uiState.selectedPreset)
    val estimatedBytes = uiState.estimatedOutputBytes
    val estimatedSaved = uiState.estimatedSavedPercent
    val targetRatio = if (media.fileSizeBytes > 0L && estimatedBytes != null && estimatedBytes > 0L) {
        (estimatedBytes.toFloat() / media.fileSizeBytes.toFloat()).coerceIn(0.08f, 1f)
    } else 1f
    val animatedRatio by animateFloatAsState(
        targetValue = targetRatio,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "live_compression_ratio"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.lightPurpleDarkPurple)
            .border(
                width = Dp1,
                color = accent.copy(alpha = if (isDarkMode) 0.32f else 0.22f),
                shape = shape
            )
            .padding(Dp18),
        verticalArrangement = spacedBy(Dp12)
    ) {
        if (media.fileSizeBytes > 0L && estimatedBytes != null && estimatedBytes > 0L) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = SpaceBetween,
                verticalAlignment = CenterVertically
            ) {
                Column(verticalArrangement = spacedBy(Dp2)) {
                    Text(
                        text = stringResource(R.string.original_label),
                        style = typography.label3,
                        color = colors.blackWhite.copy(alpha = 0.58f)
                    )
                    Text(
                        text = formatFileSize(media.fileSizeBytes),
                        style = typography.bodyBold1,
                        color = colors.blackWhite
                    )
                }

                if (estimatedSaved > 0) {
                    Surface(
                        shape = CircleShape,
                        color = accent.copy(alpha = 0.14f),
                        border = BorderStroke(Dp1, accent.copy(alpha = 0.22f))
                    ) {
                        Text(
                            modifier = Modifier.padding(horizontal = Dp10, vertical = Dp4),
                            text = stringResource(R.string.estimated_saved_badge, estimatedSaved),
                            style = typography.labelBold2,
                            color = accent
                        )
                    }
                } else {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_arrow_started),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(Dp16)
                    )
                }

                Column(
                    horizontalAlignment = End,
                    verticalArrangement = spacedBy(Dp2)
                ) {
                    Text(
                        text = stringResource(R.string.estimated_output_label),
                        style = typography.label3,
                        color = colors.blackWhite.copy(alpha = 0.58f)
                    )
                    Text(
                        text = "~${formatFileSize(estimatedBytes)}",
                        style = typography.bodyBold1,
                        color = accent
                    )
                }
            }

            // Visual compression ratio bar (Draw-phase deferred)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dp8)
                    .clip(CircleShape)
                    .background(colors.blackWhite.copy(alpha = 0.09f))
                    .drawBehind {
                        val radius = size.height / 2f
                        drawRoundRect(
                            color = accent,
                            size = Size(size.width * animatedRatio, size.height),
                            cornerRadius = CornerRadius(radius, radius)
                        )
                    }
            )

            HorizontalDivider(
                thickness = Dp1,
                color = colors.blackWhite.copy(alpha = 0.08f)
            )
        }

        ResultDetailRow(
            label = stringResource(R.string.output_settings_label),
            value = outputFormatLabel
        )

        footerHint?.let { hint ->
            Text(
                text = hint,
                style = typography.label3,
                color = colors.blackWhite.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun MediaOptimizerIdleStepsCard() {
    val accent = colors.purpleSoftPurple
    val steps = listOf(
        stringResource(R.string.select_media) to stringResource(R.string.pick_media_title),
        stringResource(R.string.optimization_preset) to stringResource(R.string.media_optimizer_desc),
        stringResource(R.string.optimize_now) to stringResource(R.string.optimization_complete_desc)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dp20))
            .background(colors.whiteDarkGray)
            .border(
                width = Dp1,
                color = colors.blackWhite.copy(alpha = if (isDarkMode) 0.10f else 0.08f),
                shape = RoundedCornerShape(Dp20)
            )
            .padding(Dp16),
        verticalArrangement = spacedBy(Dp12)
    ) {
        steps.forEachIndexed { index, [title, subtitle] ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = spacedBy(Dp12),
                verticalAlignment = CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(Dp28)
                        .clip(CircleShape)
                        .background(colors.lightSoftPurpleDarkPurple),
                    contentAlignment = Center
                ) {
                    Text(
                        text = "${index + 1}",
                        style = typography.labelBold2,
                        color = accent
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = spacedBy(Dp2)
                ) {
                    Text(
                        text = title,
                        style = typography.bodyBold3,
                        color = colors.blackWhite
                    )
                    Text(
                        text = subtitle,
                        style = typography.label2,
                        color = colors.grayMutedGray
                    )
                }
            }
            if (index < steps.lastIndex) {
                HorizontalDivider(
                    thickness = Dp1,
                    color = colors.blackWhite.copy(alpha = if (isDarkMode) 0.08f else 0.06f)
                )
            }
        }
    }
}

@Composable
private fun PresetSelectorCard(
    media: MediaInspectInfo,
    selectedPreset: OptimizationPreset,
    onSelectPreset: (OptimizationPreset) -> Unit
) {
    Column(verticalArrangement = spacedBy(Dp10)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = SpaceBetween,
            verticalAlignment = CenterVertically
        ) {
            Text(
                text = stringResource(R.string.optimization_preset),
                style = typography.bodyBold1,
                color = colors.blackWhite
            )
            if (media.fileSizeBytes > 0L) {
                Text(
                    text = stringResource(R.string.estimated_output_label),
                    style = typography.label2,
                    color = colors.grayMutedGray
                )
            }
        }

        Column(verticalArrangement = spacedBy(Dp10)) {
            OPTIMIZATION_PRESETS.forEach { preset ->
                val title = when (preset) {
                    BALANCED -> stringResource(R.string.preset_balanced)
                    HIGH_QUALITY -> stringResource(R.string.preset_high_quality)
                    COMPACT -> stringResource(R.string.preset_compact)
                }
                val specLabel = buildOutputFormatLabel(media, preset)
                val estimatedBytes = remember(media, preset) {
                    MediaOptimizerProcessor.estimateOutputSizeBytes(media, preset)
                }
                val savedPercent = remember(media.fileSizeBytes, estimatedBytes) {
                    MediaOptimizerProcessor.calculateSavedPercent(
                        media.fileSizeBytes,
                        estimatedBytes
                    )
                }

                PresetOptionRow(
                    title = title,
                    specLabel = specLabel,
                    estimatedBytes = estimatedBytes,
                    savedPercent = savedPercent,
                    hasOriginalSize = media.fileSizeBytes > 0L,
                    isSelected = selectedPreset == preset,
                    onClick = { onSelectPreset(preset) }
                )
            }
        }

        if (media.fileSizeBytes > 0L) {
            Text(
                modifier = Modifier.padding(horizontal = Dp4),
                text = stringResource(R.string.estimated_size_disclaimer),
                style = typography.label3,
                color = colors.grayMutedGray
            )
        }
    }
}

@Composable
private fun PresetOptionRow(
    title: String,
    specLabel: String,
    estimatedBytes: Long,
    savedPercent: Int,
    hasOriginalSize: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val accent = colors.purpleSoftPurple
    val cardShape = RoundedCornerShape(Dp18)
    val rowBg by animateColorAsState(
        targetValue = if (isSelected) colors.lightPurpleDarkPurple else colors.whiteDarkGray,
        animationSpec = tween(180),
        label = "preset_row_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) accent else colors.blackWhite.copy(alpha = if (isDarkMode) 0.10f else 0.09f),
        animationSpec = tween(180),
        label = "preset_row_border"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(rowBg)
            .border(
                width = if (isSelected) Dp1 + Dp1 / 2 else Dp1,
                color = borderColor,
                shape = cardShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = Dp16, vertical = Dp14),
        verticalAlignment = CenterVertically,
        horizontalArrangement = spacedBy(Dp12)
    ) {
        Box(
            modifier = Modifier
                .size(Dp20)
                .clip(CircleShape)
                .border(
                    width = Dp2,
                    color = if (isSelected) accent else colors.blackWhite.copy(alpha = 0.25f),
                    shape = CircleShape
                ),
            contentAlignment = Center
        ) {
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(Dp10)
                        .clip(CircleShape)
                        .background(accent)
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = spacedBy(Dp2)
        ) {
            Text(
                text = title,
                style = typography.bodyBold2,
                color = if (isSelected) accent else colors.blackWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = specLabel,
                style = typography.label3,
                color = colors.blackWhite.copy(alpha = 0.58f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (hasOriginalSize && estimatedBytes > 0L) {
            Row(
                verticalAlignment = CenterVertically,
                horizontalArrangement = spacedBy(Dp8)
            ) {
                Text(
                    text = "~${formatFileSize(estimatedBytes)}",
                    style = typography.labelBold1,
                    color = if (isSelected) accent else colors.blackWhite
                )
                if (savedPercent > 0) {
                    Surface(
                        shape = CircleShape,
                        color = accent.copy(alpha = if (isSelected) 0.18f else 0.1f)
                    ) {
                        Text(
                            modifier = Modifier.padding(horizontal = Dp8, vertical = Dp3),
                            text = "-$savedPercent%",
                            style = typography.labelBold3,
                            color = accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultComparisonCard(
    result: OptimizationResult,
    downloadLocation: DownloadLocation
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(Dp24)
    val accent = colors.purpleSoftPurple
    val isAlreadyOptimal = result.isAlreadyOptimal || result.savedPercent <= 0
    val outputRatio = if (result.originalSizeBytes > 0L && result.outputSizeBytes > 0L) {
        (result.outputSizeBytes.toFloat() / result.originalSizeBytes.toFloat()).coerceIn(0.08f, 1f)
    } else 1f
    val animatedOutputRatio by animateFloatAsState(
        targetValue = outputRatio,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "result_ratio_bar"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.whiteDarkGray)
            .border(
                width = Dp1,
                color = accent.copy(alpha = if (isDarkMode) 0.32f else 0.24f),
                shape = shape
            )
    ) {
        // Celebratory gradient header banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            if (isDarkMode) colors.lightPurpleDarkPurple else colors.alwaysPurple.copy(alpha = 0.14f),
                            colors.lightSoftPurpleDarkPurple
                        )
                    )
                )
                .padding(horizontal = Dp18, vertical = Dp14),
            verticalAlignment = CenterVertically,
            horizontalArrangement = spacedBy(Dp12)
        ) {
            Box(
                modifier = Modifier
                    .size(Dp40)
                    .clip(CircleShape)
                    .background(colors.alwaysPurple),
                contentAlignment = Center
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = colors.alwaysWhiteBlack,
                    modifier = Modifier.size(Dp20)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = spacedBy(Dp2)
            ) {
                Text(
                    text = stringResource(
                        if (isAlreadyOptimal) R.string.already_optimized_title
                        else R.string.optimization_complete
                    ),
                    style = typography.bodyBold1,
                    color = colors.blackWhite
                )
                Text(
                    text = stringResource(
                        if (isAlreadyOptimal) R.string.already_optimized_desc
                        else R.string.optimization_complete_desc
                    ),
                    style = typography.label2,
                    color = colors.blackWhite.copy(alpha = 0.65f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dp18),
            verticalArrangement = spacedBy(Dp14)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = SpaceBetween,
                verticalAlignment = CenterVertically
            ) {
                Row(
                    verticalAlignment = CenterVertically,
                    horizontalArrangement = spacedBy(Dp8)
                ) {
                    Text(
                        text = formatFileSize(result.originalSizeBytes),
                        style = typography.bodyBold2,
                        color = colors.blackWhite.copy(alpha = 0.62f)
                    )
                    Text(
                        text = "→",
                        style = typography.bodyBold2,
                        color = accent
                    )
                    Text(
                        text = formatFileSize(result.outputSizeBytes),
                        style = typography.bodyBold1,
                        color = accent
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.14f),
                    border = BorderStroke(Dp1, accent.copy(alpha = 0.22f))
                ) {
                    Text(
                        modifier = Modifier.padding(horizontal = Dp10, vertical = Dp4),
                        text = if (result.savedPercent > 0) {
                            stringResource(R.string.saved_percent_badge, result.savedPercent)
                        } else {
                            stringResource(R.string.ready_badge)
                        },
                        style = typography.labelBold2,
                        color = accent
                    )
                }
            }

            // Visual before/after storage reduction bar (Draw-phase deferred)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dp8)
                    .clip(CircleShape)
                    .background(colors.blackWhite.copy(alpha = 0.08f))
                    .drawBehind {
                        val radius = size.height / 2f
                        drawRoundRect(
                            color = accent,
                            size = Size(size.width * animatedOutputRatio, size.height),
                            cornerRadius = CornerRadius(radius, radius)
                        )
                    }
            )

            if (result.outputWidth > 0 && result.outputHeight > 0 || result.file != null) {
                HorizontalDivider(
                    thickness = Dp1,
                    color = colors.blackWhite.copy(alpha = 0.08f)
                )

                Column(verticalArrangement = spacedBy(Dp8)) {
                    if (result.outputWidth > 0 && result.outputHeight > 0) {
                        ResultDetailRow(
                            label = stringResource(R.string.resolution_label),
                            value = "${result.outputWidth}×${result.outputHeight}"
                        )
                    }
                    if (result.file != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(Dp8))
                                .clickable { navigateToMeverFolder(context, downloadLocation) }
                                .padding(vertical = Dp2),
                            horizontalArrangement = SpaceBetween,
                            verticalAlignment = CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.saved_to_label),
                                style = typography.label2,
                                color = colors.blackWhite.copy(alpha = 0.6f)
                            )
                            Row(
                                verticalAlignment = CenterVertically,
                                horizontalArrangement = spacedBy(Dp4)
                            ) {
                                Text(
                                    text = downloadLocation.displayPath,
                                    style = typography.labelBold1,
                                    color = accent,
                                    maxLines = 1
                                )
                                Icon(
                                    modifier = Modifier.size(Dp14),
                                    imageVector = ImageVector.vectorResource(R.drawable.ic_arrow_started),
                                    tint = accent,
                                    contentDescription = null
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultDetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = SpaceBetween,
        verticalAlignment = CenterVertically
    ) {
        Text(
            text = label,
            style = typography.label2,
            color = colors.blackWhite.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            style = typography.labelBold1,
            color = colors.blackWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = Dp16)
        )
    }
}

private fun Modifier.dashedRoundRectBorder(
    cornerRadius: Dp,
    color: Color,
    strokeWidth: Dp
): Modifier = drawWithCache {
    val radiusPx = cornerRadius.toPx()
    val strokePx = strokeWidth.toPx()
    val inset = strokePx / 2f
    val corner = CornerRadius(radiusPx, radiusPx)
    val stroke = Stroke(
        width = strokePx,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
    )
    onDrawWithContent {
        drawContent()
        drawRoundRect(
            color = color,
            topLeft = Offset(inset, inset),
            size = size.copy(
                width = (size.width - strokePx).coerceAtLeast(0f),
                height = (size.height - strokePx).coerceAtLeast(0f)
            ),
            cornerRadius = corner,
            style = stroke
        )
    }
}

@Composable
private fun StagePill(text: String) {
    Surface(
        shape = CircleShape,
        color = MeverBlack.copy(alpha = 0.62f),
        border = BorderStroke(Dp1, MeverWhite.copy(alpha = 0.16f))
    ) {
        Text(
            modifier = Modifier.padding(horizontal = Dp10, vertical = Dp4),
            text = text,
            style = typography.labelBold3,
            color = MeverWhite
        )
    }
}

@Composable
private fun StageInspectingOverlay(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(MeverBlack.copy(alpha = 0.72f)),
        contentAlignment = Center
    ) {
        Column(
            horizontalAlignment = CenterHorizontally,
            verticalArrangement = spacedBy(Dp12)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(Dp32),
                color = MeverWhite,
                strokeWidth = Dp3
            )
            Text(
                text = text,
                style = typography.bodyBold2,
                color = MeverWhite
            )
        }
    }
}

@Composable
private fun StageOptimizingOverlay(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        label = "stage_optimizer_progress"
    )
    val percent = (animatedProgress * 100f).roundToInt()
    val stageLabel = when {
        animatedProgress < 0.15f -> stringResource(R.string.optimizing_stage_preparing)
        animatedProgress > 0.92f -> stringResource(R.string.optimizing_stage_saving)
        else -> stringResource(R.string.optimizing_media)
    }

    Box(
        modifier = modifier.background(MeverBlack.copy(alpha = 0.78f)),
        contentAlignment = Center
    ) {
        Column(
            horizontalAlignment = CenterHorizontally,
            verticalArrangement = spacedBy(Dp12)
        ) {
            Box(
                modifier = Modifier.size(84.dp),
                contentAlignment = Center
            ) {
                CircularProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxSize(),
                    color = colors.alwaysPurple,
                    trackColor = MeverWhite.copy(alpha = 0.22f),
                    strokeWidth = Dp6,
                    strokeCap = StrokeCap.Round
                )
                Text(
                    text = "$percent%",
                    style = typography.h4,
                    color = MeverWhite
                )
            }
            Text(
                text = stageLabel,
                style = typography.labelBold1,
                color = MeverWhite.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun ErrorBannerCard(message: String) {
    val shape = RoundedCornerShape(Dp14)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.lightRedDarkRed)
            .border(
                width = Dp1,
                color = colors.redSoftRed.copy(alpha = 0.35f),
                shape = shape
            )
            .padding(Dp12),
        verticalAlignment = CenterVertically,
        horizontalArrangement = spacedBy(Dp10)
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_report),
            contentDescription = null,
            tint = colors.redSoftRed,
            modifier = Modifier.size(Dp20)
        )
        Text(
            text = message,
            style = typography.label2,
            color = colors.blackWhite
        )
    }
}

@Composable
private fun BottomOptimizerDock(
    uiState: MediaOptimizerUiState,
    isProActive: Boolean,
    showDivider: Boolean,
    isTablet: Boolean = false,
    onPickMedia: () -> Unit,
    onOptimize: () -> Unit,
    onCancelOptimize: () -> Unit,
    onClear: () -> Unit,
    onShareGeneral: (File) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.whiteDark)
            .navigationBarsPadding(),
        horizontalAlignment = CenterHorizontally
    ) {
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = Dp1,
                color = colors.blackWhite.copy(alpha = if (isDarkMode) 0.10f else 0.08f)
            )
        }
        Box(
            modifier = Modifier
                .then(
                    if (isTablet) Modifier
                        .widthIn(max = Dp720)
                        .fillMaxWidth()
                    else Modifier.fillMaxWidth()
                )
                .padding(
                    start = if (isTablet) Dp32 else Dp24,
                    end = if (isTablet) Dp32 else Dp24,
                    top = Dp16,
                    bottom = Dp24
                )
        ) {
            OptimizerActionButtons(
                uiState = uiState,
                isProActive = isProActive,
                onPickMedia = onPickMedia,
                onOptimize = onOptimize,
                onCancelOptimize = onCancelOptimize,
                onClear = onClear,
                onShareGeneral = onShareGeneral
            )
        }
    }
}

@Composable
private fun OptimizerActionButtons(
    uiState: MediaOptimizerUiState,
    isProActive: Boolean,
    onPickMedia: () -> Unit,
    onOptimize: () -> Unit,
    onCancelOptimize: () -> Unit,
    onClear: () -> Unit,
    onShareGeneral: (File) -> Unit
) {
    when (val state = uiState.optimizationState) {
        is Optimizing -> {
            MeverButton(
                title = stringResource(R.string.cancel),
                buttonType = Outlined(
                    borderColor = colors.purpleSoftPurple,
                    contentColor = colors.purpleSoftPurple
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dp48),
                shape = RoundedCornerShape(Dp24),
                textStyle = typography.bodyBold1,
                onClick = onCancelOptimize
            )
        }

        is Success -> {
            val savedFile = state.result.file
            if (savedFile != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = spacedBy(Dp10)
                ) {
                    MeverButton(
                        title = stringResource(R.string.optimize_another),
                        buttonType = Outlined(
                            borderColor = colors.purpleSoftPurple,
                            contentColor = colors.purpleSoftPurple
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(Dp48),
                        shape = RoundedCornerShape(Dp24),
                        textStyle = typography.bodyBold2,
                        onClick = onClear
                    )
                    MeverButton(
                        title = stringResource(R.string.share),
                        buttonType = Filled(
                            backgroundColor = colors.alwaysPurple,
                            contentColor = colors.alwaysWhiteBlack
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(Dp48),
                        shape = RoundedCornerShape(Dp24),
                        textStyle = typography.bodyBold1,
                        trailingIcon = painterResource(R.drawable.ic_share),
                        trailingIconSize = Dp18,
                        onClick = { onShareGeneral(savedFile) }
                    )
                }
            } else {
                MeverButton(
                    title = stringResource(R.string.optimize_another),
                    buttonType = Filled(
                        backgroundColor = colors.alwaysPurple,
                        contentColor = colors.alwaysWhiteBlack
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dp48),
                    shape = RoundedCornerShape(Dp24),
                    textStyle = typography.bodyBold1,
                    onClick = onClear
                )
            }
        }

        Idle, is Failed -> {
            if (uiState.selectedMedia == null) {
                MeverButton(
                    title = stringResource(R.string.select_media),
                    buttonType = Filled(
                        backgroundColor = colors.alwaysPurple,
                        contentColor = colors.alwaysWhiteBlack
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dp48),
                    shape = RoundedCornerShape(Dp24),
                    textStyle = typography.bodyBold1,
                    isEnabled = uiState.isInspecting.not(),
                    onClick = onPickMedia
                )
            } else {
                val estimatedBytes = uiState.estimatedOutputBytes
                val buttonTitle = if (isProActive.not()) {
                    stringResource(R.string.unlock_with_pro)
                } else if (estimatedBytes != null && estimatedBytes > 0L) {
                    stringResource(R.string.optimize_to_size, formatFileSize(estimatedBytes))
                } else {
                    stringResource(R.string.optimize_now)
                }

                MeverButton(
                    title = buttonTitle,
                    buttonType = Filled(
                        backgroundColor = colors.alwaysPurple,
                        contentColor = colors.alwaysWhiteBlack
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dp48),
                    shape = RoundedCornerShape(Dp24),
                    textStyle = typography.bodyBold1,
                    trailingIcon = painterResource(
                        if (isProActive) R.drawable.ic_arrow_started else R.drawable.ic_crown
                    ),
                    trailingIconSize = Dp18,
                    onClick = onOptimize
                )
            }
        }
    }
}

@Composable
private fun buildOutputFormatLabel(
    media: MediaInspectInfo,
    preset: OptimizationPreset
): String = if (media.mediaKind == MediaKind.VIDEO) {
    val shortSide = MediaOptimizerProcessor.calculateTargetShortSide(
        info = media,
        preset = preset
    )
    val base = stringResource(R.string.output_format_video_label, shortSide)
    if (media.shortSide in 1..shortSide) {
        "$base (${stringResource(R.string.original_label)})"
    } else {
        base
    }
} else {
    val longSide = MediaOptimizerProcessor.calculatePhotoMaxLongSide(preset = preset)
    val effectiveLong = if (media.longSide > 0) minOf(media.longSide, longSide) else longSide
    val base = stringResource(R.string.output_format_photo_label, effectiveLong)
    if (media.longSide in 1..effectiveLong) {
        "$base (${stringResource(R.string.original_label)})"
    } else {
        base
    }
}

private fun MediaOptimizerUiState.getBottomPadding(): Dp =
    if (selectedMedia != null || optimizationState is Success) Dp120 else Dp24

private fun decodePreviewImageBitmap(file: File): ImageBitmap? = runCatching {
    if (file.exists().not()) return@runCatching null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
    var sampleSize = 1
    val longSide = max(bounds.outWidth, bounds.outHeight)
    while (longSide / (sampleSize * 2) >= 960) {
        sampleSize *= 2
    }
    val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
}.getOrNull()

private fun isMeaningfulFileName(fileName: String): Boolean {
    if (fileName.isBlank()) return false
    val stem = fileName.substringBeforeLast('.')
    return stem.isNotBlank() && stem.all { it.isDigit() }.not()
}

private fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "—"
    // Match Android system Files/Gallery SI decimal units (1 KB = 1,000 B, 1 MB = 1,000,000 B)
    val kb = bytes / 1000.0
    val mb = kb / 1000.0
    return when {
        mb >= 1.0 -> "${getTwoDecimals(mb)} MB"
        kb >= 1.0 -> "${kb.roundToInt()} KB"
        else -> "$bytes B"
    }
}
