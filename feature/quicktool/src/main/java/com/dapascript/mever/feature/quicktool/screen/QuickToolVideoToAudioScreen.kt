package com.dapascript.mever.feature.quicktool.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.GetContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits.SingleLine
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterStart
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap.Companion.Round
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale.Companion.Crop
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.input.ImeAction.Companion.Done
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.base.BaseScreen
import com.dapascript.mever.core.common.ui.attr.MeverButtonAttr.MeverButtonType.Filled
import com.dapascript.mever.core.common.ui.attr.MeverButtonAttr.MeverButtonType.Outlined
import com.dapascript.mever.core.common.ui.attr.MeverTopBarAttr.ActionMenu
import com.dapascript.mever.core.common.ui.attr.MeverTopBarAttr.TopBarArgs
import com.dapascript.mever.core.common.ui.component.MeverBannerAd
import com.dapascript.mever.core.common.ui.component.MeverButton
import com.dapascript.mever.core.common.ui.component.MeverDialog
import com.dapascript.mever.core.common.ui.component.rememberInterstitialAd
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
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp52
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
import com.dapascript.mever.core.common.util.FadeSide.Bottom
import com.dapascript.mever.core.common.util.LocalDeviceType
import com.dapascript.mever.core.common.util.VideoMetadata
import com.dapascript.mever.core.common.util.clearFocusOnKeyboardDismiss
import com.dapascript.mever.core.common.util.convertToTimeFormat
import com.dapascript.mever.core.common.util.fadingEdge
import com.dapascript.mever.core.common.util.getTwoDecimals
import com.dapascript.mever.core.common.util.navigateToMusic
import com.dapascript.mever.core.common.util.navigateToMusicFolder
import com.dapascript.mever.core.common.util.onClickWithAds
import com.dapascript.mever.core.common.util.onCustomClick
import com.dapascript.mever.core.common.util.shareContent
import com.dapascript.mever.core.common.util.state.collectAsStateValue
import com.dapascript.mever.core.navigation.helper.Navigator
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolVideoToAudioAttr.RESULT_WAVEFORM_WEIGHTS
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolVideoToAudioAttr.SUPPORTED_FORMATS
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolVideoToAudioAttr.VideoToAudioConversionState
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolVideoToAudioAttr.VideoToAudioConversionState.Converting
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolVideoToAudioAttr.VideoToAudioConversionState.Failed
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolVideoToAudioAttr.VideoToAudioConversionState.Success
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolVideoToAudioAttr.VideoToAudioUiState
import com.dapascript.mever.feature.quicktool.viewmodel.QuickToolVideoToAudioViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import java.io.File
import androidx.compose.foundation.layout.Arrangement.Center as ArrangementCenter

@Composable
internal fun QuickToolVideoToAudioScreen(
    navigator: Navigator,
    viewModel: QuickToolVideoToAudioViewModel = hiltViewModel()
) = with(viewModel) {
    val context = LocalContext.current
    val uiState = uiState.collectAsStateValue()
    val isProActive = isProActive.collectAsStateValue()
    val getButtonClickCount = getButtonClickCount.collectAsStateValue()
    val adsThreshold = adsThreshold.collectAsStateValue()
    var showCancelExitConfirmation by remember { mutableStateOf(false) }
    val interstitialAd = rememberInterstitialAd(isProActive) { convertToAudio() }
    val videoPickerLauncher = rememberLauncherForActivityResult(contract = GetContent()) { uri ->
        uri?.let { selectVideo(it) }
    }
    val onPickVideo = {
        if (uiState.isConverting.not() && uiState.isInspecting.not()) {
            videoPickerLauncher.launch("video/*")
        }
    }

    val onConvert = {
        onClickWithAds(
            buttonClickCount = getButtonClickCount,
            adsThreshold = adsThreshold,
            onIncrementClickCount = { incrementClickCount() },
            onShowAds = { interstitialAd.showAd() },
            onClickAction = { convertToAudio() }
        )
    }

    MeverDialog(
        showDialog = showCancelExitConfirmation,
        image = null,
        title = stringResource(R.string.cancel_fetch_title),
        description = stringResource(R.string.cancel_fetch_desc),
        primaryActionLabel = stringResource(R.string.yes),
        onClickPrimaryAction = {
            showCancelExitConfirmation = false
            navigator.navigateBack()
        },
        onClickSecondaryAction = { showCancelExitConfirmation = false }
    )

    VideoToAudioContent(
        uiState = uiState,
        isProActive = isProActive,
        outputFileNameState = outputFileNameState,
        onBack = {
            if (uiState.isConverting || uiState.isInspecting) {
                showCancelExitConfirmation = true
            } else {
                navigator.navigateBack()
            }
        },
        onPickVideo = onPickVideo,
        onConvert = onConvert,
        onClear = ::clearVideo,
        onPlayAudio = { file -> navigateToMusic(context, file) },
        onShareAudio = { file ->
            shareContent(context = context, contentPath = file.absolutePath)
        }
    )
}

@Composable
internal fun VideoToAudioContent(
    uiState: VideoToAudioUiState,
    isProActive: Boolean,
    outputFileNameState: TextFieldState,
    onBack: () -> Unit,
    onPickVideo: () -> Unit,
    onConvert: () -> Unit,
    onClear: () -> Unit,
    onPlayAudio: (File) -> Unit,
    onShareAudio: (File) -> Unit
) {
    val deviceType = LocalDeviceType.current
    val listState = rememberLazyListState()
    val isCollapsed by remember {
        derivedStateOf {
            (listState.firstVisibleItemIndex > 0) || (listState.firstVisibleItemScrollOffset > 40)
        }
    }

    val shareTitle = stringResource(R.string.share)
    val successFile = (uiState.conversionState as? Success)?.file
    val actionMenus = remember(successFile, shareTitle, onShareAudio) {
        successFile?.let { file ->
            listOf(
                ActionMenu(
                    icon = R.drawable.ic_share,
                    nameIcon = shareTitle,
                    onClickActionMenu = { onShareAudio(file) }
                )
            )
        }.orEmpty()
    }

    BaseScreen(
        lockOrientation = deviceType == PHONE,
        topBarArgs = TopBarArgs(
            title = if (isCollapsed) stringResource(R.string.audio_extractor) else "",
            actionMenus = actionMenus
        ),
        onBackHandler = onBack
    ) {
        VideoToAudioBody(
            uiState = uiState,
            isProActive = isProActive,
            outputFileNameState = outputFileNameState,
            listState = listState,
            isCollapsed = isCollapsed,
            onPickVideo = onPickVideo,
            onConvert = onConvert,
            onClear = onClear,
            onPlayAudio = onPlayAudio
        )
    }
}

@Composable
private fun VideoToAudioBody(
    uiState: VideoToAudioUiState,
    isProActive: Boolean,
    outputFileNameState: TextFieldState,
    listState: LazyListState,
    isCollapsed: Boolean,
    onPickVideo: () -> Unit,
    onConvert: () -> Unit,
    onClear: () -> Unit,
    onPlayAudio: (File) -> Unit
) {
    val deviceType = LocalDeviceType.current
    val showBottomFade by remember { derivedStateOf { listState.canScrollForward } }
    val headerAlpha by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 0f
            else (1f - (listState.firstVisibleItemScrollOffset / 100f)).coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(uiState.conversionState::class, uiState.selectedVideo?.uri) {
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

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isPhone = deviceType == PHONE
        val isWideTablet = isWideTablet(deviceType)
        val horizontalPadding = if (isPhone) Dp24 else Dp32
        val contentMaxWidth = if (isWideTablet) Dp1160 else Dp720

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = Dp64)
                .imePadding()
        ) {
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
                        .fillMaxWidth()
                        .fadingEdge(
                            side = Bottom,
                            isVisible = showBottomFade
                        ),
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
                                        bottom = Dp20
                                    )
                                    .graphicsLayer {
                                        alpha = headerAlpha
                                        translationY = (1f - headerAlpha) * -20f
                                    },
                                verticalArrangement = spacedBy(Dp6)
                            ) {
                                Text(
                                    text = stringResource(R.string.audio_extractor),
                                    style = typography.h2.copy(fontSize = Sp32),
                                    color = colors.blackWhite
                                )
                                Text(
                                    text = stringResource(R.string.audio_extractor_desc),
                                    style = typography.body2,
                                    color = colors.grayMutedGray
                                )
                            }
                        }
                        item(key = "video_to_audio_content", contentType = "video_to_audio_content") {
                            if (isWideTablet) {
                                TabletVideoToAudioLayout(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = horizontalPadding),
                                    uiState = uiState,
                                    outputFileNameState = outputFileNameState,
                                    onPickVideo = onPickVideo,
                                    onConvert = onConvert,
                                    onClear = onClear,
                                    onPlayAudio = onPlayAudio
                                )
                            } else {
                                PhoneVideoToAudioLayout(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = horizontalPadding),
                                    uiState = uiState,
                                    outputFileNameState = outputFileNameState,
                                    onPickVideo = onPickVideo
                                )
                            }
                        }
                    }
                }
            }

            if (isWideTablet.not()) {
                BottomActionDock(
                    uiState = uiState,
                    outputFileName = outputFileNameState.text.toString(),
                    isProActive = isProActive,
                    showDivider = showBottomFade,
                    isTablet = isPhone.not(),
                    onPickVideo = onPickVideo,
                    onConvert = onConvert,
                    onClear = onClear,
                    onPlayAudio = onPlayAudio
                )
            } else {
                MeverBannerAd(
                    isProActive = isProActive,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                )
            }
        }
    }
}

@Composable
private fun BottomActionDock(
    uiState: VideoToAudioUiState,
    outputFileName: String,
    isProActive: Boolean,
    showDivider: Boolean,
    isTablet: Boolean = false,
    onPickVideo: () -> Unit,
    onConvert: () -> Unit,
    onClear: () -> Unit,
    onPlayAudio: (File) -> Unit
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
                    horizontal = if (isTablet) Dp32 else Dp24,
                    vertical = Dp16
                )
        ) {
            ActionButtonsSection(
                uiState = uiState,
                outputFileName = outputFileName,
                onPickVideo = onPickVideo,
                onConvert = onConvert,
                onClear = onClear,
                onPlayAudio = onPlayAudio
            )
        }
        MeverBannerAd(
            isProActive = isProActive,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PhoneVideoToAudioLayout(
    uiState: VideoToAudioUiState,
    outputFileNameState: TextFieldState,
    onPickVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = spacedBy(Dp18)
    ) {
        VideoStageCard(
            modifier = Modifier.fillMaxWidth(),
            video = uiState.selectedVideo,
            isInspecting = uiState.isInspecting,
            conversionState = uiState.conversionState,
            onPickVideo = onPickVideo
        )
        VideoToAudioStageDetails(
            modifier = Modifier.fillMaxWidth(),
            uiState = uiState,
            outputFileNameState = outputFileNameState
        )
    }
}

@Composable
private fun TabletVideoToAudioLayout(
    uiState: VideoToAudioUiState,
    outputFileNameState: TextFieldState,
    onPickVideo: () -> Unit,
    onConvert: () -> Unit,
    onClear: () -> Unit,
    onPlayAudio: (File) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = spacedBy(Dp24),
        verticalAlignment = CenterVertically
    ) {
        VideoStageCard(
            modifier = Modifier.weight(1.1f),
            video = uiState.selectedVideo,
            isInspecting = uiState.isInspecting,
            conversionState = uiState.conversionState,
            onPickVideo = onPickVideo
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = spacedBy(Dp18)
        ) {
            VideoToAudioStageDetails(
                modifier = Modifier.fillMaxWidth(),
                uiState = uiState,
                outputFileNameState = outputFileNameState
            )
            ActionButtonsSection(
                uiState = uiState,
                outputFileName = outputFileNameState.text.toString(),
                onPickVideo = onPickVideo,
                onConvert = onConvert,
                onClear = onClear,
                onPlayAudio = onPlayAudio
            )
        }
    }
}

@Composable
private fun VideoStageCard(
    video: VideoMetadata?,
    isInspecting: Boolean,
    conversionState: VideoToAudioConversionState,
    onPickVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBusy = isInspecting || conversionState is Converting
    val isSuccess = conversionState is Success
    val accent = colors.purpleSoftPurple

    if (video == null) {
        val cornerRadius = Dp24
        val cardShape = RoundedCornerShape(cornerRadius)
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            if (isDarkMode) colors.lightPurpleDarkPurple else colors.lightSoftPurpleDark,
                            if (isDarkMode) colors.whiteDarkGray else accent.copy(alpha = 0.08f)
                        )
                    )
                )
                .onCustomClick(enabled = isBusy.not()) { onPickVideo() },
            contentAlignment = Center
        ) {
            DashedBorderOverlay(
                modifier = Modifier.matchParentSize(),
                cornerRadius = cornerRadius,
                color = accent.copy(alpha = if (isDarkMode) 0.42f else 0.3f),
                strokeWidth = Dp1 + Dp1 / 2
            )
            EmptyDropzoneContent()
            if (isInspecting) {
                InspectingOverlay(
                    modifier = Modifier.matchParentSize(),
                    text = stringResource(R.string.inspecting_video)
                )
            }
        }
        return
    }

    val containerShape = RoundedCornerShape(Dp20)
    val meaningfulName = remember(video.fileName) { isMeaningfulFileName(video.fileName) }
    val primaryTitle = when {
        meaningfulName -> video.fileName
        video.durationMs > 0L -> "${stringResource(R.string.media_type_video)} • ${
            convertToTimeFormat(video.durationMs)
        }"

        else -> stringResource(R.string.media_type_video)
    }
    val metaSummary = remember(meaningfulName, video.durationMs, video.fileSizeBytes, video.audioFormatLabel) {
        buildList {
            if (meaningfulName && video.durationMs > 0L) {
                add(convertToTimeFormat(video.durationMs))
            }
            if (video.fileSizeBytes > 0L) {
                add(formatFileSize(video.fileSizeBytes))
            }
            if (video.audioFormatLabel.isNotBlank()) {
                add(video.audioFormatLabel)
            }
        }.joinToString(" • ")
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
        // Clean, unobstructed 16:9 video preview area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(MeverBlack),
            contentAlignment = Center
        ) {
            val thumbnail = video.thumbnail
            if (thumbnail != null && thumbnail.isRecycled.not()) {
                Image(
                    bitmap = thumbnail.asImageBitmap(),
                    contentDescription = video.fileName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    accent.copy(alpha = 0.25f),
                                    MeverBlack
                                )
                            )
                        ),
                    contentAlignment = Center
                ) {
                    if (isBusy.not()) {
                        Icon(
                            modifier = Modifier.size(Dp48),
                            painter = painterResource(R.drawable.ic_audio_extractor),
                            tint = MeverWhite.copy(alpha = 0.85f),
                            contentDescription = null
                        )
                    }
                }
            }

            if (isInspecting) {
                InspectingOverlay(
                    modifier = Modifier.matchParentSize(),
                    text = stringResource(R.string.inspecting_video)
                )
            } else if (conversionState is Converting) {
                ConvertingOverlay(
                    modifier = Modifier.matchParentSize(),
                    progress = conversionState.progress
                )
            }
        }

        // Structured metadata & Change action footer (matching MediaOptimizer)
        if (isSuccess.not()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dp16, vertical = Dp12),
                horizontalArrangement = SpaceBetween,
                verticalAlignment = CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = Dp12),
                    verticalArrangement = spacedBy(Dp2)
                ) {
                    Text(
                        text = primaryTitle,
                        style = typography.bodyBold2,
                        color = colors.blackWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (metaSummary.isNotEmpty()) {
                        Text(
                            text = metaSummary,
                            style = typography.label3,
                            color = if (video.hasAudioTrack) colors.grayMutedGray else colors.redSoftRed,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (isBusy.not()) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.lightPurpleDarkPurple)
                            .border(
                                width = Dp1,
                                color = colors.purpleSoftPurple.copy(alpha = if (isDarkMode) 0.34f else 0.22f),
                                shape = CircleShape
                            )
                            .onCustomClick { onPickVideo() }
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
                }
            }
        }
    }
}

@Composable
private fun DashedBorderOverlay(
    cornerRadius: Dp,
    color: Color,
    strokeWidth: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(strokeWidth / 2)
            .drawWithCache {
                val radiusPx = cornerRadius.toPx()
                val corner = CornerRadius(radiusPx, radiusPx)
                val stroke = Stroke(
                    width = strokeWidth.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                )
                onDrawBehind {
                    drawRoundRect(
                        color = color,
                        cornerRadius = corner,
                        style = stroke
                    )
                }
            }
    )
}

@Composable
private fun EmptyDropzoneContent() {
    val accentColor = colors.alwaysPurple
    val outerHalo = accentColor.copy(alpha = if (isDarkMode) 0.14f else 0.08f)
    val innerHalo = accentColor.copy(alpha = if (isDarkMode) 0.24f else 0.14f)
    val infiniteTransition = rememberInfiniteTransition(label = "audio_empty_pulse")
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
                    painter = painterResource(R.drawable.ic_audio_extractor),
                    tint = colors.alwaysWhiteBlack,
                    contentDescription = null
                )
            }
        }
        Spacer(modifier = Modifier.height(Dp16))
        Text(
            text = stringResource(R.string.pick_video_title),
            style = typography.h4,
            color = colors.blackWhite,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(Dp6))
        Text(
            text = stringResource(R.string.video_to_mp3_hint_idle),
            style = typography.body3,
            color = colors.grayMutedGray,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(Dp18))
        FlowRow(
            horizontalArrangement = spacedBy(Dp8, CenterHorizontally),
            verticalArrangement = spacedBy(Dp8)
        ) {
            SUPPORTED_FORMATS.forEach { format ->
                Surface(
                    shape = CircleShape,
                    color = if (isDarkMode) colors.whiteDark.copy(alpha = 0.65f) else colors.whiteDarkGray,
                    border = BorderStroke(Dp1, colors.blackWhite.copy(alpha = if (isDarkMode) 0.14f else 0.09f))
                ) {
                    Text(
                        modifier = Modifier.padding(horizontal = Dp12, vertical = Dp4),
                        text = format,
                        style = typography.labelBold3,
                        color = colors.blackWhite.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun InspectingOverlay(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(MeverBlack.copy(alpha = 0.56f)),
        contentAlignment = Center
    ) {
        Surface(
            shape = RoundedCornerShape(Dp20),
            color = MeverBlack.copy(alpha = 0.78f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = Dp20, vertical = Dp14),
                horizontalArrangement = spacedBy(Dp12),
                verticalAlignment = CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(Dp20),
                    color = MeverWhite,
                    strokeWidth = Dp2,
                    strokeCap = Round
                )
                Text(
                    text = text,
                    style = typography.bodyBold3,
                    color = MeverWhite
                )
            }
        }
    }
}

@Composable
private fun ConvertingOverlay(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 200),
        label = "conversion_progress"
    )
    val percent = (animatedProgress * 100f).toInt().coerceIn(0, 100)

    Box(
        modifier = modifier
            .background(MeverBlack.copy(alpha = 0.84f))
            .padding(horizontal = Dp24),
        contentAlignment = Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = CenterHorizontally,
            verticalArrangement = spacedBy(Dp10)
        ) {
            AnimatedEqualizerBars(
                barColor = MeverWhite,
                modifier = Modifier.height(Dp24)
            )
            Text(
                text = "$percent%",
                style = typography.h2,
                color = MeverWhite
            )
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth(0.82f)
                    .height(Dp6)
                    .clip(CircleShape),
                color = colors.alwaysPurple,
                trackColor = MeverWhite.copy(alpha = 0.22f),
                strokeCap = Round,
                gapSize = 0.dp,
                drawStopIndicator = {}
            )
            Text(
                text = stringResource(R.string.converting_audio),
                style = typography.body3,
                color = MeverWhite.copy(alpha = 0.88f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AnimatedEqualizerBars(
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "equalizer")
    val barScales = listOf(0, 140, 280, 100, 220).mapIndexed { index, delayMs ->
        infiniteTransition.animateFloat(
            initialValue = 0.28f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 480 + (index * 45),
                    delayMillis = delayMs,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar_$index"
        )
    }

    Row(
        modifier = modifier,
        horizontalArrangement = spacedBy(Dp4),
        verticalAlignment = CenterVertically
    ) {
        barScales.forEach { scaleState ->
            Box(
                modifier = Modifier
                    .width(Dp3)
                    .height(Dp24)
                    .graphicsLayer { scaleY = scaleState.value }
                    .clip(CircleShape)
                    .background(barColor)
            )
        }
    }
}

@Composable
private fun VideoToAudioStageDetails(
    uiState: VideoToAudioUiState,
    outputFileNameState: TextFieldState,
    modifier: Modifier = Modifier
) {
    val video = uiState.selectedVideo
    val conversionState = uiState.conversionState
    val errorMessage = uiState.inspectError ?: (conversionState as? Failed)?.message

    AnimatedContent(
        modifier = modifier,
        targetState = when {
            conversionState is Success -> StageView.SUCCESS
            video != null -> StageView.READY
            else -> StageView.IDLE
        },
        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
        label = "details_stage"
    ) { stage ->
        Column(verticalArrangement = spacedBy(Dp16)) {
            when (stage) {
                StageView.IDLE -> {
                    if (errorMessage.isNullOrBlank().not()) {
                        ErrorBannerCard(message = errorMessage)
                    } else {
                        VideoToAudioIdleStepsCard()
                    }
                }

                StageView.READY -> {
                    if (video != null) {
                        AudioOutputConfigCard(
                            video = video,
                            outputFileNameState = outputFileNameState,
                            enabled = uiState.isConverting.not()
                        )
                    }
                    if (errorMessage.isNullOrBlank().not()) {
                        ErrorBannerCard(message = errorMessage)
                    }
                }

                StageView.SUCCESS -> {
                    val success = conversionState as? Success
                    if (success != null) {
                        ConversionSuccessCard(
                            fileName = success.file.name,
                            fileSizeBytes = success.fileSizeBytes,
                            formatLabel = video?.audioFormatLabel
                        )
                    }
                }
            }
        }
    }
}

private enum class StageView { IDLE, READY, SUCCESS }

@Composable
private fun VideoToAudioIdleStepsCard() {
    val accent = colors.purpleSoftPurple
    val steps = listOf(
        stringResource(R.string.select_video) to stringResource(R.string.pick_video_supported),
        stringResource(R.string.output_file_name) to stringResource(R.string.output_file_name_hint),
        stringResource(R.string.convert_to_audio) to stringResource(R.string.video_to_mp3_hint_ready)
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
private fun AudioOutputConfigCard(
    video: VideoMetadata,
    outputFileNameState: TextFieldState,
    enabled: Boolean
) {
    val focusManager = LocalFocusManager.current
    var isFocused by remember { mutableStateOf(value = false) }
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) colors.purpleSoftPurple else colors.blackWhite.copy(alpha = 0.12f),
        animationSpec = tween(160),
        label = "field_border"
    )
    val previewName = outputFileNameState.text.toString().trim().ifBlank { "audio" }
    val specsText = remember(video) {
        buildList {
            if (video.bitrate > 0) add("${video.bitrate / 1000} kbps")
            if (video.sampleRate > 0) add("${video.sampleRate / 1000} kHz")
        }.joinToString(" • ")
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = spacedBy(Dp10)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = SpaceBetween,
            verticalAlignment = CenterVertically
        ) {
            Text(
                text = stringResource(R.string.output_file_name),
                style = typography.bodyBold1,
                color = colors.blackWhite
            )
            if (specsText.isNotEmpty()) {
                Text(
                    text = specsText,
                    style = typography.label2,
                    color = colors.grayMutedGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (video.hasAudioTrack) {
            Column(verticalArrangement = spacedBy(Dp8)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Dp16))
                        .background(colors.whiteDarkGray)
                        .border(
                            width = if (isFocused) Dp1 + Dp1 / 2 else Dp1,
                            color = borderColor,
                            shape = RoundedCornerShape(Dp16)
                        )
                        .padding(start = Dp16, end = Dp10, top = Dp10, bottom = Dp10),
                    verticalAlignment = CenterVertically,
                    horizontalArrangement = spacedBy(Dp8)
                ) {
                    BasicTextField(
                        state = outputFileNameState,
                        enabled = enabled,
                        lineLimits = SingleLine,
                        textStyle = typography.body2.copy(color = colors.blackWhite),
                        cursorBrush = SolidColor(colors.alwaysPurple),
                        keyboardOptions = KeyboardOptions(imeAction = Done),
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = Dp4)
                            .onFocusChanged { isFocused = it.isFocused }
                            .clearFocusOnKeyboardDismiss(focusManager),
                        decorator = { innerTextField ->
                            Box(contentAlignment = CenterStart) {
                                if (outputFileNameState.text.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.output_file_name_hint),
                                        style = typography.body2,
                                        color = colors.alwaysGray
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                    if (enabled && outputFileNameState.text.isNotEmpty()) {
                        Icon(
                            modifier = Modifier
                                .size(Dp28)
                                .clip(CircleShape)
                                .onCustomClick { outputFileNameState.clearText() }
                                .padding(Dp4),
                            imageVector = ImageVector.vectorResource(R.drawable.ic_clear),
                            tint = colors.alwaysGray,
                            contentDescription = stringResource(R.string.clear)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(Dp10),
                        color = colors.lightSoftPurpleDarkPurple
                    ) {
                        Text(
                            modifier = Modifier.padding(horizontal = Dp10, vertical = Dp6),
                            text = ".${video.outputExtension}",
                            style = typography.labelBold2,
                            color = colors.purpleSoftPurple
                        )
                    }
                }
                Text(
                    modifier = Modifier.padding(horizontal = Dp4),
                    text = stringResource(
                        R.string.audio_saved_location,
                        "$previewName.${video.outputExtension}"
                    ),
                    style = typography.label3,
                    color = colors.grayMutedGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ConversionSuccessCard(
    fileName: String,
    fileSizeBytes: Long,
    formatLabel: String?
) {
    val context = LocalContext.current
    val accentColor = colors.purpleSoftPurple

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dp24))
            .background(colors.whiteDarkGray)
            .border(
                width = Dp1,
                color = accentColor.copy(alpha = if (isDarkMode) 0.32f else 0.24f),
                shape = RoundedCornerShape(Dp24)
            )
    ) {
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
            horizontalArrangement = spacedBy(Dp12),
            verticalAlignment = CenterVertically
        ) {
            SuccessCheckBadge(size = Dp32)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.conversion_complete),
                    style = typography.bodyBold2,
                    color = colors.blackWhite
                )
                Text(
                    text = stringResource(R.string.conversion_complete_desc),
                    style = typography.label2,
                    color = colors.grayMutedGray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (fileSizeBytes > 0L) {
                Surface(
                    shape = CircleShape,
                    color = if (isDarkMode) colors.whiteDark.copy(alpha = 0.72f) else colors.whiteDarkGray,
                    border = BorderStroke(Dp1, accentColor.copy(alpha = if (isDarkMode) 0.32f else 0.2f))
                ) {
                    Text(
                        modifier = Modifier.padding(horizontal = Dp10, vertical = Dp4),
                        text = formatFileSize(fileSizeBytes),
                        style = typography.labelBold3,
                        color = accentColor
                    )
                }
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
                horizontalArrangement = spacedBy(Dp12),
                verticalAlignment = CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(Dp40)
                        .clip(RoundedCornerShape(Dp12))
                        .background(colors.lightSoftPurpleDarkPurple),
                    contentAlignment = Center
                ) {
                    Icon(
                        modifier = Modifier.size(Dp20),
                        painter = painterResource(R.drawable.ic_audio_extractor),
                        tint = accentColor,
                        contentDescription = null
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = spacedBy(Dp2)
                ) {
                    Text(
                        text = fileName,
                        style = typography.bodyBold2,
                        color = colors.blackWhite,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.audio_saved_location, fileName),
                        style = typography.label2,
                        color = colors.grayMutedGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (formatLabel.isNullOrBlank().not()) {
                    Surface(
                        shape = CircleShape,
                        color = colors.lightSoftPurpleDarkPurple
                    ) {
                        Text(
                            modifier = Modifier.padding(horizontal = Dp10, vertical = Dp4),
                            text = formatLabel,
                            style = typography.labelBold3,
                            color = accentColor
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Dp14))
                    .background(if (isDarkMode) colors.whiteDark.copy(alpha = 0.65f) else colors.lightSoftPurpleDark)
                    .padding(horizontal = Dp14, vertical = Dp12)
            ) {
                StaticAudioWaveform(
                    accentColor = accentColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dp28)
                )
            }

            HorizontalDivider(
                thickness = Dp1,
                color = colors.blackWhite.copy(alpha = 0.08f)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Dp8))
                    .onCustomClick { navigateToMusicFolder(context) }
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
                        text = "Music",
                        style = typography.labelBold1,
                        color = accentColor,
                        maxLines = 1
                    )
                    Icon(
                        modifier = Modifier.size(Dp14),
                        imageVector = ImageVector.vectorResource(R.drawable.ic_arrow_started),
                        tint = accentColor,
                        contentDescription = null
                    )
                }
            }
        }
    }
}

@Composable
private fun StaticAudioWaveform(
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val barCount = RESULT_WAVEFORM_WEIGHTS.size
        val gap = 5.dp.toPx()
        val barWidth = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(2.dp.toPx())
        val cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)

        RESULT_WAVEFORM_WEIGHTS.forEachIndexed { index, weight ->
            val barHeight = (size.height * weight).coerceAtLeast(4.dp.toPx())
            val x = index * (barWidth + gap)
            val y = (size.height - barHeight) / 2f
            drawRoundRect(
                color = accentColor.copy(alpha = 0.28f + (weight * 0.68f)),
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = cornerRadius
            )
        }
    }
}

@Composable
private fun ErrorBannerCard(message: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dp16))
            .background(colors.lightRedDarkRed)
            .border(Dp1, colors.redSoftRed.copy(alpha = if (isDarkMode) 0.35f else 0.22f), RoundedCornerShape(Dp16))
            .padding(Dp16),
        horizontalArrangement = spacedBy(Dp12),
        verticalAlignment = CenterVertically
    ) {
        Icon(
            modifier = Modifier.size(Dp20),
            painter = painterResource(R.drawable.ic_report),
            tint = colors.redSoftRed,
            contentDescription = null
        )
        Text(
            modifier = Modifier.weight(1f),
            text = message,
            style = typography.body3,
            color = colors.blackWhite
        )
    }
}

@Composable
private fun SuccessCheckBadge(size: Dp) {
    val bgColor = colors.alwaysPurple
    val checkColor = colors.alwaysWhiteBlack

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor)
            .drawWithCache {
                val path = Path().apply {
                    moveTo(this@drawWithCache.size.width * 0.28f, this@drawWithCache.size.height * 0.52f)
                    lineTo(this@drawWithCache.size.width * 0.44f, this@drawWithCache.size.height * 0.68f)
                    lineTo(this@drawWithCache.size.width * 0.74f, this@drawWithCache.size.height * 0.35f)
                }
                val stroke = Stroke(
                    width = this@drawWithCache.size.minDimension * 0.11f,
                    cap = Round,
                    join = StrokeJoin.Round
                )
                onDrawBehind {
                    drawPath(path = path, color = checkColor, style = stroke)
                }
            }
    )
}

@Composable
private fun ActionButtonsSection(
    uiState: VideoToAudioUiState,
    outputFileName: String,
    onPickVideo: () -> Unit,
    onConvert: () -> Unit,
    onClear: () -> Unit,
    onPlayAudio: (File) -> Unit
) {
    val video = uiState.selectedVideo

    when (val conversionState = uiState.conversionState) {
        is Success -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = spacedBy(Dp12)
            ) {
                MeverButton(
                    modifier = Modifier
                        .weight(1f)
                        .height(Dp52),
                    title = stringResource(R.string.convert_another),
                    textStyle = typography.bodyBold2,
                    buttonType = Outlined(
                        borderColor = colors.purpleSoftPurple,
                        contentColor = colors.purpleSoftPurple
                    ),
                    onClick = onClear
                )
                MeverButton(
                    modifier = Modifier
                        .weight(1f)
                        .height(Dp52),
                    title = stringResource(R.string.play_audio),
                    trailingIcon = painterResource(R.drawable.ic_play),
                    trailingIconSize = Dp20,
                    buttonType = Filled(
                        backgroundColor = colors.alwaysPurple,
                        contentColor = colors.alwaysWhiteBlack
                    ),
                    onClick = { onPlayAudio(conversionState.file) }
                )
            }
        }

        else -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = spacedBy(Dp12)
            ) {
                val canConvert = video != null &&
                    video.hasAudioTrack &&
                    outputFileName.isNotBlank() &&
                    uiState.isConverting.not()
                MeverButton(
                    modifier = Modifier
                        .weight(1f)
                        .height(Dp52),
                    title = when {
                        video == null -> stringResource(R.string.select_video)
                        conversionState is Failed -> stringResource(R.string.retry)
                        else -> stringResource(R.string.convert_to_audio)
                    },
                    buttonType = Filled(
                        backgroundColor = colors.alwaysPurple,
                        contentColor = colors.alwaysWhiteBlack
                    ),
                    isLoading = uiState.isConverting || uiState.isInspecting,
                    isEnabled = when {
                        uiState.isConverting || uiState.isInspecting -> false
                        video == null -> true
                        else -> canConvert
                    },
                    onClick = {
                        if (video == null) onPickVideo() else onConvert()
                    }
                )
                if (video != null && uiState.isConverting.not()) {
                    MeverButton(
                        modifier = Modifier
                            .weight(0.38f)
                            .height(Dp52),
                        title = stringResource(R.string.clear),
                        buttonType = Outlined(
                            borderColor = colors.purpleSoftPurple,
                            contentColor = colors.purpleSoftPurple
                        ),
                        onClick = onClear
                    )
                }
            }
        }
    }
}

private fun VideoToAudioUiState.getBottomPadding(): Dp =
    if (selectedVideo != null || conversionState is Success) Dp120 else Dp24

private fun isMeaningfulFileName(fileName: String): Boolean {
    if (fileName.isBlank()) return false
    val stem = fileName.substringBeforeLast('.')
    return stem.isNotBlank() && stem.all { it.isDigit() }.not()
}

private fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> "${getTwoDecimals(gb)} GB"
        mb >= 1.0 -> "${getTwoDecimals(mb)} MB"
        kb >= 1.0 -> "${getTwoDecimals(kb)} KB"
        else -> "$bytes B"
    }
}
