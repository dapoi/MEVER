package com.dapascript.mever.feature.home.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.GetContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement.Center as ArrangementCenter
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material3.SnackbarDuration.Long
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
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.BottomStart
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterStart
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.TopEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap.Companion.Round
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale.Companion.Crop
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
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
import com.dapascript.mever.core.common.ui.attr.MeverTopBarAttr.TopBarArgs
import com.dapascript.mever.core.common.ui.component.MeverBannerAd
import com.dapascript.mever.core.common.ui.component.MeverButton
import com.dapascript.mever.core.common.ui.component.MeverSnackbar
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp10
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp14
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp18
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp2
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp20
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp28
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp32
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp4
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp40
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp48
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp52
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp6
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp64
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp72
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.ui.theme.MeverBlack
import com.dapascript.mever.core.common.ui.theme.MeverRed
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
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
import com.dapascript.mever.core.common.util.onCustomClick
import com.dapascript.mever.core.common.util.shareContent
import com.dapascript.mever.core.common.util.state.collectAsStateValue
import com.dapascript.mever.core.navigation.helper.Navigator
import com.dapascript.mever.feature.home.viewmodel.VideoToMp3ConversionState
import com.dapascript.mever.feature.home.viewmodel.VideoToMp3ConversionState.Converting
import com.dapascript.mever.feature.home.viewmodel.VideoToMp3ConversionState.Failed
import com.dapascript.mever.feature.home.viewmodel.VideoToMp3ConversionState.Success
import com.dapascript.mever.feature.home.viewmodel.VideoToMp3UiState
import com.dapascript.mever.feature.home.viewmodel.VideoToMp3ViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import java.io.File

private val SUPPORTED_FORMATS = listOf("MP4", "MKV", "MOV", "WEBM")

@Composable
internal fun VideoToMp3Screen(
    navigator: Navigator,
    viewModel: VideoToMp3ViewModel = hiltViewModel()
) = with(viewModel) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val uiState = uiState.collectAsStateValue()
    val isProActive = isProActive.collectAsStateValue()
    var snackbarMessage by remember { mutableStateOf("") }

    val videoPickerLauncher = rememberLauncherForActivityResult(contract = GetContent()) { uri ->
        uri?.let { selectVideo(it) }
    }

    val onPickVideo = {
        if (!uiState.isConverting && !uiState.isInspecting) {
            videoPickerLauncher.launch("video/*")
        }
    }

    val onConvertClick = {
        convertToAudio(
            onSuccess = {
                snackbarMessage = resources.getString(R.string.audio_extracted_success)
            }
        )
    }

    VideoToMp3Content(
        uiState = uiState,
        isProActive = isProActive,
        outputFileNameState = outputFileNameState,
        snackbarMessage = snackbarMessage,
        onBack = { navigator.navigateBack() },
        onPickVideo = onPickVideo,
        onConvert = onConvertClick,
        onClear = ::clearVideo,
        onPlayAudio = { file -> navigateToMusic(context, file) },
        onShareAudio = { file ->
            shareContent(context = context, contentPath = file.absolutePath)
        },
        onClearSnackbar = { snackbarMessage = "" }
    )
}

@Composable
internal fun VideoToMp3Content(
    uiState: VideoToMp3UiState,
    isProActive: Boolean,
    outputFileNameState: TextFieldState,
    snackbarMessage: String,
    onBack: () -> Unit,
    onPickVideo: () -> Unit,
    onConvert: () -> Unit,
    onClear: () -> Unit,
    onPlayAudio: (File) -> Unit,
    onShareAudio: (File) -> Unit,
    onClearSnackbar: () -> Unit
) {
    val deviceType = LocalDeviceType.current
    val listState = rememberLazyListState()
    val showBottomFade by remember { derivedStateOf { listState.canScrollForward } }
    val isCollapsed by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 40
        }
    }
    val headerAlpha by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 0f
            else (1f - (listState.firstVisibleItemScrollOffset / 100f)).coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }
            .distinctUntilChanged()
            .filter { !it }
            .collect {
                if (listState.firstVisibleItemIndex == 0) {
                    val offset = listState.firstVisibleItemScrollOffset
                    if (offset in 1..100) {
                        val target = if (offset < 50) 0 else 1
                        listState.animateScrollToItem(target)
                    }
                }
            }
    }

    BaseScreen(
        topBarArgs = TopBarArgs(
            title = if (isCollapsed) stringResource(R.string.audio_extractor) else ""
        ),
        onBackHandler = onBack
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = Dp64)
                    .imePadding()
                    .fadingEdge(
                        side = Bottom,
                        isVisible = showBottomFade
                    )
            ) {
                if (isCollapsed) {
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(),
                        thickness = Dp1,
                        color = colors.blackWhite.copy(alpha = 0.12f)
                    )
                }
                CompositionLocalProvider(LocalOverscrollFactory provides null) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        state = listState,
                        contentPadding = PaddingValues(bottom = 140.dp)
                    ) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        top = Dp16,
                                        start = Dp24,
                                        end = Dp24,
                                        bottom = Dp24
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
                                    color = colors.grayLightGray
                                )
                            }
                        }
                        item {
                            if (deviceType == PHONE) {
                                PhoneVideoToMp3Layout(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = Dp24),
                                    uiState = uiState,
                                    outputFileNameState = outputFileNameState,
                                    onPickVideo = onPickVideo,
                                    onConvert = onConvert,
                                    onClear = onClear,
                                    onPlayAudio = onPlayAudio,
                                    onShareAudio = onShareAudio
                                )
                            } else {
                                TabletVideoToMp3Layout(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = Dp24),
                                    uiState = uiState,
                                    outputFileNameState = outputFileNameState,
                                    onPickVideo = onPickVideo,
                                    onConvert = onConvert,
                                    onClear = onClear,
                                    onPlayAudio = onPlayAudio,
                                    onShareAudio = onShareAudio
                                )
                            }
                        }
                    }
                }
            }

            MeverBannerAd(
                isProActive = isProActive,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(BottomCenter)
                    .navigationBarsPadding()
            )
            MeverSnackbar(
                modifier = Modifier
                    .align(BottomCenter)
                    .padding(start = Dp24, end = Dp24, bottom = Dp48)
                    .navigationBarsPadding(),
                message = snackbarMessage,
                duration = Long,
                actionMessage = if (uiState.convertedFile != null) {
                    stringResource(R.string.view)
                } else null,
                onClickSnackbarAction = {
                    uiState.convertedFile?.let(onPlayAudio)
                },
                onClearSnackbar = onClearSnackbar
            )
        }
    }
}

@Composable
private fun PhoneVideoToMp3Layout(
    uiState: VideoToMp3UiState,
    outputFileNameState: TextFieldState,
    onPickVideo: () -> Unit,
    onConvert: () -> Unit,
    onClear: () -> Unit,
    onPlayAudio: (File) -> Unit,
    onShareAudio: (File) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = spacedBy(Dp20)
    ) {
        VideoStageCard(
            modifier = Modifier.fillMaxWidth(),
            video = uiState.selectedVideo,
            isInspecting = uiState.isInspecting,
            conversionState = uiState.conversionState,
            onPickVideo = onPickVideo
        )
        VideoToMp3DetailsSection(
            modifier = Modifier.fillMaxWidth(),
            uiState = uiState,
            outputFileNameState = outputFileNameState,
            onPickVideo = onPickVideo,
            onConvert = onConvert,
            onClear = onClear,
            onPlayAudio = onPlayAudio,
            onShareAudio = onShareAudio
        )
    }
}

@Composable
private fun TabletVideoToMp3Layout(
    uiState: VideoToMp3UiState,
    outputFileNameState: TextFieldState,
    onPickVideo: () -> Unit,
    onConvert: () -> Unit,
    onClear: () -> Unit,
    onPlayAudio: (File) -> Unit,
    onShareAudio: (File) -> Unit,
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
        VideoToMp3DetailsSection(
            modifier = Modifier.weight(1f),
            uiState = uiState,
            outputFileNameState = outputFileNameState,
            onPickVideo = onPickVideo,
            onConvert = onConvert,
            onClear = onClear,
            onPlayAudio = onPlayAudio,
            onShareAudio = onShareAudio
        )
    }
}

@Composable
private fun VideoStageCard(
    video: VideoMetadata?,
    isInspecting: Boolean,
    conversionState: VideoToMp3ConversionState,
    onPickVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBusy = isInspecting || conversionState is Converting
    val cornerRadius = Dp24
    val cardShape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .aspectRatio(if (video == null) 16f / 11f else 16f / 9f)
            .clip(cardShape)
            .background(if (video == null) colors.whiteDarkGray else MeverBlack)
            .then(
                if (video != null) {
                    Modifier.border(
                        width = Dp1,
                        color = colors.blackWhite.copy(alpha = 0.08f),
                        shape = cardShape
                    )
                } else Modifier
            )
            .onCustomClick(enabled = !isBusy && video == null) { onPickVideo() },
        contentAlignment = Center
    ) {
        if (video == null) {
            DashedBorderOverlay(
                cornerRadius = cornerRadius,
                color = colors.alwaysPurple.copy(alpha = 0.35f),
                strokeWidth = Dp2
            )
            EmptyDropzoneContent()
        } else {
            val thumbnail = video.thumbnail
            if (thumbnail != null && !thumbnail.isRecycled) {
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
                        .background(colors.lightRedDarkGray),
                    contentAlignment = Center
                ) {
                    Icon(
                        modifier = Modifier.size(Dp48),
                        painter = painterResource(R.drawable.ic_audio_extractor),
                        tint = MeverRed.copy(alpha = 0.85f),
                        contentDescription = null
                    )
                }
            }

            // Bottom gradient scrim for legible badges on bright thumbnails
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dp72)
                    .align(BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, MeverBlack.copy(alpha = 0.72f))
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Dp12)
            ) {
                if (!isBusy) {
                    Surface(
                        modifier = Modifier.align(TopEnd),
                        shape = CircleShape,
                        color = MeverBlack.copy(alpha = 0.62f),
                        onClick = onPickVideo
                    ) {
                        Text(
                            modifier = Modifier.padding(horizontal = Dp14, vertical = Dp6),
                            text = stringResource(R.string.change_video),
                            style = typography.labelBold2,
                            color = MeverWhite
                        )
                    }
                }

                Row(
                    modifier = Modifier.align(BottomStart),
                    horizontalArrangement = spacedBy(Dp8),
                    verticalAlignment = CenterVertically
                ) {
                    if (video.durationMs > 0L) {
                        StageBadge(text = convertToTimeFormat(video.durationMs))
                    }
                    StageBadge(
                        text = video.audioFormatLabel,
                        isError = !video.hasAudioTrack
                    )
                }
            }
        }

        if (isInspecting) {
            InspectingOverlay(text = stringResource(R.string.inspecting_video))
        }

        if (conversionState is Converting) {
            ConvertingOverlay(progress = conversionState.progress)
        }
    }
}

@Composable
private fun DashedBorderOverlay(
    cornerRadius: Dp,
    color: Color,
    strokeWidth: Dp
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .padding(strokeWidth / 2)
    ) {
        val radiusPx = cornerRadius.toPx()
        drawRoundRect(
            color = color,
            cornerRadius = CornerRadius(radiusPx, radiusPx),
            style = Stroke(
                width = strokeWidth.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f)
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmptyDropzoneContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Dp24, vertical = Dp20),
        horizontalAlignment = CenterHorizontally,
        verticalArrangement = ArrangementCenter
    ) {
        Box(
            modifier = Modifier
                .size(Dp72)
                .clip(CircleShape)
                .background(colors.lightRedDarkGray),
            contentAlignment = Center
        ) {
            Icon(
                modifier = Modifier.size(Dp32),
                painter = painterResource(R.drawable.ic_audio_extractor),
                tint = MeverRed.copy(alpha = 0.9f),
                contentDescription = null
            )
        }
        Spacer(modifier = Modifier.height(Dp16))
        Text(
            text = stringResource(R.string.pick_video_title),
            style = typography.bodyBold1,
            color = colors.blackWhite,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(Dp10))
        FlowRow(
            horizontalArrangement = spacedBy(Dp6, CenterHorizontally),
            verticalArrangement = spacedBy(Dp6)
        ) {
            SUPPORTED_FORMATS.forEach { format ->
                Surface(
                    shape = RoundedCornerShape(Dp8),
                    color = colors.whiteDark,
                    modifier = Modifier.border(
                        width = Dp1,
                        color = colors.blackWhite.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(Dp8)
                    )
                ) {
                    Text(
                        modifier = Modifier.padding(horizontal = Dp8, vertical = Dp4),
                        text = format,
                        style = typography.labelBold3,
                        color = colors.grayLightGray
                    )
                }
            }
        }
    }
}

@Composable
private fun StageBadge(
    text: String,
    isError: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(Dp8),
        color = if (isError) MeverRed.copy(alpha = 0.9f) else MeverBlack.copy(alpha = 0.65f)
    ) {
        Text(
            modifier = Modifier.padding(horizontal = Dp8, vertical = Dp4),
            text = text,
            style = typography.labelBold3,
            color = MeverWhite
        )
    }
}

@Composable
private fun InspectingOverlay(text: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MeverBlack.copy(alpha = 0.62f)),
        contentAlignment = Center
    ) {
        Column(
            horizontalAlignment = CenterHorizontally,
            verticalArrangement = spacedBy(Dp12)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(Dp32),
                color = MeverWhite,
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

@Composable
private fun ConvertingOverlay(progress: Float) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 200),
        label = "conversion_progress"
    )
    val percent = (animatedProgress * 100f).toInt().coerceIn(0, 100)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MeverBlack.copy(alpha = 0.72f))
            .padding(horizontal = Dp24),
        contentAlignment = Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = CenterHorizontally,
            verticalArrangement = spacedBy(Dp12)
        ) {
            Text(
                text = "$percent%",
                style = typography.h2,
                color = MeverWhite
            )
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dp8)
                    .clip(CircleShape),
                color = colors.alwaysPurple,
                trackColor = MeverWhite.copy(alpha = 0.25f),
                strokeCap = Round
            )
            Text(
                text = stringResource(R.string.converting_audio),
                style = typography.body3,
                color = MeverWhite.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun VideoToMp3DetailsSection(
    uiState: VideoToMp3UiState,
    outputFileNameState: TextFieldState,
    onPickVideo: () -> Unit,
    onConvert: () -> Unit,
    onClear: () -> Unit,
    onPlayAudio: (File) -> Unit,
    onShareAudio: (File) -> Unit,
    modifier: Modifier = Modifier
) {
    val video = uiState.selectedVideo
    val conversionState = uiState.conversionState
    val errorMessage = uiState.inspectError ?: (conversionState as? Failed)?.message

    Column(
        modifier = modifier,
        verticalArrangement = spacedBy(Dp16)
    ) {
        AnimatedContent(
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
                        if (!errorMessage.isNullOrBlank()) {
                            ErrorBannerCard(message = errorMessage)
                        } else {
                            InlineHintRow(text = stringResource(R.string.video_to_mp3_hint_idle))
                        }
                    }

                    StageView.READY -> {
                        if (video != null) {
                            VideoInfoCard(video = video)
                            if (video.hasAudioTrack) {
                                OutputFileNameSection(
                                    state = outputFileNameState,
                                    extension = video.outputExtension,
                                    enabled = !uiState.isConverting
                                )
                            }
                        }
                        if (!errorMessage.isNullOrBlank()) {
                            ErrorBannerCard(message = errorMessage)
                        }
                    }

                    StageView.SUCCESS -> {
                        val success = conversionState as? Success
                        if (success != null) {
                            ConversionSuccessCard(
                                fileName = success.file.name,
                                fileSizeBytes = success.fileSizeBytes
                            )
                        }
                    }
                }
            }
        }

        ActionButtonsSection(
            uiState = uiState,
            outputFileName = outputFileNameState.text.toString(),
            onPickVideo = onPickVideo,
            onConvert = onConvert,
            onClear = onClear,
            onPlayAudio = onPlayAudio,
            onShareAudio = onShareAudio
        )
    }
}

private enum class StageView { IDLE, READY, SUCCESS }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VideoInfoCard(video: VideoMetadata) {
    val chips = remember(video) {
        buildList {
            if (video.fileSizeBytes > 0L) add(formatFileSize(video.fileSizeBytes))
            if (video.durationMs > 0L) add(convertToTimeFormat(video.durationMs))
            if (video.bitrate > 0) add("${video.bitrate / 1000} kbps")
            if (video.sampleRate > 0) add("${video.sampleRate / 1000} kHz")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dp20))
            .background(colors.whiteDarkGray)
            .border(
                width = Dp1,
                color = colors.blackWhite.copy(alpha = 0.06f),
                shape = RoundedCornerShape(Dp20)
            )
            .padding(Dp16),
        verticalArrangement = spacedBy(Dp12)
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
                    .background(colors.lightRedDarkGray),
                contentAlignment = Center
            ) {
                Icon(
                    modifier = Modifier.size(Dp20),
                    painter = painterResource(R.drawable.ic_music),
                    tint = MeverRed.copy(alpha = 0.85f),
                    contentDescription = null
                )
            }
            Text(
                modifier = Modifier.weight(1f),
                text = video.fileName,
                style = typography.bodyBold2,
                color = colors.blackWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (chips.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = spacedBy(Dp8),
                verticalArrangement = spacedBy(Dp8)
            ) {
                chips.forEach { chip ->
                    Surface(
                        shape = RoundedCornerShape(Dp8),
                        color = colors.whiteDark
                    ) {
                        Text(
                            modifier = Modifier.padding(horizontal = Dp10, vertical = Dp4),
                            text = chip,
                            style = typography.labelBold3,
                            color = colors.grayLightGray
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OutputFileNameSection(
    state: TextFieldState,
    extension: String,
    enabled: Boolean
) {
    val focusManager = LocalFocusManager.current
    val previewName = state.text.toString().trim().ifBlank { "audio" }

    Column(verticalArrangement = spacedBy(Dp8)) {
        Text(
            text = stringResource(R.string.output_file_name),
            style = typography.bodyBold3,
            color = colors.blackWhite
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Dp16))
                .background(colors.whiteDarkGray)
                .border(
                    width = Dp1,
                    color = colors.blackWhite.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(Dp16)
                )
                .padding(start = Dp16, end = Dp8, top = Dp8, bottom = Dp8),
            verticalAlignment = CenterVertically,
            horizontalArrangement = SpaceBetween
        ) {
            BasicTextField(
                state = state,
                enabled = enabled,
                lineLimits = SingleLine,
                textStyle = typography.body2.copy(color = colors.blackWhite),
                cursorBrush = SolidColor(colors.alwaysPurple),
                keyboardOptions = KeyboardOptions(imeAction = Done),
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = Dp4)
                    .clearFocusOnKeyboardDismiss(focusManager),
                decorator = { innerTextField ->
                    Box(contentAlignment = CenterStart) {
                        if (state.text.isEmpty()) {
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
            if (enabled && state.text.isNotEmpty()) {
                Icon(
                    modifier = Modifier
                        .size(Dp28)
                        .clip(CircleShape)
                        .onCustomClick { state.clearText() }
                        .padding(Dp4),
                    imageVector = ImageVector.vectorResource(R.drawable.ic_clear),
                    tint = colors.alwaysGray,
                    contentDescription = stringResource(R.string.clear)
                )
            }
            Spacer(modifier = Modifier.width(Dp6))
            Surface(
                shape = RoundedCornerShape(Dp10),
                color = colors.lightSoftPurpleDark
            ) {
                Text(
                    modifier = Modifier.padding(horizontal = Dp10, vertical = Dp6),
                    text = ".$extension",
                    style = typography.labelBold2,
                    color = colors.alwaysPurple
                )
            }
        }
        Text(
            modifier = Modifier.padding(horizontal = Dp4),
            text = stringResource(R.string.audio_saved_location, "$previewName.$extension"),
            style = typography.label2,
            color = colors.alwaysGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ConversionSuccessCard(
    fileName: String,
    fileSizeBytes: Long
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dp24))
            .background(colors.lightGreenDarkGray)
            .border(
                width = Dp1,
                color = colors.blackWhite.copy(alpha = 0.06f),
                shape = RoundedCornerShape(Dp24)
            )
            .padding(Dp20),
        horizontalAlignment = CenterHorizontally,
        verticalArrangement = spacedBy(Dp10)
    ) {
        Box(
            modifier = Modifier
                .size(Dp52)
                .clip(CircleShape)
                .background(colors.alwaysPurple),
            contentAlignment = Center
        ) {
            Icon(
                modifier = Modifier.size(Dp24),
                painter = painterResource(R.drawable.ic_round_checked),
                tint = colors.alwaysWhiteBlack,
                contentDescription = null
            )
        }
        Text(
            text = stringResource(R.string.conversion_complete),
            style = typography.bodyBold1,
            color = colors.blackWhite,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.audio_saved_location, fileName),
            style = typography.body3,
            color = colors.blackWhite.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (fileSizeBytes > 0L) {
            Surface(
                shape = CircleShape,
                color = colors.whiteDark.copy(alpha = 0.7f)
            ) {
                Text(
                    modifier = Modifier.padding(horizontal = Dp12, vertical = Dp4),
                    text = formatFileSize(fileSizeBytes),
                    style = typography.labelBold2,
                    color = colors.blackWhite
                )
            }
        }
    }
}

@Composable
private fun ErrorBannerCard(message: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dp16))
            .background(colors.lightRedDarkGray)
            .border(Dp1, MeverRed.copy(alpha = 0.22f), RoundedCornerShape(Dp16))
            .padding(Dp16),
        horizontalArrangement = spacedBy(Dp12),
        verticalAlignment = CenterVertically
    ) {
        Icon(
            modifier = Modifier.size(Dp20),
            painter = painterResource(R.drawable.ic_report),
            tint = MeverRed,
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
private fun InlineHintRow(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dp4),
        horizontalArrangement = spacedBy(Dp8),
        verticalAlignment = CenterVertically
    ) {
        Icon(
            modifier = Modifier.size(Dp18),
            painter = painterResource(R.drawable.ic_music),
            tint = colors.alwaysGray,
            contentDescription = null
        )
        Text(
            text = text,
            style = typography.body3,
            color = colors.grayLightGray
        )
    }
}

@Composable
private fun ActionButtonsSection(
    uiState: VideoToMp3UiState,
    outputFileName: String,
    onPickVideo: () -> Unit,
    onConvert: () -> Unit,
    onClear: () -> Unit,
    onPlayAudio: (File) -> Unit,
    onShareAudio: (File) -> Unit
) {
    val video = uiState.selectedVideo
    val conversionState = uiState.conversionState

    when (conversionState) {
        is Success -> {
            Column(verticalArrangement = spacedBy(Dp12)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = spacedBy(Dp12)
                ) {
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
                    MeverButton(
                        modifier = Modifier
                            .weight(0.6f)
                            .height(Dp52),
                        title = stringResource(R.string.share),
                        trailingIcon = painterResource(R.drawable.ic_share),
                        trailingIconSize = Dp18,
                        buttonType = Outlined(
                            borderColor = colors.alwaysPurple,
                            contentColor = colors.alwaysPurple
                        ),
                        onClick = { onShareAudio(conversionState.file) }
                    )
                }
                MeverButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dp48),
                    title = stringResource(R.string.convert_another),
                    buttonType = Outlined(
                        borderColor = colors.blackWhite.copy(alpha = 0.16f),
                        contentColor = colors.blackWhite
                    ),
                    onClick = onClear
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
                    !uiState.isConverting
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
                if (video != null && !uiState.isConverting) {
                    MeverButton(
                        modifier = Modifier
                            .weight(0.4f)
                            .height(Dp52),
                        title = stringResource(R.string.clear),
                        buttonType = Outlined(
                            borderColor = colors.alwaysPurple,
                            contentColor = colors.alwaysPurple
                        ),
                        onClick = onClear
                    )
                }
            }
        }
    }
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
