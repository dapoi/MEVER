package com.dapascript.mever.feature.startup.screen

import android.app.Activity.RESULT_CANCELED
import android.app.Activity.RESULT_OK
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.StartIntentSenderForResult
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter.Companion.tint
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle.Event.ON_RESUME
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.base.BaseScreen
import com.dapascript.mever.core.common.ui.component.MeverDialog
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp189
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp48
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp72
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.isDoodle
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.ui.theme.MeverWhite
import com.dapascript.mever.core.common.util.DeviceType.PHONE
import com.dapascript.mever.core.common.util.InAppUpdateManager
import com.dapascript.mever.core.common.util.LocalActivity
import com.dapascript.mever.core.common.util.LocalDeviceType
import com.dapascript.mever.core.common.util.LocalIsSystemSplashFinished
import com.dapascript.mever.core.common.util.hideSystemBar
import com.dapascript.mever.core.common.util.state.collectAsStateValue
import com.dapascript.mever.core.navigation.helper.Navigator
import com.dapascript.mever.core.navigation.route.HomeScreenRoute.HomeLandingRoute
import com.dapascript.mever.core.navigation.route.StartupScreenRoute.OnboardRoute
import com.dapascript.mever.feature.startup.viewmodel.SplashScreenViewModel
import com.google.android.play.core.install.model.AppUpdateType.IMMEDIATE
import com.google.android.play.core.install.model.UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
import com.google.android.play.core.install.model.UpdateAvailability.UPDATE_AVAILABLE
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun SplashScreen(
    navigator: Navigator,
    viewModel: SplashScreenViewModel = hiltViewModel()
) = with(viewModel) {
    val isDoodle = isDoodle
    val deviceType = LocalDeviceType.current
    val contentColor = if (isDoodle) colors.blackWhite else MeverWhite

    BaseScreen(
        hideDefaultTopBar = true,
        useStatusBarsPadding = false,
        lockOrientation = deviceType == PHONE,
        backgroundColor = if (isDoodle) colors.whiteDark else colors.alwaysPurple,
        onBackHandler = { navigator.navigateBack() }
    ) {
        val isOnboarded = isOnboarded.collectAsStateValue()
        val appConfigState = appConfigState.collectAsStateValue()
        val appVersion = getAppVersion.collectAsStateValue()
        val activity = LocalActivity.current
        val isSystemSplashFinished = LocalIsSystemSplashFinished.current
        val resources = LocalResources.current
        val lifecycleOwner = LocalLifecycleOwner.current
        var showMaintenanceModal by remember { mutableStateOf(false) }
        var forceUpdateInProgress by remember { mutableStateOf(false) }
        var errorMessage by remember { mutableStateOf("") }
        var isAnimationStarted by remember { mutableStateOf(false) }
        var isMinDisplayElapsed by remember { mutableStateOf(false) }
        val logoVisibleState = remember { MutableTransitionState(false) }
        val transition = rememberTransition(logoVisibleState, label = "SplashTransition")
        val contentAlpha = transition.animateFloat(
            transitionSpec = { tween(250) },
            label = "ContentAlpha"
        ) { state -> if (state) 1f else 0f }
        val contentOffset = transition.animateFloat(
            transitionSpec = { tween(250) },
            label = "ContentOffset"
        ) { state -> if (state) 0f else 50f }
        val inAppUpdateManager = remember(activity) { InAppUpdateManager(activity) }
        val isCanNavigate by remember(isAnimationStarted, isOnboarded) {
            derivedStateOf {
                isAnimationStarted && logoVisibleState.isIdle && logoVisibleState.currentState.not() && isOnboarded != null
            }
        }
        val updateLauncher = rememberLauncherForActivityResult(
            contract = StartIntentSenderForResult()
        ) { result ->
            when (result.resultCode) {
                RESULT_CANCELED -> activity.finish()
                RESULT_OK -> Unit
                else -> {
                    forceUpdateInProgress = false
                    logoVisibleState.targetState = false
                }
            }
        }

        LaunchedEffect(Unit) {
            getAppConfig()
        }

        LaunchedEffect(isSystemSplashFinished) {
            if (isSystemSplashFinished) {
                isAnimationStarted = true
                logoVisibleState.targetState = true
                delay(600.milliseconds)
                isMinDisplayElapsed = true
            }
        }

        LaunchedEffect(appConfigState, isMinDisplayElapsed) {
            if (isMinDisplayElapsed.not()) return@LaunchedEffect
            appConfigState.handleUiState(
                onSuccess = { response ->
                    if (response.enableMaintenance) {
                        showMaintenanceModal = true
                    } else {
                        forceUpdateInProgress = response.enableForceUpdate

                        if (forceUpdateInProgress) {
                            inAppUpdateManager.startUpdate(
                                updateType = IMMEDIATE,
                                updateAvailability = UPDATE_AVAILABLE,
                                launcher = updateLauncher,
                                onUpdateNotAvailable = {
                                    forceUpdateInProgress = false
                                    logoVisibleState.targetState = false
                                }
                            )
                        } else {
                            logoVisibleState.targetState = false
                        }
                    }
                },
                onFailed = { message ->
                    errorMessage = message ?: resources.getString(R.string.error_desc)
                }
            )
        }

        LaunchedEffect(isCanNavigate) {
            if (isCanNavigate) {
                navigator.navigate(
                    route = if (isOnboarded == true) HomeLandingRoute else OnboardRoute,
                    isClearBackStacks = true
                )
            }
        }

        MeverDialog(
            showDialog = showMaintenanceModal,
            title = stringResource(R.string.maintenance_title),
            description = stringResource(R.string.maintenance_message),
            primaryActionLabel = null,
            secondaryActionLabel = null
        )

        MeverDialog(
            showDialog = errorMessage.isNotEmpty(),
            description = errorMessage,
            onClickPrimaryAction = {
                errorMessage = ""
                getAppConfig()
            },
            onClickSecondaryAction = { activity.finish() }
        )

        DisposableEffect(lifecycleOwner) {
            hideSystemBar(activity, true)
            val observer = LifecycleEventObserver { _, event ->
                if (event == ON_RESUME && forceUpdateInProgress) {
                    inAppUpdateManager.startUpdate(
                        updateType = IMMEDIATE,
                        updateAvailability = DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS,
                        launcher = updateLauncher,
                        onUpdateNotAvailable = {
                            forceUpdateInProgress = false
                            logoVisibleState.targetState = false
                        }
                    )
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                hideSystemBar(activity, false)
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        SplashContent(
            appVersion = appVersion,
            contentColor = contentColor,
            isLargeScreen = deviceType != PHONE,
            alphaProvider = { contentAlpha.value },
            offsetProvider = { contentOffset.value }
        )
    }
}

@Composable
private fun SplashContent(
    appVersion: String,
    contentColor: Color,
    isLargeScreen: Boolean,
    alphaProvider: () -> Float,
    offsetProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    val logoWidth = if (isLargeScreen) 248.dp else Dp189
    val logoHeight = if (isLargeScreen) 94.dp else Dp72
    val spacing = if (isLargeScreen) Dp12 else Dp8

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .align(Center)
                .graphicsLayer { alpha = alphaProvider() },
            horizontalAlignment = CenterHorizontally,
            verticalArrangement = spacedBy(spacing)
        ) {
            Image(
                modifier = Modifier
                    .width(logoWidth)
                    .height(logoHeight)
                    .graphicsLayer { translationY = -offsetProvider() },
                painter = painterResource(R.drawable.ic_mever),
                colorFilter = tint(contentColor),
                contentDescription = "Logo Mever"
            )
            Text(
                modifier = Modifier.graphicsLayer { translationY = offsetProvider() },
                text = "Media Saver",
                style = typography.bodyBold1,
                color = contentColor
            )
        }
        Text(
            modifier = Modifier
                .align(BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = Dp48)
                .graphicsLayer { alpha = alphaProvider() },
            text = "v$appVersion",
            style = typography.body1,
            color = contentColor
        )
    }
}