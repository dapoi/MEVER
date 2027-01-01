package com.dapascript.mever.feature.quicktool.screen

import android.Manifest.permission.CAMERA
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.graphics.Bitmap
import android.graphics.Color.RED
import android.graphics.Matrix
import android.graphics.Shader
import android.graphics.SweepGradient
import android.net.Uri
import android.widget.Toast
import android.widget.Toast.LENGTH_SHORT
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Blue
import androidx.compose.ui.graphics.Color.Companion.Cyan
import androidx.compose.ui.graphics.Color.Companion.Green
import androidx.compose.ui.graphics.Color.Companion.Magenta
import androidx.compose.ui.graphics.Color.Companion.Red
import androidx.compose.ui.graphics.Color.Companion.Yellow
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap.Companion.Round
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider.getUriForFile
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.base.BaseScreen
import com.dapascript.mever.core.common.ui.attr.MeverButtonAttr.MeverButtonType.Filled
import com.dapascript.mever.core.common.ui.attr.MeverButtonAttr.MeverButtonType.Outlined
import com.dapascript.mever.core.common.ui.attr.MeverTopBarAttr.TopBarArgs
import com.dapascript.mever.core.common.ui.component.MeverButton
import com.dapascript.mever.core.common.ui.component.MeverDeclinedPermissionDialog
import com.dapascript.mever.core.common.ui.component.MeverDialog
import com.dapascript.mever.core.common.ui.component.MeverImage
import com.dapascript.mever.core.common.ui.component.MeverPermissionHandler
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
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp22
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp28
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp3
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp32
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp4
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
import com.dapascript.mever.core.common.ui.theme.MeverTransparent
import com.dapascript.mever.core.common.ui.theme.MeverWhite
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp32
import com.dapascript.mever.core.common.util.DeviceType.PHONE
import com.dapascript.mever.core.common.util.FadeSide.Bottom
import com.dapascript.mever.core.common.util.LocalActivity
import com.dapascript.mever.core.common.util.LocalDeviceType
import com.dapascript.mever.core.common.util.copyToClipboard
import com.dapascript.mever.core.common.util.fadingEdge
import com.dapascript.mever.core.common.util.getCameraPermission
import com.dapascript.mever.core.common.util.getStoragePermission
import com.dapascript.mever.core.common.util.navigateToAppSettings
import com.dapascript.mever.core.common.util.navigateToSystemGallery
import com.dapascript.mever.core.common.util.onClickWithAds
import com.dapascript.mever.core.common.util.onCustomClick
import com.dapascript.mever.core.common.util.state.UiState.StateLoading
import com.dapascript.mever.core.common.util.state.UiState.StateSuccess
import com.dapascript.mever.core.common.util.state.collectAsStateValue
import com.dapascript.mever.core.common.util.storage.StorageUtil.getDownloadFolder
import com.dapascript.mever.core.common.util.syncFileToGallery
import com.dapascript.mever.core.navigation.helper.Navigator
import com.dapascript.mever.core.navigation.route.CollectionScreenRoute.CollectionContentDetailRoute
import com.dapascript.mever.core.navigation.route.CollectionScreenRoute.CollectionContentDetailRoute.Content
import com.dapascript.mever.core.navigation.route.CollectionScreenRoute.CollectionLandingRoute
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolAiBackgroundRemovalRoute
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiBackgroundRemovalAttr.BgRemovalType
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiBackgroundRemovalAttr.BgRemovalType.CustomColor
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiBackgroundRemovalAttr.BgRemovalType.CustomImage
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiBackgroundRemovalAttr.BgRemovalType.QuickColor
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiBackgroundRemovalAttr.BgRemovalType.TransparentImage
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiBackgroundRemovalAttr.QUICK_BACKGROUND_COLORS
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiBackgroundRemovalAttr.SaveResult.ImageLocation.GALLERY
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiBackgroundRemovalAttr.SaveResult.ImageLocation.IN_APP
import com.dapascript.mever.feature.quicktool.viewmodel.QuickToolAiBackgroundRemovalViewModel
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.withContext
import java.io.File
import androidx.compose.foundation.layout.Arrangement.Center as ArrangementCenter

@Composable
internal fun QuickToolAiBackgroundRemovalScreen(
    navigator: Navigator,
    viewModel: QuickToolAiBackgroundRemovalViewModel = hiltViewModel()
) = with(viewModel) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val deviceType = LocalDeviceType.current
    val resources = LocalResources.current
    val backgroundRemovalState = backgroundRemovalState.collectAsStateValue()
    val saveImageState = saveImageState.collectAsStateValue()
    val selectedBackground = selectedBackground.collectAsStateValue()
    val getButtonClickCount = getButtonClickCount.collectAsStateValue()
    val adsThreshold = adsThreshold.collectAsStateValue()
    val isProActive = isProActive.collectAsStateValue()
    val downloadLocation = downloadLocation.collectAsStateValue()

    var permissionsToRequest by remember { mutableStateOf<List<String>>(emptyList()) }
    val isLoading = saveImageState is StateLoading
    var isSaved by rememberSaveable { mutableStateOf(false) }
    var imageUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var cameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var resultBitmap by remember {
        mutableStateOf((backgroundRemovalState as? StateSuccess)?.data)
    }
    var errorMessage by rememberSaveable { mutableStateOf("") }
    var isProcessing by rememberSaveable { mutableStateOf(false) }
    var showSourceDialog by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    var hue by rememberSaveable { mutableFloatStateOf(0f) }
    var saturation by rememberSaveable { mutableFloatStateOf(1f) }
    var value by rememberSaveable { mutableFloatStateOf(1f) }
    val color = remember(hue, saturation, value) { Color.hsv(hue, saturation, value) }

    val listState = rememberLazyListState()
    val showBottomFade by remember { derivedStateOf { listState.canScrollForward } }
    val isCollapsed by remember {
        derivedStateOf {
            (listState.firstVisibleItemIndex > 0) || (listState.firstVisibleItemScrollOffset > 40)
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

    val interstitialAd = rememberInterstitialAd(isProActive = isProActive) {
        resultBitmap?.let { saveImage(bitmap = it) }
    }

    val imagePicker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            imageUri = uri
            resultBitmap = null
            errorMessage = ""
            isSaved = false
            reset()
        }
    }
    val backgroundPicker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            loadBackgroundBitmap(uri)
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(TakePicture()) { success ->
        if (success) {
            imageUri = cameraUri
            resultBitmap = null
            errorMessage = ""
            isSaved = false
            reset()
        }
    }
    val launchCamera = {
        val imageDir = File(context.cacheDir, "images")
        if (imageDir.exists().not()) imageDir.mkdirs()
        val tempFile = File.createTempFile("camera_image", ".jpg", imageDir)
        val uri = getUriForFile(context, "${context.packageName}.fileprovider", tempFile)
        cameraUri = uri
        cameraLauncher.launch(uri)
    }

    val onPickImage = {
        if (isProcessing.not() && isLoading.not()) {
            showSourceDialog = true
        }
    }
    val onPickFromGallery = {
        if (isProcessing.not() && isLoading.not()) {
            imagePicker.launch(PickVisualMediaRequest(ImageOnly))
        }
    }
    val onPickFromCamera = {
        if (isProcessing.not() && isLoading.not()) {
            if (getCameraPermission().all { context.checkSelfPermission(it) == PERMISSION_GRANTED }) {
                launchCamera()
            } else {
                permissionsToRequest = getCameraPermission()
            }
        }
    }
    val onPickBackground = {
        backgroundPicker.launch(PickVisualMediaRequest(ImageOnly))
    }
    val onPreviewImage = {
        resultBitmap?.let { bitmap ->
            saveToCache(bitmap) { path ->
                path?.let {
                    navigator.navigate(
                        CollectionContentDetailRoute(
                            contents = listOf(
                                Content(
                                    id = 0,
                                    isVideo = false,
                                    fileName = "",
                                    media = path,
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
        }
        Unit
    }
    val onRemoveBackground = {
        imageUri?.let { removeBackground(imageUri = it) }
        Unit
    }
    val triggerSaveImage = {
        onClickWithAds(
            buttonClickCount = getButtonClickCount,
            adsThreshold = adsThreshold,
            onIncrementClickCount = { incrementClickCount() },
            onShowAds = { interstitialAd.showAd() },
            onClickAction = {
                resultBitmap?.let { saveImage(bitmap = it) }
            }
        )
    }
    val onSaveImage = {
        if (isLoading.not() && isProcessing.not()) {
            val storagePermissions = getStoragePermission()
            if (storagePermissions.all { context.checkSelfPermission(it) == PERMISSION_GRANTED }) {
                triggerSaveImage()
            } else {
                permissionsToRequest = storagePermissions
            }
        }
    }
    val onOpenGallery = {
        navigateToSystemGallery(context)
    }
    val onClearImage = {
        imageUri = null
        resultBitmap = null
        errorMessage = ""
        isSaved = false
        reset()
    }

    MeverDialog(
        showDialog = showSourceDialog,
        title = stringResource(R.string.choose_source),
        description = stringResource(R.string.choose_source_desc),
        image = null,
        primaryActionLabel = stringResource(R.string.camera),
        secondaryActionLabel = stringResource(R.string.gallery),
        onDismiss = { showSourceDialog = false },
        onClickPrimaryAction = {
            showSourceDialog = false
            onPickFromCamera()
        },
        onClickSecondaryAction = {
            showSourceDialog = false
            onPickFromGallery()
        }
    )

    if (permissionsToRequest.isNotEmpty()) {
        MeverPermissionHandler(
            permissions = permissionsToRequest,
            onGranted = {
                val current = permissionsToRequest
                permissionsToRequest = emptyList()
                when (current) {
                    getCameraPermission() -> launchCamera()
                    getStoragePermission() -> triggerSaveImage()
                }
            },
            onDenied = { isPermanentlyDeclined, retry ->
                val current = permissionsToRequest
                val cameraDenied = context.checkSelfPermission(CAMERA) != PERMISSION_GRANTED
                        && current.contains(CAMERA)

                MeverDeclinedPermissionDialog(
                    isPermissionsDeclined = isPermanentlyDeclined,
                    description = stringResource(
                        if (cameraDenied) R.string.permission_request_camera
                        else R.string.permission_request_media
                    ),
                    onGoToSetting = {
                        permissionsToRequest = emptyList()
                        navigateToAppSettings(activity)
                    },
                    onRetry = { retry() },
                    onDismiss = { permissionsToRequest = emptyList() }
                )
            }
        )
    }

    LaunchedEffect(backgroundRemovalState) {
        backgroundRemovalState.handleUiState(
            onLoading = { isProcessing = true },
            onSuccess = { bitmap ->
                resultBitmap = bitmap
                errorMessage = ""
                isProcessing = false
            },
            onFailed = { message ->
                errorMessage = message.orEmpty()
                isProcessing = false
            }
        )
    }

    LaunchedEffect(saveImageState) {
        saveImageState.handleUiState(
            onSuccess = { result ->
                val location = result.location
                val fileName = result.fileName

                when (location) {
                    IN_APP -> {
                        isSaved = true
                        navigator.navigate(
                            route = CollectionLandingRoute,
                            popUpTo = QuickToolAiBackgroundRemovalRoute,
                            isInclusive = true
                        )
                    }

                    GALLERY -> isSaved = true
                }

                withContext(IO) {
                    syncFileToGallery(context, File(getDownloadFolder(downloadLocation), fileName))
                }
            },
            onFailed = { message ->
                Toast.makeText(
                    context,
                    message ?: resources.getString(R.string.failed_save_image),
                    LENGTH_SHORT
                ).show()
            }
        )
    }

    ColorPickerDialog(
        showDialog = showColorPicker,
        color = color,
        hue = hue,
        saturation = saturation,
        value = value,
        onHueChange = { hue = it },
        onSaturationChange = { saturation = it },
        onValueChange = { value = it },
        onCopyHex = { hex ->
            copyToClipboard(context, hex)
            Toast.makeText(context, resources.getString(R.string.copied), LENGTH_SHORT).show()
        },
        onDismiss = { showColorPicker = false },
        onApply = {
            selectBackground(CustomColor(color.toArgb()))
            showColorPicker = false
        }
    )

    BaseScreen(
        lockOrientation = deviceType == PHONE,
        topBarArgs = TopBarArgs(
            title = if (isCollapsed) stringResource(R.string.remove_bg) else ""
        ),
        onBackHandler = { navigator.navigateBack() }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isPhone = deviceType == PHONE
            val isWideTablet = isWideTablet(deviceType)
            val horizontalPadding = if (isPhone) Dp24 else Dp32
            val contentMaxWidth = if (isWideTablet) Dp1160 else Dp720

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = Dp64)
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
                            contentPadding = PaddingValues(bottom = if (imageUri != null) Dp120 else Dp24)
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
                                        text = stringResource(R.string.remove_bg),
                                        style = typography.h2.copy(fontSize = Sp32),
                                        color = colors.blackWhite
                                    )
                                    Text(
                                        text = stringResource(R.string.remove_bg_desc),
                                        style = typography.body2,
                                        color = colors.grayMutedGray
                                    )
                                }
                            }
                            item(key = "bg_removal_content", contentType = "bg_removal_content") {
                                if (isWideTablet) {
                                    TabletBgRemovalLayout(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = horizontalPadding),
                                        imageUri = imageUri,
                                        resultBitmap = resultBitmap,
                                        selectedBackground = selectedBackground,
                                        isProcessing = isProcessing,
                                        isLoading = isLoading,
                                        isSaved = isSaved,
                                        errorMessage = errorMessage,
                                        onPickImage = onPickImage,
                                        onPickBackground = onPickBackground,
                                        onSelectBackground = { selectBackground(it) },
                                        onOpenColorPicker = { showColorPicker = true },
                                        onPreviewImage = onPreviewImage,
                                        onRemoveBackground = onRemoveBackground,
                                        onSaveImage = onSaveImage,
                                        onOpenGallery = {
                                            onOpenGallery()
                                            onClearImage()
                                        },
                                        onClearImage = onClearImage
                                    )
                                } else {
                                    PhoneBgRemovalLayout(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = horizontalPadding),
                                        imageUri = imageUri,
                                        resultBitmap = resultBitmap,
                                        selectedBackground = selectedBackground,
                                        isProcessing = isProcessing,
                                        isLoading = isLoading,
                                        isSaved = isSaved,
                                        errorMessage = errorMessage,
                                        onPickImage = onPickImage,
                                        onPickBackground = onPickBackground,
                                        onSelectBackground = { selectBackground(it) },
                                        onOpenColorPicker = { showColorPicker = true },
                                        onPreviewImage = onPreviewImage
                                    )
                                }
                            }
                        }
                    }
                }

                if (isWideTablet.not()) {
                    BgRemovalBottomDock(
                        isProcessing = isProcessing,
                        isLoading = isLoading,
                        isSaved = isSaved,
                        imageUri = imageUri,
                        resultBitmap = resultBitmap,
                        showDivider = showBottomFade,
                        isTablet = isPhone.not(),
                        onPickImage = onPickImage,
                        onRemoveBackground = onRemoveBackground,
                        onSaveImage = onSaveImage,
                        onOpenGallery = {
                            onOpenGallery()
                            onClearImage()
                        },
                        onClearImage = onClearImage
                    )
                }
            }
        }
    }
}

@Composable
private fun BgRemovalBottomDock(
    isProcessing: Boolean,
    isLoading: Boolean,
    isSaved: Boolean,
    imageUri: Uri?,
    resultBitmap: Bitmap?,
    showDivider: Boolean,
    isTablet: Boolean = false,
    onPickImage: () -> Unit,
    onRemoveBackground: () -> Unit,
    onSaveImage: () -> Unit,
    onOpenGallery: () -> Unit,
    onClearImage: () -> Unit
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
            ActionButtons(
                modifier = Modifier.fillMaxWidth(),
                isProcessing = isProcessing,
                isLoading = isLoading,
                isSaved = isSaved,
                imageUri = imageUri,
                resultBitmap = resultBitmap,
                onPickImage = onPickImage,
                onRemoveBackground = onRemoveBackground,
                onSaveImage = onSaveImage,
                onOpenGallery = onOpenGallery,
                onClearImage = onClearImage
            )
        }
    }
}

@Composable
private fun PhoneBgRemovalLayout(
    imageUri: Uri?,
    resultBitmap: Bitmap?,
    selectedBackground: BgRemovalType,
    isProcessing: Boolean,
    isLoading: Boolean,
    isSaved: Boolean,
    errorMessage: String,
    onPickImage: () -> Unit,
    onPickBackground: () -> Unit,
    onSelectBackground: (BgRemovalType) -> Unit,
    onOpenColorPicker: () -> Unit,
    onPreviewImage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = spacedBy(Dp18)
    ) {
        ImageStageCard(
            modifier = Modifier.fillMaxWidth(),
            isProcessing = isProcessing,
            isLoading = isLoading,
            imageUri = imageUri,
            resultBitmap = resultBitmap,
            selectedBackground = selectedBackground,
            onPickImage = onPickImage,
            onPreviewImage = onPreviewImage
        )

        AnimatedVisibility(
            visible = resultBitmap != null && isSaved.not(),
            enter = fadeIn(tween(durationMillis = 220, easing = FastOutSlowInEasing)) +
                    expandVertically(tween(durationMillis = 220, easing = FastOutSlowInEasing)),
            exit = fadeOut(tween(durationMillis = 180, easing = FastOutSlowInEasing)) +
                    shrinkVertically(tween(durationMillis = 180, easing = FastOutSlowInEasing))
        ) {
            BackgroundSelectionCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (isLoading) 0.55f else 1f),
                selectedBackground = selectedBackground,
                onPickBackground = { if (isLoading.not()) onPickBackground() },
                onSelectBackground = { if (isLoading.not()) onSelectBackground(it) },
                onOpenColorPicker = { if (isLoading.not()) onOpenColorPicker() }
            )
        }

        StatusSection(
            isProcessing = isProcessing,
            errorMessage = errorMessage,
            imageUri = imageUri,
            resultBitmap = resultBitmap
        )
    }
}

@Composable
private fun TabletBgRemovalLayout(
    imageUri: Uri?,
    resultBitmap: Bitmap?,
    selectedBackground: BgRemovalType,
    isProcessing: Boolean,
    isLoading: Boolean,
    isSaved: Boolean,
    errorMessage: String,
    onPickImage: () -> Unit,
    onPickBackground: () -> Unit,
    onSelectBackground: (BgRemovalType) -> Unit,
    onOpenColorPicker: () -> Unit,
    onPreviewImage: () -> Unit,
    onRemoveBackground: () -> Unit,
    onSaveImage: () -> Unit,
    onOpenGallery: () -> Unit,
    onClearImage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.navigationBarsPadding(),
        horizontalArrangement = spacedBy(Dp24),
        verticalAlignment = CenterVertically
    ) {
        ImageStageCard(
            modifier = Modifier.weight(1.1f),
            isProcessing = isProcessing,
            isLoading = isLoading,
            imageUri = imageUri,
            resultBitmap = resultBitmap,
            selectedBackground = selectedBackground,
            onPickImage = onPickImage,
            onPreviewImage = onPreviewImage
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = spacedBy(Dp18)
        ) {
            AnimatedVisibility(
                visible = resultBitmap != null && isSaved.not(),
                enter = fadeIn(tween(durationMillis = 220, easing = FastOutSlowInEasing)) +
                        expandVertically(tween(durationMillis = 220, easing = FastOutSlowInEasing)),
                exit = fadeOut(tween(durationMillis = 180, easing = FastOutSlowInEasing)) +
                        shrinkVertically(tween(durationMillis = 180, easing = FastOutSlowInEasing))
            ) {
                BackgroundSelectionCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (isLoading) 0.55f else 1f),
                    selectedBackground = selectedBackground,
                    onPickBackground = { if (isLoading.not()) onPickBackground() },
                    onSelectBackground = { if (isLoading.not()) onSelectBackground(it) },
                    onOpenColorPicker = { if (isLoading.not()) onOpenColorPicker() }
                )
            }
            StatusSection(
                isProcessing = isProcessing,
                errorMessage = errorMessage,
                imageUri = imageUri,
                resultBitmap = resultBitmap
            )
            ActionButtons(
                modifier = Modifier.fillMaxWidth(),
                isProcessing = isProcessing,
                isLoading = isLoading,
                isSaved = isSaved,
                imageUri = imageUri,
                resultBitmap = resultBitmap,
                onPickImage = onPickImage,
                onRemoveBackground = onRemoveBackground,
                onSaveImage = onSaveImage,
                onOpenGallery = onOpenGallery,
                onClearImage = onClearImage
            )
        }
    }
}

@Composable
private fun ImageStageCard(
    isProcessing: Boolean,
    isLoading: Boolean,
    imageUri: Uri?,
    resultBitmap: Bitmap?,
    selectedBackground: BgRemovalType,
    onPickImage: () -> Unit,
    onPreviewImage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBusy = isProcessing || isLoading
    val accent = colors.alwaysPurple

    if (imageUri == null) {
        val cornerRadius = Dp24
        val cardShape = RoundedCornerShape(cornerRadius)
        val dropzoneAccent = colors.purpleSoftPurple
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            if (isDarkMode) colors.lightPurpleDarkPurple else colors.lightSoftPurpleDark,
                            if (isDarkMode) colors.whiteDarkGray else dropzoneAccent.copy(alpha = 0.08f)
                        )
                    )
                )
                .onCustomClick(enabled = isBusy.not()) { onPickImage() },
            contentAlignment = Center
        ) {
            DashedBorderOverlay(
                modifier = Modifier.matchParentSize(),
                cornerRadius = cornerRadius,
                color = dropzoneAccent.copy(alpha = if (isDarkMode) 0.42f else 0.3f),
                strokeWidth = Dp1 + Dp1 / 2
            )
            EmptyPickerContent()
        }
        return
    }

    val containerShape = RoundedCornerShape(Dp20)
    var showOriginal by remember(imageUri, resultBitmap) { mutableStateOf(false) }
    val showCutout = resultBitmap != null && showOriginal.not()
    val cutoutAlpha by animateFloatAsState(
        targetValue = if (showCutout) 1f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "cutout_compare_alpha"
    )
    val resultImageBitmap = remember(resultBitmap) {
        resultBitmap?.takeIf { it.isRecycled.not() }?.asImageBitmap()
    }
    val checkerboardTileColor =
        if (isDarkMode) MeverWhite.copy(alpha = 0.08f) else Color.Gray.copy(alpha = 0.13f)
    val stageBgColor = when {
        selectedBackground is QuickColor -> Color(selectedBackground.color)
        selectedBackground is CustomColor -> Color(selectedBackground.color)
        isDarkMode -> colors.whiteDark
        else -> colors.whiteDarkGray
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(colors.whiteDarkGray)
            .border(
                width = Dp1,
                color = colors.blackWhite.copy(alpha = if (isDarkMode) 0.10f else 0.09f),
                shape = containerShape
            )
    ) {
        // Clean, unobstructed image preview area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clipToBounds()
                .background(stageBgColor)
                .drawBehind {
                    if (resultImageBitmap != null && selectedBackground is TransparentImage) {
                        val sizePx = 16.dp.toPx()
                        val columns = (size.width / sizePx).toInt() + 1
                        val rows = (size.height / sizePx).toInt() + 1
                        for (i in 0 until columns) {
                            for (j in 0 until rows) {
                                if ((i + j) % 2 == 0) {
                                    drawRect(
                                        color = checkerboardTileColor,
                                        topLeft = Offset(i * sizePx, j * sizePx),
                                        size = Size(sizePx, sizePx)
                                    )
                                }
                            }
                        }
                    }
                }
                .onCustomClick(enabled = isBusy.not() && resultBitmap != null) {
                    onPreviewImage()
                },
            contentAlignment = Center
        ) {
            if (resultImageBitmap != null && selectedBackground is CustomImage) {
                MeverImage(
                    source = selectedBackground.uri,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (cutoutAlpha < 1f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = 1f - cutoutAlpha }
                        .background(MeverBlack)
                ) {
                    MeverImage(
                        source = imageUri,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .blur(radius = Dp10, edgeTreatment = BlurredEdgeTreatment.Rectangle)
                            .alpha(0.55f)
                    )
                    MeverImage(
                        source = imageUri,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            if (resultImageBitmap != null) {
                Image(
                    bitmap = resultImageBitmap,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = if (showCutout) 1f else cutoutAlpha },
                    contentScale = ContentScale.Fit
                )
            }

            if (isProcessing) {
                ProcessingOverlay(modifier = Modifier.matchParentSize())
            }
        }

        // Structured footer bar below the preview (matching MediaOptimizer & VideoToAudio)
        if (isProcessing.not()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (isLoading) 0.55f else 1f)
                    .padding(horizontal = Dp16, vertical = Dp12),
                horizontalArrangement = SpaceBetween,
                verticalAlignment = CenterVertically
            ) {
                if (resultBitmap != null) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (showOriginal) accent else colors.lightPurpleDarkPurple
                            )
                            .border(
                                width = Dp1,
                                color = if (showOriginal) accent
                                else colors.purpleSoftPurple.copy(alpha = if (isDarkMode) 0.34f else 0.22f),
                                shape = CircleShape
                            )
                            .onCustomClick(enabled = isLoading.not()) { showOriginal = showOriginal.not() }
                            .padding(horizontal = Dp12, vertical = Dp6),
                        verticalAlignment = CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.original_label),
                            style = typography.labelBold2,
                            color = if (showOriginal) colors.alwaysWhiteBlack else colors.purpleSoftPurple
                        )
                    }
                } else {
                    Text(
                        text = stringResource(R.string.original_label),
                        style = typography.bodyBold2,
                        color = colors.blackWhite
                    )
                }

                Row(
                    horizontalArrangement = spacedBy(Dp8),
                    verticalAlignment = CenterVertically
                ) {
                    if (resultBitmap != null) {
                        Box(
                            modifier = Modifier
                                .size(Dp32)
                                .clip(CircleShape)
                                .background(colors.lightPurpleDarkPurple)
                                .border(
                                    width = Dp1,
                                    color = colors.purpleSoftPurple.copy(alpha = if (isDarkMode) 0.34f else 0.22f),
                                    shape = CircleShape
                                )
                                .onCustomClick(enabled = isLoading.not()) { onPreviewImage() },
                            contentAlignment = Center
                        ) {
                            Icon(
                                modifier = Modifier.size(Dp16),
                                imageVector = ImageVector.vectorResource(R.drawable.ic_fullscreen),
                                tint = colors.purpleSoftPurple,
                                contentDescription = stringResource(R.string.preview)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.lightPurpleDarkPurple)
                            .border(
                                width = Dp1,
                                color = colors.purpleSoftPurple.copy(alpha = if (isDarkMode) 0.34f else 0.22f),
                                shape = CircleShape
                            )
                            .onCustomClick(enabled = isLoading.not()) { onPickImage() }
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
private fun EmptyPickerContent() {
    val accentColor = colors.alwaysPurple
    val outerHalo = accentColor.copy(alpha = if (isDarkMode) 0.14f else 0.08f)
    val innerHalo = accentColor.copy(alpha = if (isDarkMode) 0.24f else 0.14f)
    val infiniteTransition = rememberInfiniteTransition(label = "bg_empty_pulse")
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
                    painter = painterResource(R.drawable.ic_remove_bg),
                    tint = colors.alwaysWhiteBlack,
                    contentDescription = null
                )
            }
        }
        Spacer(modifier = Modifier.height(Dp16))
        Text(
            text = stringResource(R.string.pick_portrait),
            style = typography.h4,
            color = colors.blackWhite,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(Dp6))
        Text(
            text = stringResource(R.string.supported_format),
            style = typography.body3,
            color = colors.grayMutedGray,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(Dp16))
        Row(
            horizontalArrangement = spacedBy(Dp8),
            verticalAlignment = CenterVertically
        ) {
            listOf("PNG", "JPG", "WEBP").forEach { format ->
                Surface(
                    shape = CircleShape,
                    color = if (isDarkMode) colors.whiteDark.copy(alpha = 0.65f) else colors.whiteDarkGray,
                    border = BorderStroke(
                        Dp1,
                        colors.blackWhite.copy(alpha = if (isDarkMode) 0.14f else 0.09f)
                    )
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
private fun ProcessingOverlay(modifier: Modifier = Modifier) {
    val accentColor = colors.alwaysPurple
    val trailStrong = accentColor.copy(alpha = 0.28f)
    val trailSoft = accentColor.copy(alpha = 0.05f)
    val beamLineColor = MeverWhite.copy(alpha = 0.9f)
    val infiniteTransition = rememberInfiniteTransition(label = "ai_scan_beam")
    val scanProgress = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_y"
    )

    Box(
        modifier = modifier
            .background(MeverBlack.copy(alpha = 0.56f))
            .drawBehind {
                val beamY = size.height * scanProgress.value
                val trailHeight = size.height * 0.22f
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            trailStrong,
                            trailSoft,
                            Color.Transparent
                        ),
                        startY = (beamY - trailHeight).coerceAtLeast(0f),
                        endY = (beamY + trailHeight).coerceAtMost(size.height)
                    )
                )
                drawLine(
                    color = beamLineColor,
                    start = Offset(0f, beamY),
                    end = Offset(size.width, beamY),
                    strokeWidth = 2.dp.toPx()
                )
            },
        contentAlignment = Center
    ) {
        Surface(
            shape = CircleShape,
            color = MeverBlack.copy(alpha = 0.84f),
            border = BorderStroke(
                Dp1,
                MeverWhite.copy(alpha = 0.16f)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = Dp20, vertical = Dp12),
                horizontalArrangement = spacedBy(Dp12),
                verticalAlignment = CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(Dp18),
                    color = accentColor,
                    trackColor = MeverWhite.copy(alpha = 0.2f),
                    strokeWidth = Dp2,
                    strokeCap = Round
                )
                Text(
                    text = stringResource(R.string.processing_ai),
                    style = typography.bodyBold3,
                    color = MeverWhite
                )
            }
        }
    }
}

@Composable
private fun BackgroundSelectionCard(
    selectedBackground: BgRemovalType,
    onSelectBackground: (BgRemovalType) -> Unit,
    onPickBackground: () -> Unit,
    onOpenColorPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeHex = when (selectedBackground) {
        is CustomColor -> String.format("#%06X", 0xFFFFFF and selectedBackground.color)
        is QuickColor -> String.format("#%06X", 0xFFFFFF and selectedBackground.color)
        else -> null
    }

    val swatchCheckerboardTile =
        if (isDarkMode) MeverWhite.copy(alpha = 0.16f) else Color.Gray.copy(alpha = 0.3f)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Dp24))
            .background(colors.whiteDarkGray)
            .border(
                width = Dp1,
                color = colors.blackWhite.copy(alpha = if (isDarkMode) 0.10f else 0.08f),
                shape = RoundedCornerShape(Dp24)
            )
            .padding(vertical = Dp16),
        verticalArrangement = spacedBy(Dp14)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dp18),
            horizontalArrangement = SpaceBetween,
            verticalAlignment = CenterVertically
        ) {
            Text(
                text = stringResource(R.string.change_bg),
                style = typography.bodyBold2,
                color = colors.blackWhite
            )
            if (activeHex != null) {
                Surface(
                    shape = RoundedCornerShape(Dp8),
                    color = colors.lightSoftPurpleDarkPurple
                ) {
                    Text(
                        modifier = Modifier.padding(horizontal = Dp8, vertical = Dp4),
                        text = activeHex,
                        style = typography.labelBold3.copy(fontFamily = FontFamily.Monospace),
                        color = colors.purpleSoftPurple
                    )
                }
            }
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = spacedBy(Dp10),
            verticalAlignment = CenterVertically,
            contentPadding = PaddingValues(horizontal = Dp18)
        ) {
            item {
                BackgroundOption(
                    isSelected = selectedBackground is TransparentImage,
                    onClick = { onSelectBackground(TransparentImage) }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(if (isDarkMode) colors.whiteDark else MeverTransparent)
                            .drawBehind {
                                val sizePx = 6.dp.toPx()
                                val columns = (size.width / sizePx).toInt() + 1
                                val rows = (size.height / sizePx).toInt() + 1
                                for (i in 0 until columns) {
                                    for (j in 0 until rows) {
                                        if ((i + j) % 2 == 0) {
                                            drawRect(
                                                color = swatchCheckerboardTile,
                                                topLeft = Offset(i * sizePx, j * sizePx),
                                                size = Size(sizePx, sizePx)
                                            )
                                        }
                                    }
                                }
                            },
                        contentAlignment = Center
                    ) {
                        Icon(
                            modifier = Modifier.size(Dp20),
                            imageVector = ImageVector.vectorResource(R.drawable.ic_clear),
                            contentDescription = null,
                            tint = colors.blackWhite
                        )
                    }
                }
            }
            item {
                BackgroundOption(
                    isSelected = selectedBackground is CustomImage,
                    onClick = onPickBackground
                ) {
                    if (selectedBackground is CustomImage) {
                        MeverImage(
                            modifier = Modifier.fillMaxSize(),
                            source = selectedBackground.uri
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(colors.lightSoftPurpleDarkPurple),
                            contentAlignment = Center
                        ) {
                            Image(
                                modifier = Modifier.size(Dp24),
                                imageVector = ImageVector.vectorResource(R.drawable.ic_explore_image),
                                contentDescription = null
                            )
                        }
                    }
                }
            }
            item {
                val rainbowBrush = remember {
                    object : ShaderBrush() {
                        override fun createShader(size: Size): Shader {
                            val shader = SweepGradient(
                                size.width / 2,
                                size.height / 2,
                                intArrayOf(
                                    RED, Yellow.toArgb(), Green.toArgb(),
                                    Cyan.toArgb(), Blue.toArgb(), Magenta.toArgb(), RED
                                ),
                                null
                            )
                            val matrix = Matrix()
                            matrix.postRotate(0.5f, size.width / 2, size.height / 2)
                            shader.setLocalMatrix(matrix)
                            return shader
                        }
                    }
                }
                BackgroundOption(
                    isSelected = selectedBackground is CustomColor
                            || (selectedBackground is QuickColor
                            && selectedBackground.color !in QUICK_BACKGROUND_COLORS),
                    onClick = onOpenColorPicker
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(rainbowBrush),
                        contentAlignment = Center
                    ) {
                        Icon(
                            modifier = Modifier.size(Dp22),
                            imageVector = ImageVector.vectorResource(R.drawable.ic_color_picker),
                            tint = colors.alwaysWhite,
                            contentDescription = null
                        )
                    }
                }
            }
            items(
                items = QUICK_BACKGROUND_COLORS,
                key = { color -> color }
            ) { color ->
                BackgroundOption(
                    isSelected = selectedBackground is QuickColor && selectedBackground.color == color,
                    onClick = { onSelectBackground(QuickColor(color)) }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(color))
                    )
                }
            }
        }
    }
}

@Composable
private fun BackgroundOption(
    isSelected: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) colors.purpleSoftPurple else colors.blackWhite.copy(alpha = 0.14f),
        animationSpec = tween(180),
        label = "swatch_border_color"
    )
    val innerPadding by animateDpAsState(
        targetValue = if (isSelected) Dp3 else 0.dp,
        animationSpec = tween(180),
        label = "swatch_inner_padding"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) Dp2 else Dp1,
        animationSpec = tween(180),
        label = "swatch_border_width"
    )

    Box(
        modifier = Modifier
            .size(Dp52)
            .clip(RoundedCornerShape(Dp16))
            .border(
                width = borderWidth,
                color = borderColor,
                shape = RoundedCornerShape(Dp16)
            )
            .padding(innerPadding)
            .onCustomClick { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(if (isSelected) Dp12 else Dp16))
        ) {
            content()
        }
    }
}

@Composable
private fun StatusSection(
    isProcessing: Boolean,
    errorMessage: String,
    imageUri: Uri?,
    resultBitmap: Bitmap?
) {
    if (errorMessage.isNotEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Dp16))
                .background(colors.lightRedDarkRed)
                .border(
                    Dp1,
                    colors.redSoftRed.copy(alpha = if (isDarkMode) 0.35f else 0.22f),
                    RoundedCornerShape(Dp16)
                )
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
                text = errorMessage,
                style = typography.body3,
                color = colors.blackWhite
            )
        }
    } else if (imageUri == null) {
        BgRemovalIdleStepsCard()
    } else {
        val text = when {
            isProcessing -> stringResource(R.string.hint_generating)
            resultBitmap == null -> stringResource(R.string.hint_ready)
            else -> stringResource(R.string.hint_success)
        }
        val isSuccess = resultBitmap != null && isProcessing.not()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Dp16))
                .background(
                    if (isSuccess) colors.lightPurpleDarkPurple else colors.lightSoftPurpleDarkPurple
                )
                .border(
                    width = Dp1,
                    color = if (isSuccess) colors.purpleSoftPurple.copy(alpha = if (isDarkMode) 0.34f else 0.24f)
                    else colors.purpleSoftPurple.copy(alpha = if (isDarkMode) 0.24f else 0.16f),
                    shape = RoundedCornerShape(Dp16)
                )
                .padding(horizontal = Dp14, vertical = Dp12),
            horizontalArrangement = spacedBy(Dp10),
            verticalAlignment = CenterVertically
        ) {
            if (isSuccess) {
                SuccessCheckBadge(size = Dp20)
            } else {
                Box(
                    modifier = Modifier
                        .size(Dp8)
                        .clip(CircleShape)
                        .background(colors.purpleSoftPurple.copy(alpha = if (isProcessing) 1f else 0.85f))
                )
            }
            Text(
                modifier = Modifier.weight(1f),
                text = text,
                style = typography.body3,
                color = if (isSuccess) colors.blackWhite else colors.blackWhite.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
private fun BgRemovalIdleStepsCard() {
    val accent = colors.purpleSoftPurple
    val steps = listOf(
        stringResource(R.string.choose_source) to stringResource(R.string.hint_mlkit),
        stringResource(R.string.remove_bg) to stringResource(R.string.hint_generating),
        stringResource(R.string.change_bg) to stringResource(R.string.save_png)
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
                    moveTo(
                        this@drawWithCache.size.width * 0.28f,
                        this@drawWithCache.size.height * 0.52f
                    )
                    lineTo(
                        this@drawWithCache.size.width * 0.44f,
                        this@drawWithCache.size.height * 0.68f
                    )
                    lineTo(
                        this@drawWithCache.size.width * 0.74f,
                        this@drawWithCache.size.height * 0.35f
                    )
                }
                val stroke = Stroke(
                    width = this@drawWithCache.size.minDimension * 0.12f,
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
private fun ActionButtons(
    isProcessing: Boolean,
    isLoading: Boolean,
    isSaved: Boolean,
    imageUri: Uri?,
    resultBitmap: Bitmap?,
    modifier: Modifier = Modifier,
    onPickImage: () -> Unit,
    onRemoveBackground: () -> Unit,
    onSaveImage: () -> Unit,
    onOpenGallery: () -> Unit,
    onClearImage: () -> Unit
) {
    Row(
        modifier = modifier,
        horizontalArrangement = spacedBy(Dp12)
    ) {
        MeverButton(
            modifier = Modifier
                .weight(1f)
                .height(Dp52),
            title = when {
                imageUri == null -> stringResource(R.string.select_image)
                isSaved -> stringResource(R.string.view_in_gallery)
                resultBitmap != null -> stringResource(R.string.save_png)
                else -> stringResource(R.string.process_now)
            },
            buttonType = Filled(
                backgroundColor = colors.alwaysPurple,
                contentColor = colors.alwaysWhiteBlack
            ),
            isLoading = isProcessing || isLoading,
            isEnabled = isProcessing.not() && isLoading.not(),
            onClick = when {
                imageUri == null -> onPickImage
                isSaved -> onOpenGallery
                resultBitmap != null -> onSaveImage
                else -> onRemoveBackground
            }
        )
        if (imageUri != null && isLoading.not() && isProcessing.not()) {
            MeverButton(
                modifier = Modifier
                    .weight(0.38f)
                    .height(Dp52),
                title = stringResource(R.string.clear),
                buttonType = Outlined(
                    borderColor = colors.purpleSoftPurple,
                    contentColor = colors.purpleSoftPurple
                ),
                onClick = onClearImage
            )
        }
    }
}

@Composable
private fun ColorPickerDialog(
    showDialog: Boolean,
    color: Color,
    hue: Float,
    saturation: Float,
    value: Float,
    onHueChange: (Float) -> Unit,
    onSaturationChange: (Float) -> Unit,
    onValueChange: (Float) -> Unit,
    onCopyHex: (String) -> Unit,
    onDismiss: () -> Unit,
    onApply: () -> Unit
) {
    MeverDialog(
        showDialog = showDialog,
        title = stringResource(R.string.choose_color),
        description = null,
        image = null,
        primaryActionLabel = stringResource(R.string.apply),
        secondaryActionLabel = stringResource(R.string.cancel),
        onClickSecondaryAction = onDismiss,
        onClickPrimaryAction = onApply,
        content = {
            Column(
                modifier = Modifier.padding(vertical = Dp16),
                verticalArrangement = spacedBy(Dp20),
                horizontalAlignment = CenterHorizontally
            ) {
                Column(
                    horizontalAlignment = CenterHorizontally,
                    verticalArrangement = spacedBy(Dp8)
                ) {
                    val hex = String.format("#%06X", 0xFFFFFF and color.toArgb())
                    Box(
                        modifier = Modifier
                            .size(Dp64)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                Dp1,
                                colors.blackWhite.copy(alpha = if (isDarkMode) 0.18f else 0.1f),
                                CircleShape
                            )
                    )
                    Surface(
                        onClick = { onCopyHex(hex) },
                        shape = RoundedCornerShape(Dp12),
                        color = colors.blackWhite.copy(alpha = if (isDarkMode) 0.10f else 0.05f)
                    ) {
                        Text(
                            modifier = Modifier.padding(horizontal = Dp12, vertical = Dp4),
                            text = hex,
                            style = typography.bodyBold3.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Medium
                            ),
                            color = colors.blackWhite
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dp16),
                    verticalArrangement = spacedBy(Dp16)
                ) {
                    ColorSliderRow(
                        label = stringResource(R.string.hue),
                        valueText = "${hue.toInt()}°",
                        value = hue,
                        range = 0f..360f,
                        onValueChange = onHueChange,
                        trackColors = listOf(Red, Yellow, Green, Cyan, Blue, Magenta, Red)
                    )
                    ColorSliderRow(
                        label = stringResource(R.string.saturation),
                        valueText = "${(saturation * 100).toInt()}%",
                        value = saturation,
                        range = 0f..1f,
                        onValueChange = onSaturationChange,
                        trackColors = listOf(Color.White, Color.hsv(hue, 1f, 1f))
                    )
                    ColorSliderRow(
                        label = stringResource(R.string.value),
                        valueText = "${(value * 100).toInt()}%",
                        value = value,
                        range = 0f..1f,
                        onValueChange = onValueChange,
                        trackColors = listOf(Color.Black, Color.hsv(hue, saturation, 1f))
                    )
                }
            }
        }
    )
}

@Composable
private fun ColorSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    trackColors: List<Color>
) {
    Column(verticalArrangement = spacedBy(Dp4)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = SpaceBetween
        ) {
            Text(
                text = label,
                style = typography.bodyBold3,
                color = colors.blackWhite
            )
            Text(
                text = valueText,
                style = typography.body3,
                color = colors.grayMutedGray
            )
        }
        val sliderState = remember(value) {
            SliderState(value = value, trackRange = range)
        }
        Slider(
            state = sliderState,
            modifier = Modifier.height(24.dp),
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(
                thumbColor = colors.alwaysPurple,
                activeTrackColor = MeverTransparent,
                inactiveTrackColor = MeverTransparent
            ),
            track = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dp10)
                        .clip(CircleShape)
                        .background(brush = Brush.horizontalGradient(colors = trackColors))
                )
            }
        )
    }
}
