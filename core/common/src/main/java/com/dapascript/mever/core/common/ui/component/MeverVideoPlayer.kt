package com.dapascript.mever.core.common.ui.component

import android.annotation.SuppressLint
import android.app.Activity
import android.app.PictureInPictureParams
import android.content.Context
import android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
import android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
import android.graphics.Rect
import android.net.Uri
import android.os.Build.BRAND
import android.os.Build.FINGERPRINT
import android.os.Build.MODEL
import android.os.Build.PRODUCT
import android.os.Build.VERSION.SDK_INT
import android.os.Build.VERSION_CODES.S
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.Spring.DampingRatioNoBouncy
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Arrangement.SpaceEvenly
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults.Track
import androidx.compose.material3.SliderDefaults.colors
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.ColorFilter.Companion.tint
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toAndroidRectF
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight.Companion.Medium
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.toRect
import androidx.core.net.toUri
import androidx.core.view.doOnAttach
import androidx.core.view.doOnDetach
import androidx.lifecycle.Lifecycle.Event.ON_STOP
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaItem.ClippingConfiguration
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Player.Events
import androidx.media3.common.Player.Listener
import androidx.media3.common.Player.STATE_BUFFERING
import androidx.media3.common.Player.STATE_ENDED
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector.DEFAULT
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.ui.attr.MeverContentViewerAttr.ContentViewerActionMenu
import com.dapascript.mever.core.common.ui.attr.MeverContentViewerAttr.ContentViewerActionMenu.DELETE
import com.dapascript.mever.core.common.ui.attr.MeverContentViewerAttr.ContentViewerActionMenu.EXTRACT_AUDIO
import com.dapascript.mever.core.common.ui.attr.MeverContentViewerAttr.ContentViewerActionMenu.SHARE
import com.dapascript.mever.core.common.ui.attr.MeverTopBarAttr.ActionMenu
import com.dapascript.mever.core.common.ui.attr.MeverTopBarAttr.TopBarArgs
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp0
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp10
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp28
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp32
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp48
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp6
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp64
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.ui.theme.MeverBlack
import com.dapascript.mever.core.common.ui.theme.MeverDark
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.ui.theme.MeverTransparent
import com.dapascript.mever.core.common.ui.theme.MeverWhite
import com.dapascript.mever.core.common.util.LocalActivity
import com.dapascript.mever.core.common.util.convertToTimeFormat
import com.dapascript.mever.core.common.util.displayFileName
import com.dapascript.mever.core.common.util.hideSystemBar
import com.dapascript.mever.core.common.util.onCustomClick
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import java.io.File
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private enum class SeekSide { LEFT, RIGHT }

@UnstableApi
@SuppressLint("SourceLockedOrientationActivity", "ImplicitSamInstance")
@Composable
fun MeverVideoPlayer(
    fileName: String,
    video: String,
    isPreview: Boolean,
    isAutoplayTarget: Boolean,
    isPageVisible: Boolean,
    isFullScreen: Boolean,
    isScrolling: Boolean,
    isPipEnabled: Boolean,
    isDeletable: Boolean,
    modifier: Modifier = Modifier,
    onClickDelete: () -> Unit,
    onClickShare: () -> Unit,
    onClickBack: () -> Unit,
    onClickExtractAudio: (() -> Unit)? = null,
    onFullScreenChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val actionMenus = remember(isDeletable, onClickExtractAudio) {
        ContentViewerActionMenu.entries.filter { menu ->
            (!isDeletable.not() || menu != DELETE) && (onClickExtractAudio != null || menu != EXTRACT_AUDIO)
        }
    }

    // Player
    val httpFactory = remember {
        DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(10_000)
            .setReadTimeoutMs(10_000)
            .setAllowCrossProtocolRedirects(true)
    }
    val dataSourceFactory = remember { DefaultDataSource.Factory(context, httpFactory) }
    val mediaSourceFactory = remember { DefaultMediaSourceFactory(dataSourceFactory) }
    val renderersFactory = remember { renderersFactory(context) }
    val player = remember(context) {
        ExoPlayer.Builder(context, renderersFactory)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .setUsage(C.USAGE_MEDIA)
                    .build(),
                /* handleAudioFocus = */ true
            )
            .setMediaSourceFactory(mediaSourceFactory)
            .setLoadControl(
                DefaultLoadControl.Builder()
                    .setBufferDurationsMs(15_000, 50_000, 1_000, 1_500)
                    .build()
            )
            .build()
            .apply {
                setSeekParameters(SeekParameters.CLOSEST_SYNC)
            }
    }

    // State
    var totalDuration by rememberSaveable { mutableLongStateOf(0L) }
    var videoTimer by remember { mutableLongStateOf(0L) }
    var bufferedPosition by remember { mutableLongStateOf(0L) }
    var isVideoPlaying by remember { mutableStateOf(false) }
    var playbackState by remember { mutableStateOf<Int?>(null) }
    var isVideoBuffering by remember { mutableStateOf(false) }
    var hasAutoplayed by rememberSaveable { mutableStateOf(false) }
    var showController by remember { mutableStateOf(true) }
    var showDropDownMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showErrorPlayingDialog by remember { mutableStateOf(false) }
    var viewAttached by remember { mutableStateOf(false) }
    var didRecoverOnce by remember { mutableStateOf(false) }
    var lastRect by remember { mutableStateOf<Rect?>(null) }
    var pendingRect by remember { mutableStateOf<Rect?>(null) }

    // Double Tap Seek State
    var seekFeedbackSide by remember { mutableStateOf<SeekSide?>(null) }
    var seekFeedbackSeconds by remember { mutableIntStateOf(0) }
    var seekFeedbackTrigger by remember { mutableIntStateOf(0) }

    val lifecycleOwner by rememberUpdatedState(LocalLifecycleOwner.current)
    val shouldEnterPipMode by rememberUpdatedState(isVideoPlaying)
    val isPipEnabledState by rememberUpdatedState(isPipEnabled)

    // Fullscreen Handlers
    val enterFullScreen = {
        onFullScreenChange(true)
        activity.requestedOrientation = SCREEN_ORIENTATION_USER_LANDSCAPE
    }
    val exitFullScreen = {
        onFullScreenChange(false)
        activity.requestedOrientation = SCREEN_ORIENTATION_USER_PORTRAIT
    }

    BackHandler { if (isFullScreen) exitFullScreen() else onClickBack() }

    LaunchedEffect(isPageVisible, isAutoplayTarget, isScrolling) {
        if (isPageVisible) {
            snapshotFlow { isScrolling }.first { it.not() }
            if (isAutoplayTarget && hasAutoplayed.not()) {
                player.playWhenReady = true
                showController = true
                hasAutoplayed = true
            }
        } else {
            player.pause()
        }
    }

    LaunchedEffect(showController, showDropDownMenu, isVideoBuffering, isFullScreen) {
        hideSystemBar(activity, showController.not() && isFullScreen)
        if (showController && showDropDownMenu.not() && isVideoBuffering.not()) {
            delay(2.seconds)
            showController = false
        }
    }

    LaunchedEffect(seekFeedbackTrigger) {
        if (seekFeedbackTrigger > 0) {
            delay(600.milliseconds)
            seekFeedbackSide = null
            seekFeedbackSeconds = 0
        }
    }

    LaunchedEffect(player) {
        while (isActive) {
            videoTimer = player.currentPosition
            bufferedPosition = player.bufferedPosition
            delay(300.milliseconds)
        }
    }

    LaunchedEffect(isVideoBuffering) {
        if (isVideoBuffering && isPreview.not() && didRecoverOnce.not()) {
            delay(5.seconds)
            if (isVideoBuffering) {
                didRecoverOnce = true
                player.seekTo(player.currentPosition)
                player.playWhenReady = true
            }
        }
        if (isVideoBuffering.not()) didRecoverOnce = false
    }

    LaunchedEffect(viewAttached, video, isPreview) {
        if (viewAttached) {
            val videoUri = if (video.startsWith("/")) {
                Uri.fromFile(File(video))
            } else video.toUri()
            val itemBuilder = MediaItem.Builder()
                .setUri(videoUri)
                .setClipping(isPreview)

            player.setMediaItem(itemBuilder.build())
            player.prepare()
        }
    }

    LaunchedEffect(pendingRect, isPipEnabledState, isVideoPlaying) {
        if (isPipEnabledState && isVideoPlaying && pendingRect != null && pendingRect != lastRect) {
            delay(60.milliseconds)
            activity.updatePipParams(autoEnter = true, sourceRect = pendingRect)
            lastRect = pendingRect
        }
    }

    DisposableEffect(video) {
        val listener = object : Listener {
            override fun onEvents(player: Player, events: Events) {
                super.onEvents(player, events)
                totalDuration = player.duration.coerceAtLeast(0L)
                playbackState = player.playbackState
            }

            override fun onPlaybackStateChanged(state: Int) {
                super.onPlaybackStateChanged(state)
                playbackState = state
                isVideoBuffering = state == STATE_BUFFERING
            }

            override fun onRenderedFirstFrame() {
                super.onRenderedFirstFrame()
                isVideoBuffering = false
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                super.onIsPlayingChanged(isPlaying)
                isVideoPlaying = isPlaying
            }

            override fun onPlayerError(error: PlaybackException) {
                super.onPlayerError(error)
                showErrorPlayingDialog = true
            }
        }
        val onUserLeaveBehavior: () -> Unit = {
            when {
                shouldEnterPipMode && isPipEnabledState -> {
                    activity.enterPictureInPictureMode(
                        PictureInPictureParams.Builder().build()
                    )
                }

                isPipEnabledState.not() -> {
                    player.pause()
                }
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == ON_STOP && isPipEnabledState.not()) player.pause()
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        if (SDK_INT < S) activity.addOnUserLeaveHintListener(onUserLeaveBehavior)

        player.addListener(listener)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            player.removeListener(listener)
            if (SDK_INT < S) activity.removeOnUserLeaveHintListener(onUserLeaveBehavior)
            if (SDK_INT >= S) activity.updatePipParams(autoEnter = false)
            player.stop()
            player.clearMediaItems()
            hideSystemBar(activity, false)
        }
    }

    DisposableEffect(Unit) { onDispose { player.release() } }

    MeverDialog(
        showDialog = showErrorPlayingDialog,
        description = stringResource(R.string.failed_playback),
        primaryActionLabel = stringResource(R.string.close),
        secondaryActionLabel = null,
        titleColor = MeverWhite,
        descriptionColor = MeverWhite,
        backgroundColor = MeverDark,
        primaryActionColor = colors.alwaysPurple,
        onClickPrimaryAction = { onClickBack() }
    )

    Box(modifier = modifier.keepScreenOn()) {
        VideoPlayer(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { layoutCoordinates ->
                    pendingRect = if (isVideoPlaying && isPipEnabledState) {
                        layoutCoordinates.boundsInWindow().toAndroidRectF().toRect()
                    } else null
                },
            context = context,
            player = player,
            title = displayFileName(fileName),
            isPreview = isPreview,
            isVideoBuffering = isVideoBuffering,
            iconPlayOrPause = if (isVideoPlaying) R.drawable.ic_pause else R.drawable.ic_play,
            isControllerVisible = showController,
            isFullScreen = isFullScreen,
            seekFeedbackSide = seekFeedbackSide,
            seekFeedbackSeconds = seekFeedbackSeconds,
            seekFeedbackTrigger = seekFeedbackTrigger,
            videoTimer = videoTimer,
            totalDuration = totalDuration.coerceAtLeast(0L),
            bufferProgress = bufferedPosition.toFloat(),
            onClickAny = { showController = showController.not() },
            onClickRewind = {
                player.seekTo((player.currentPosition - 5000).coerceAtLeast(0))
                showController = true
            },
            onClickPlayOrPause = {
                when {
                    player.isPlaying -> player.pause()
                    player.isPlaying.not() && playbackState == STATE_ENDED -> {
                        player.seekTo(0, 0)
                        player.playWhenReady = true
                    }

                    else -> player.play()
                }
            },
            onClickForward = {
                player.seekTo((player.currentPosition + 5000).coerceAtMost(totalDuration.coerceAtLeast(0)))
                showController = true
            },
            onClickFullScreen = { if (isFullScreen) exitFullScreen() else enterFullScreen() },
            onDoubleTapSeek = { isLeft ->
                if (isLeft) {
                    val newPos = (player.currentPosition - 5000).coerceAtLeast(0)
                    player.seekTo(newPos)
                    seekFeedbackSeconds = if (seekFeedbackSide == SeekSide.LEFT) seekFeedbackSeconds + 5 else 5
                    seekFeedbackSide = SeekSide.LEFT
                } else {
                    val newPos = (player.currentPosition + 5000).coerceAtMost(totalDuration.coerceAtLeast(0))
                    player.seekTo(newPos)
                    seekFeedbackSeconds = if (seekFeedbackSide == SeekSide.RIGHT) seekFeedbackSeconds + 5 else 5
                    seekFeedbackSide = SeekSide.RIGHT
                }
                seekFeedbackTrigger++
                showController = false
            },
            onClickActionMenu = { showDropDownMenu = showDropDownMenu.not() },
            onClickBack = if (isFullScreen) exitFullScreen else onClickBack,
            onChangeSeekbar = { position ->
                player.seekTo(position.toLong())
                showController = true
            },
            onViewAttached = { attached -> viewAttached = attached }
        )
        MeverPopupDropDownMenu(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
                .padding(PaddingValues(top = Dp64, end = Dp24)),
            listDropDown = actionMenus,
            label = { it.getText(context) },
            showDropDownMenu = showDropDownMenu,
            backgroundColor = MeverDark,
            textColor = MeverWhite,
            onDismissDropDownMenu = { showDropDownMenu = false },
            onClick = { item ->
                when (item) {
                    DELETE -> showDeleteDialog = true
                    SHARE -> onClickShare()
                    EXTRACT_AUDIO -> onClickExtractAudio?.invoke()
                }
            }
        )
    }

    @Suppress("ASSIGNED_VALUE_IS_NEVER_READ")
    MeverDialog(
        showDialog = showDeleteDialog,
        image = null,
        title = stringResource(R.string.delete_title),
        description = stringResource(R.string.delete_desc),
        titleColor = MeverWhite,
        descriptionColor = MeverWhite,
        backgroundColor = MeverDark,
        secondaryActionColor = MeverWhite,
        primaryActionLabel = stringResource(R.string.delete_button),
        onClickPrimaryAction = {
            onClickDelete()
            onClickBack()
            showDeleteDialog = false
        },
        onClickSecondaryAction = {
            hideSystemBar(activity, true)
            showDeleteDialog = false
        }
    )
}

@Composable
private fun VideoPlayer(
    context: Context,
    player: Player,
    title: String,
    isPreview: Boolean,
    isVideoBuffering: Boolean,
    iconPlayOrPause: Int,
    isControllerVisible: Boolean,
    isFullScreen: Boolean,
    seekFeedbackSide: SeekSide?,
    seekFeedbackSeconds: Int,
    seekFeedbackTrigger: Int,
    videoTimer: Long,
    totalDuration: Long,
    bufferProgress: Float,
    modifier: Modifier = Modifier,
    onClickAny: () -> Unit,
    onClickRewind: () -> Unit,
    onClickPlayOrPause: () -> Unit,
    onClickForward: () -> Unit,
    onClickFullScreen: () -> Unit,
    onDoubleTapSeek: (Boolean) -> Unit,
    onClickActionMenu: (String) -> Unit,
    onClickBack: () -> Unit,
    onChangeSeekbar: (Float) -> Unit,
    onViewAttached: (Boolean) -> Unit
) = Box(
    modifier = modifier.background(MeverBlack)
) {
    AndroidView(
        modifier = Modifier.align(Center),
        factory = {
            PlayerView(context).apply {
                this.player = player
                useController = false
                doOnAttach { onViewAttached(true) }
                doOnDetach { onViewAttached(false) }
            }
        },
        update = { view -> if (view.player !== player) view.player = player }
    )

    // Gesture Layer over AndroidView
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onClickAny() },
                    onDoubleTap = { offset ->
                        val isLeft = offset.x < (size.width / 2f)
                        onDoubleTapSeek(isLeft)
                    }
                )
            }
    )

    // Double Tap Seek Feedback Overlay
    AnimatedVisibility(
        visible = seekFeedbackSide != null,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        seekFeedbackSide?.let { side ->
            SeekFeedbackOverlay(
                side = side,
                seconds = seekFeedbackSeconds,
                trigger = seekFeedbackTrigger
            )
        }
    }

    // Main Player Controls Overlay
    AnimatedVisibility(
        visible = isControllerVisible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MeverBlack.copy(alpha = 0.7f))
        ) {
            MeverTopBar(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
                    .padding(horizontal = Dp24),
                windowInsets = WindowInsets(0, 0, 0, 0),
                topBarArgs = TopBarArgs(
                    actionMenus = if (isPreview) emptyList() else listOf(
                        ActionMenu(
                            icon = R.drawable.ic_more,
                            nameIcon = "More",
                            onClickActionMenu = onClickActionMenu
                        )
                    ),
                    title = title,
                    isCenterTitle = false,
                    topBarColor = MeverTransparent,
                    titleColor = MeverWhite,
                    iconBackColor = MeverWhite,
                    actionMenusColor = MeverWhite
                ),
                onClickBack = onClickBack
            )
            VideoCenterControlSection(
                modifier = Modifier.align(Center),
                isVideoBuffering = isVideoBuffering,
                iconPlayOrPause = iconPlayOrPause,
                onClickRewind = onClickRewind,
                onClickPlay = onClickPlayOrPause,
                onClickForward = onClickForward
            )
            VideoBottomControlSection(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                    .padding(horizontal = Dp24)
                    .align(BottomCenter),
                videoTimer = videoTimer,
                totalDuration = totalDuration,
                isFullScreen = isFullScreen,
                isPreview = isPreview,
                bufferProgress = bufferProgress,
                onChangeSeekbar = onChangeSeekbar,
                onClickFullScreen = onClickFullScreen
            )
        }
    }
}

@Composable
private fun SeekFeedbackOverlay(
    side: SeekSide,
    seconds: Int,
    trigger: Int,
    modifier: Modifier = Modifier
) {
    val isLeft = side == SeekSide.LEFT

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = if (isLeft) Alignment.CenterStart else Alignment.CenterEnd
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Dp48),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = spacedBy(Dp8)
        ) {
            SeekIconWave(
                isLeft = isLeft,
                trigger = trigger
            )
            Text(
                text = "${if (isLeft) "-" else "+"}${seconds}s",
                style = typography.h4.copy(fontWeight = Medium),
                color = MeverWhite
            )
        }
    }
}

@Composable
private fun SeekIconWave(
    isLeft: Boolean,
    trigger: Int,
    modifier: Modifier = Modifier
) {
    var activeIndex by remember { mutableIntStateOf(-1) }

    LaunchedEffect(trigger) {
        if (trigger > 0) {
            val indices = if (isLeft) listOf(2, 1, 0) else listOf(0, 1, 2)
            for (idx in indices) {
                activeIndex = idx
                delay(70.milliseconds)
            }
            delay(100.milliseconds)
            activeIndex = -1
        }
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = CenterVertically
    ) {
        for (i in 0..2) {
            val isActive = activeIndex == i
            val scale by animateFloatAsState(
                targetValue = if (isActive) 1.35f else 0.85f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                ),
                label = "arrowScale"
            )
            val alpha by animateFloatAsState(
                targetValue = if (isActive) 1f else 0.35f,
                animationSpec = spring(
                    dampingRatio = DampingRatioNoBouncy
                ),
                label = "arrowAlpha"
            )

            Image(
                painter = painterResource(if (isLeft) R.drawable.ic_rewind else R.drawable.ic_forward),
                colorFilter = tint(MeverWhite),
                contentDescription = null,
                modifier = Modifier
                    .size(Dp28)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    }
            )
        }
    }
}

@Composable
private fun VideoCenterControlSection(
    isVideoBuffering: Boolean,
    iconPlayOrPause: Int,
    modifier: Modifier = Modifier,
    onClickRewind: () -> Unit,
    onClickPlay: () -> Unit,
    onClickForward: () -> Unit
) = Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = SpaceEvenly
) {
    var isRewindRotated by remember { mutableStateOf(false) }
    var isForwardRotated by remember { mutableStateOf(false) }
    val rotationRewind by animateFloatAsState(
        targetValue = if (isRewindRotated) -45f else 0f,
        animationSpec = spring(dampingRatio = DampingRatioNoBouncy),
        label = "rotationRewind"
    ) { isRewindRotated = false }
    val rotationForward by animateFloatAsState(
        targetValue = if (isForwardRotated) 45f else 0f,
        animationSpec = spring(dampingRatio = DampingRatioNoBouncy),
        label = "rotationForward"
    ) { isForwardRotated = false }

    Image(
        painter = painterResource(R.drawable.ic_rewind),
        colorFilter = tint(color = MeverWhite),
        contentDescription = "Rewind",
        modifier = Modifier
            .rotate(rotationRewind)
            .size(Dp48)
            .clip(CircleShape)
            .clickable {
                onClickRewind()
                isRewindRotated = true
            }
    )
    if (isVideoBuffering) CircularProgressIndicator(
        modifier = Modifier.size(Dp48),
        color = MeverWhite
    ) else Image(
        painter = painterResource(iconPlayOrPause),
        colorFilter = tint(color = MeverWhite),
        contentDescription = "Play/Pause",
        modifier = Modifier
            .size(Dp48)
            .clip(CircleShape)
            .clickable { onClickPlay() }
    )
    Image(
        painter = painterResource(R.drawable.ic_forward),
        colorFilter = tint(color = MeverWhite),
        contentDescription = "Forward",
        modifier = Modifier
            .rotate(rotationForward)
            .size(Dp48)
            .clip(CircleShape)
            .clickable {
                onClickForward()
                isForwardRotated = true
            }
    )
}

@Composable
private fun VideoBottomControlSection(
    videoTimer: Long,
    totalDuration: Long,
    isFullScreen: Boolean,
    isPreview: Boolean,
    bufferProgress: Float,
    modifier: Modifier = Modifier,
    onChangeSeekbar: (Float) -> Unit,
    onClickFullScreen: () -> Unit
) {
    var sliderPosition by remember { mutableFloatStateOf(0f) }
    var isSeeking by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    val safeDuration = totalDuration.toFloat().coerceAtLeast(1f)
    val sliderState = remember(safeDuration) {
        SliderState(
            value = sliderPosition.coerceIn(0f, safeDuration),
            trackRange = 0f..safeDuration
        )
    }

    LaunchedEffect(videoTimer, totalDuration) {
        if (!isSeeking) {
            sliderPosition = videoTimer.toFloat()
            sliderState.value = sliderPosition.coerceIn(0f, safeDuration)
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = spacedBy(Dp10)
    ) {
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp0) {
            Slider(
                state = sliderState,
                modifier = Modifier.fillMaxWidth(),
                interactionSource = interactionSource,
                onValueChange = { newValue ->
                    isSeeking = true
                    sliderPosition = newValue
                },
                onValueChangeFinished = {
                    onChangeSeekbar(sliderPosition)
                    isSeeking = false
                },
                track = { state ->
                    val bufferFraction = if (totalDuration > 0) {
                        (bufferProgress / totalDuration.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(bufferFraction)
                            .height(Dp6)
                            .background(color = MeverWhite.copy(alpha = 0.7f), shape = CircleShape)
                    )
                    Track(
                        modifier = Modifier.height(Dp6),
                        sliderState = state,
                        drawStopIndicator = null,
                        thumbTrackGapSize = Dp0,
                        trackInsideCornerSize = Dp0,
                        colors = colors(
                            activeTrackColor = colors.alwaysPurple,
                            inactiveTrackColor = MeverWhite.copy(alpha = 0.3f)
                        )
                    )
                },
                thumb = {
                    Box(
                        modifier = Modifier
                            .size(Dp16)
                            .background(color = colors.alwaysPurple, shape = CircleShape)
                    )
                }
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Dp16),
            horizontalArrangement = SpaceBetween,
            verticalAlignment = CenterVertically
        ) {
            Text(
                modifier = Modifier.padding(start = Dp12),
                text = "${convertToTimeFormat(sliderPosition.toLong())} / ${
                    convertToTimeFormat(
                        totalDuration
                    )
                }",
                style = typography.body1,
                color = MeverWhite
            )
            if (isPreview.not()) Image(
                painter = painterResource(
                    if (isFullScreen) R.drawable.ic_fullscreen_exit else R.drawable.ic_fullscreen
                ),
                colorFilter = tint(color = MeverWhite),
                contentDescription = "Fullscreen",
                modifier = Modifier
                    .size(Dp32)
                    .padding(end = Dp6)
                    .onCustomClick { onClickFullScreen() }
            )
        }
    }
}

private fun Activity.updatePipParams(
    autoEnter: Boolean? = null,
    sourceRect: Rect? = null
) {
    val builder = PictureInPictureParams.Builder()
    sourceRect?.let { builder.setSourceRectHint(it) }
    if (SDK_INT >= S) autoEnter?.let { builder.setAutoEnterEnabled(it) }
    setPictureInPictureParams(builder.build())
}

private fun MediaItem.Builder.setClipping(isPreview: Boolean) = if (isPreview) {
    setClippingConfiguration(
        ClippingConfiguration.Builder()
            .setStartPositionMs(0)
            .setEndPositionMs(10000L)
            .setRelativeToLiveWindow(true)
            .build()
    )
} else this

private fun isProbablyEmulator(): Boolean {
    val f = FINGERPRINT.lowercase()
    val m = MODEL.lowercase()
    val p = PRODUCT.lowercase()
    val b = BRAND.lowercase()
    return ("generic" in f || "unknown" in f
            || "google_sdk" in p || "emulator" in p || "sdk" in p
            || "genymotion" in b || "goldfish" in f || "ranchu" in f
            || m.contains("emulator"))
}

@UnstableApi
private fun renderersFactory(context: Context) = DefaultRenderersFactory(context)
    .setEnableDecoderFallback(true)
    .setMediaCodecSelector { mimeType, secure, tunneled ->
        val all = DEFAULT.getDecoderInfos(mimeType, secure, tunneled)
        if (isProbablyEmulator()) {
            all.filter { info ->
                val n = info.name.lowercase()
                (n.startsWith("c2.android.") || n.startsWith("omx.google.")) && !n.contains("goldfish")
            }
        } else {
            all
        }
    }