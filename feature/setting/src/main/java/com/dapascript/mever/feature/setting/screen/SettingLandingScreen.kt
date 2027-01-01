package com.dapascript.mever.feature.setting.screen

import android.content.Context
import android.content.pm.PackageManager.PERMISSION_GRANTED
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.Center
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment.Companion.Center as AlignCenter
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter.Companion.tint
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.base.BaseScreen
import com.dapascript.mever.core.common.ui.attr.MeverMenuItemAttr.MenuItemArgs
import com.dapascript.mever.core.common.ui.attr.MeverMenuItemAttr.MenuItemArgs.TrailingType.Default
import com.dapascript.mever.core.common.ui.attr.MeverMenuItemAttr.MenuItemArgs.TrailingType.Switch
import com.dapascript.mever.core.common.ui.attr.MeverTopBarAttr.TopBarArgs
import com.dapascript.mever.core.common.ui.component.MeverDialog
import com.dapascript.mever.core.common.ui.component.MeverMenuItem
import com.dapascript.mever.core.common.ui.component.MeverPermissionHandler
import com.dapascript.mever.core.common.ui.component.meverShimmer
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp100
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp120
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp130
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp20
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp28
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp32
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp4
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp40
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp60
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp64
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp72
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp80
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp32
import com.dapascript.mever.core.common.ui.theme.ThemePalette
import com.dapascript.mever.core.common.ui.theme.ThemePalette.CLASSIC
import com.dapascript.mever.core.common.ui.theme.ThemePalette.Doodle
import com.dapascript.mever.core.common.ui.theme.ThemeType
import com.dapascript.mever.core.common.util.DeviceType.PHONE
import com.dapascript.mever.core.common.util.FadeSide.Bottom
import com.dapascript.mever.core.common.util.isWideTablet
import com.dapascript.mever.core.common.util.LanguageManager.getLanguageCode
import com.dapascript.mever.core.common.util.LocalActivity
import com.dapascript.mever.core.common.util.LocalDeviceType
import com.dapascript.mever.core.common.util.cleanCache
import com.dapascript.mever.core.common.util.copyToClipboard
import com.dapascript.mever.core.common.util.fadingEdge
import com.dapascript.mever.core.common.util.getNotificationPermission
import com.dapascript.mever.core.common.util.navigateToGmail
import com.dapascript.mever.core.common.util.navigateToNotificationSettings
import com.dapascript.mever.core.common.util.recreateActivity
import com.dapascript.mever.core.common.util.state.collectAsStateValue
import com.dapascript.mever.core.common.util.storage.DownloadLocation
import com.dapascript.mever.core.navigation.helper.Navigator
import com.dapascript.mever.core.navigation.route.SettingScreenRoute
import com.dapascript.mever.core.navigation.route.SettingScreenRoute.SettingAboutAppRoute
import com.dapascript.mever.core.navigation.route.SettingScreenRoute.SettingFaqRoute
import com.dapascript.mever.core.navigation.route.SettingScreenRoute.SettingLandingRoute
import com.dapascript.mever.core.navigation.route.SettingScreenRoute.SettingLanguageRoute
import com.dapascript.mever.core.navigation.route.SettingScreenRoute.SettingPaywallRoute
import com.dapascript.mever.core.navigation.route.SettingScreenRoute.SettingQuickDownloadRoute
import com.dapascript.mever.core.navigation.route.SettingScreenRoute.SettingSubscriptionDetailRoute
import com.dapascript.mever.feature.setting.screen.attr.SettingLandingAttr.SettingMenus
import com.dapascript.mever.feature.setting.screen.attr.SettingLandingAttr.getSettingMenus
import com.dapascript.mever.feature.setting.screen.component.HandleBottomSheetDownloadLocation
import com.dapascript.mever.feature.setting.screen.component.HandleBottomSheetQris
import com.dapascript.mever.feature.setting.screen.component.MeverProBannerCard
import com.dapascript.mever.feature.setting.viewmodel.SettingLandingViewModel
import com.dapascript.mever.feature.setting.screen.attr.SettingLandingAttr.IndonesianCodes
import com.dapascript.mever.feature.setting.screen.attr.SettingLandingAttr.SelectedSettingRowShape
import com.dapascript.mever.feature.setting.screen.attr.SettingLandingAttr.SettingDetailTab
import com.dapascript.mever.feature.setting.screen.attr.SettingLandingAttr.SettingListContentPadding
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

@Composable
internal fun SettingLandingScreen(
    navigator: Navigator,
    args: SettingLandingRoute,
    viewModel: SettingLandingViewModel = hiltViewModel()
) = with(viewModel) {
    val deviceType = LocalDeviceType.current
    val isInitialLoading = isInitialLoading.collectAsStateValue()
    val isProActive = isProActive.collectAsStateValue()
    val themeType = themeType.collectAsStateValue()
    val rawPalette = themePalette.collectAsStateValue()
    val activePalette = remember(rawPalette, isProActive) {
        if (isProActive || rawPalette.isProOnly.not()) rawPalette
        else CLASSIC
    }
    val isPipEnabled = isPipEnabled.collectAsStateValue()
    val isMediaVisible = isMediaVisible.collectAsStateValue()
    val downloadLocation = downloadLocation.collectAsStateValue()
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val currentLanguageCode = remember(configuration, context) { getLanguageCode(context) }
    val activity = LocalActivity.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var showPaypalDialog by remember { mutableStateOf(false) }
    var showRestartRequiredDialog by remember { mutableStateOf(false) }
    val isCollapsed by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 40
        }
    }
    var showBottomSheetQris by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var showBottomSheetDownloadLocation by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var checkPermissions by remember { mutableStateOf<List<String>>(emptyList()) }

    BaseScreen(
        lockOrientation = deviceType == PHONE,
        topBarArgs = TopBarArgs(
            title = if (isCollapsed && isInitialLoading.not()) stringResource(R.string.settings) else ""
        ),
        onBackHandler = { navigator.navigateBack() }
    ) {
        val menus = remember(context, configuration, appVersion, isProActive) {
            getSettingMenus(context, appVersion, isProActive)
        }

        LaunchedEffect(listState) {
            snapshotFlow { listState.isScrollInProgress }
                .distinctUntilChanged()
                .filter { it.not() }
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

        LaunchedEffect(currentLanguageCode) { languageCode = currentLanguageCode }

        LaunchedEffect(args.showQrisDialog, isInitialLoading) {
            if (showBottomSheetQris == null && args.showQrisDialog && isInitialLoading.not()) {
                val totalItems = listState.layoutInfo.totalItemsCount
                if (totalItems > 0) listState.scrollToItem(totalItems - 1)
                showBottomSheetQris = true
            }
        }

        LaunchedEffect(args.showDownloadLocationDialog, isInitialLoading) {
            if (
                showBottomSheetDownloadLocation == null &&
                args.showDownloadLocationDialog &&
                isInitialLoading.not()
            ) {
                val totalItems = listState.layoutInfo.totalItemsCount
                if (totalItems > 0) listState.scrollToItem(totalItems - 1)
                showBottomSheetDownloadLocation = true
            }
        }

        if (checkPermissions.isNotEmpty()) {
            MeverPermissionHandler(
                permissions = checkPermissions,
                onGranted = { checkPermissions = emptyList() },
                onDenied = { isPermanentlyDeclined, onRetry ->
                    MeverDialog(
                        showDialog = true,
                        title = stringResource(R.string.permission_request_title),
                        description = stringResource(R.string.permission_request_notification),
                        primaryActionLabel = stringResource(
                            if (isPermanentlyDeclined) R.string.go_to_settings
                            else R.string.allow
                        ),
                        onClickPrimaryAction = {
                            if (isPermanentlyDeclined) {
                                checkPermissions = emptyList()
                                navigateToNotificationSettings(context)
                            } else onRetry()
                        },
                        onClickSecondaryAction = { checkPermissions = emptyList() }
                    )
                }
            )
        }

        MeverDialog(
            showDialog = showPaypalDialog,
            image = null,
            title = stringResource(R.string.paypal_email),
            description = stringResource(R.string.email),
            primaryActionLabel = stringResource(R.string.copy),
            onClickPrimaryAction = {
                copyToClipboard(context, resources.getString(R.string.email))
                showPaypalDialog = false
            },
            onClickSecondaryAction = { showPaypalDialog = false }
        )

        MeverDialog(
            showDialog = showRestartRequiredDialog,
            image = null,
            title = stringResource(R.string.restart_required),
            description = stringResource(
                if (isMediaVisible.not()) R.string.media_visible else R.string.media_hidden
            ),
            primaryActionLabel = stringResource(R.string.apply),
            onClickPrimaryAction = {
                showRestartRequiredDialog = false
                turnOffMediaVisibility(isMediaVisible.not())
                recreateActivity(context, activity)
            },
            onClickSecondaryAction = { showRestartRequiredDialog = false }
        )

        HandleBottomSheetQris(showBottomSheetQris == true) { showBottomSheetQris = it }

        HandleBottomSheetDownloadLocation(
            showBottomSheet = showBottomSheetDownloadLocation == true,
            currentLocation = downloadLocation,
            onSave = { saveDownloadLocation(it) },
            onDismiss = { showBottomSheetDownloadLocation = false }
        )

        LaunchedEffect(Unit) {
            checkSubscriptionEntitlement()
        }

        AnimatedVisibility(
            visible = isInitialLoading.not(),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            SettingLandingContent(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = Dp64),
                context = context,
                navigator = navigator,
                listState = listState,
                isPipEnabled = isPipEnabled,
                isMediaVisible = isMediaVisible,
                downloadLocation = downloadLocation,
                getLanguageCode = currentLanguageCode,
                themeType = themeType,
                themePalette = activePalette,
                isProActive = isProActive,
                menus = menus,
                onClickProAccess = {
                    if (isProActive) {
                        navigator.navigate(SettingSubscriptionDetailRoute)
                    } else {
                        navigator.navigate(SettingPaywallRoute)
                    }
                },
                onClickChangeLanguage = { languageCode ->
                    navigator.navigate(SettingLanguageRoute(languageCode))
                },
                onClickNotificationPermission = {
                    val notifPermission = getNotificationPermission()
                    if (notifPermission.any { context.checkSelfPermission(it) != PERMISSION_GRANTED }) {
                        checkPermissions = notifPermission
                    } else navigateToNotificationSettings(context)
                },
                onClickChangeTheme = { navigator.navigate(SettingScreenRoute.SettingThemeRoute(it)) },
                onClickCleanCache = {
                    scope.launch { cleanCache(context, activity) }
                },
                onClickQuickNotif = { navigator.navigate(SettingQuickDownloadRoute) },
                onClickPip = { savePipState(isPipEnabled.not()) },
                onClickMediaVisibility = { showRestartRequiredDialog = true },
                onClickDownloadLocation = { showBottomSheetDownloadLocation = true },
                onClickPaypal = { showPaypalDialog = true },
                onClickQris = { showBottomSheetQris = true },
                onClickFaq = { navigator.navigate(SettingFaqRoute) },
                onClickContact = { navigateToGmail(context) },
                onClickAbout = { navigator.navigate(SettingAboutAppRoute) }
            )
        }

        if (isInitialLoading) {
            SettingShimmer(isProActive = isProActive)
        }
    }
}

@Composable
private fun SettingLandingContent(
    context: Context,
    listState: LazyListState,
    isPipEnabled: Boolean,
    isMediaVisible: Boolean,
    downloadLocation: DownloadLocation,
    getLanguageCode: String,
    themeType: ThemeType,
    themePalette: ThemePalette,
    isProActive: Boolean,
    menus: List<SettingMenus>,
    modifier: Modifier = Modifier,
    navigator: Navigator? = null,
    onClickProAccess: () -> Unit,
    onClickChangeLanguage: (String) -> Unit,
    onClickNotificationPermission: () -> Unit,
    onClickChangeTheme: (ThemeType) -> Unit,
    onClickCleanCache: () -> Unit,
    onClickQuickNotif: () -> Unit,
    onClickPip: () -> Unit,
    onClickMediaVisibility: () -> Unit,
    onClickDownloadLocation: () -> Unit,
    onClickPaypal: () -> Unit,
    onClickQris: () -> Unit,
    onClickFaq: () -> Unit,
    onClickContact: () -> Unit,
    onClickAbout: () -> Unit
) = CompositionLocalProvider(LocalOverscrollFactory provides null) {
    val deviceType = LocalDeviceType.current
    val showBottomFade by remember {
        derivedStateOf { listState.canScrollForward }
    }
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

    BoxWithConstraints(
        modifier = modifier.navigationBarsPadding(),
        contentAlignment = TopCenter
    ) {
        val isWideTablet = isWideTablet(deviceType)

        if (isWideTablet) {
            var selectedDetail by rememberSaveable { mutableStateOf<SettingDetailTab?>(null) }

            Row(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .weight(0.47f)
                        .fillMaxHeight()
                        .fadingEdge(
                            side = Bottom,
                            isVisible = showBottomFade
                        ),
                    state = listState,
                    contentPadding = SettingListContentPadding
                ) {
                    item(key = "settings_title", contentType = "title") {
                        Spacer(modifier = Modifier.height(Dp16))
                        Text(
                            text = stringResource(R.string.settings),
                            style = typography.h2.copy(fontSize = Sp32),
                            color = colors.blackWhite,
                            modifier = Modifier.padding(start = Dp24, end = Dp16)
                        )
                    }
                    item(key = "pro_banner", contentType = "pro_banner") {
                        MeverProBannerCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = Dp24, end = Dp16, top = Dp24, bottom = Dp32),
                            isProActive = isProActive,
                            onClickBanner = {
                                if (isProActive) selectedDetail = SettingDetailTab.SUBSCRIPTION
                                else onClickProAccess()
                            }
                        )
                    }
                    menus.forEach { (header, menus) ->
                        item(key = "section_header_$header", contentType = "section_header") {
                            Text(
                                text = stringResource(header),
                                style = typography.h3,
                                color = colors.blackWhite,
                                modifier = Modifier.padding(start = Dp24, end = Dp16, bottom = Dp12)
                            )
                        }
                        items(
                            items = menus,
                            key = { menu -> menu.leadingTitle },
                            contentType = { "menu_item" }
                        ) { menu ->
                            val itemDetailTab = getDetailTabForMenu(context, menu.leadingTitle)
                            val isSelected = itemDetailTab != null && selectedDetail == itemDetailTab

                            SettingMenuItemRow(
                                modifier = Modifier
                                    .padding(start = Dp12, end = Dp8)
                                    .clip(SelectedSettingRowShape)
                                    .background(
                                        if (isSelected) colors.lightSoftPurpleDarkPurple
                                        else colors.whiteDark
                                    )
                                    .padding(horizontal = Dp12),
                                context = context,
                                menu = menu,
                                getLanguageCode = getLanguageCode,
                                themeType = themeType,
                                themePalette = themePalette,
                                downloadLocation = downloadLocation,
                                isPipEnabled = isPipEnabled,
                                isMediaVisible = isMediaVisible,
                                isProActive = isProActive,
                                showTrailingTitle = false,
                                onClick = {
                                    if (itemDetailTab != null) {
                                        selectedDetail = itemDetailTab
                                    } else {
                                        handleClickMenu(
                                            context = context,
                                            title = menu.leadingTitle,
                                            languageCode = getLanguageCode,
                                            themeType = themeType,
                                            onClickChangeLanguage = onClickChangeLanguage,
                                            onClickNotificationPermission = onClickNotificationPermission,
                                            onClickChangeTheme = onClickChangeTheme,
                                            onClickPip = onClickPip,
                                            onClickQuickNotif = onClickQuickNotif,
                                            onClickHideMedia = onClickMediaVisibility,
                                            onClickDownloadLocation = onClickDownloadLocation,
                                            onClickCleanCache = onClickCleanCache,
                                            onClickPaypal = onClickPaypal,
                                            onClickQris = onClickQris,
                                            onClickFaq = onClickFaq,
                                            onClickContact = onClickContact,
                                            onClickAbout = onClickAbout
                                        )
                                    }
                                }
                            )
                        }
                        item(key = "section_spacer_$header", contentType = "spacer") {
                            Spacer(modifier = Modifier.height(Dp28))
                        }
                    }
                }

                VerticalDivider(
                    modifier = Modifier.fillMaxHeight(),
                    thickness = Dp1,
                    color = colors.blackWhite.copy(alpha = 0.08f)
                )

                Box(
                    modifier = Modifier
                        .weight(0.53f)
                        .fillMaxHeight()
                ) {
                    AnimatedContent(
                        targetState = selectedDetail,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(120))
                        },
                        label = "SettingDetailPaneTransition"
                    ) { detailTab ->
                        when (detailTab) {
                            null -> SettingDetailPlaceholder(modifier = Modifier.fillMaxSize())

                            SettingDetailTab.LANGUAGE -> if (navigator != null) SettingLanguageScreen(
                                navigator = navigator,
                                args = SettingLanguageRoute(getLanguageCode),
                                isEmbedded = true
                            )

                            SettingDetailTab.THEME -> if (navigator != null) SettingThemeScreen(
                                navigator = navigator,
                                args = SettingScreenRoute.SettingThemeRoute(themeType),
                                isEmbedded = true
                            )

                            SettingDetailTab.QUICK_DOWNLOAD -> if (navigator != null) SettingQuickDownloadScreen(
                                navigator = navigator,
                                isEmbedded = true
                            )

                            SettingDetailTab.FAQ -> if (navigator != null) SettingFaqScreen(
                                navigator = navigator,
                                isEmbedded = true
                            )

                            SettingDetailTab.SUBSCRIPTION -> if (navigator != null) SettingSubscriptionDetailScreen(
                                navigator = navigator,
                                isEmbedded = true
                            )
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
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
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = listState,
                    contentPadding = SettingListContentPadding
                ) {
                    item(key = "settings_title", contentType = "title") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    alpha = headerAlpha
                                    translationY = (1f - headerAlpha) * -20f
                                }
                        ) {
                            Spacer(modifier = Modifier.height(Dp16))
                            Text(
                                text = stringResource(R.string.settings),
                                style = typography.h2.copy(fontSize = Sp32),
                                color = colors.blackWhite,
                                modifier = Modifier.padding(horizontal = Dp24)
                            )
                        }
                    }
                    item(key = "pro_banner", contentType = "pro_banner") {
                        MeverProBannerCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = Dp24, end = Dp24, top = Dp24, bottom = Dp32),
                            isProActive = isProActive,
                            onClickBanner = onClickProAccess
                        )
                    }
                    menus.forEach { (header, menus) ->
                        item(key = "section_header_$header", contentType = "section_header") {
                            Text(
                                text = stringResource(header),
                                style = typography.h3,
                                color = colors.blackWhite,
                                modifier = Modifier.padding(start = Dp24, end = Dp24, bottom = Dp12)
                            )
                        }
                        items(
                            items = menus,
                            key = { menu -> menu.leadingTitle },
                            contentType = { "menu_item" }
                        ) { menu ->
                            SettingMenuItemRow(
                                modifier = Modifier.padding(horizontal = Dp24),
                                context = context,
                                menu = menu,
                                getLanguageCode = getLanguageCode,
                                themeType = themeType,
                                themePalette = themePalette,
                                downloadLocation = downloadLocation,
                                isPipEnabled = isPipEnabled,
                                isMediaVisible = isMediaVisible,
                                isProActive = isProActive,
                                showTrailingTitle = deviceType == PHONE,
                                onClick = {
                                    handleClickMenu(
                                        context = context,
                                        title = menu.leadingTitle,
                                        languageCode = getLanguageCode,
                                        themeType = themeType,
                                        onClickChangeLanguage = onClickChangeLanguage,
                                        onClickNotificationPermission = onClickNotificationPermission,
                                        onClickChangeTheme = onClickChangeTheme,
                                        onClickPip = onClickPip,
                                        onClickQuickNotif = onClickQuickNotif,
                                        onClickHideMedia = onClickMediaVisibility,
                                        onClickDownloadLocation = onClickDownloadLocation,
                                        onClickCleanCache = onClickCleanCache,
                                        onClickPaypal = onClickPaypal,
                                        onClickQris = onClickQris,
                                        onClickFaq = onClickFaq,
                                        onClickContact = onClickContact,
                                        onClickAbout = onClickAbout
                                    )
                                }
                            )
                        }
                        item(key = "section_spacer_$header", contentType = "spacer") {
                            Spacer(modifier = Modifier.height(Dp28))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingMenuItemRow(
    context: Context,
    menu: SettingMenus.SubMenu,
    getLanguageCode: String,
    themeType: ThemeType,
    themePalette: ThemePalette,
    downloadLocation: DownloadLocation,
    isPipEnabled: Boolean,
    isMediaVisible: Boolean,
    isProActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showTrailingTitle: Boolean = true
) {
    val trailingTitle = remember(
        showTrailingTitle,
        menu,
        getLanguageCode,
        themeType,
        themePalette,
        downloadLocation
    ) {
        if (showTrailingTitle.not()) return@remember null
        menu.trailingTitle?.let {
            val isIndonesian = getLanguageCode in IndonesianCodes
            when (menu.leadingTitle) {
                context.getString(R.string.language) -> {
                    if (isIndonesian) "Bahasa Indonesia"
                    else "English"
                }

                context.getString(R.string.appearance_and_icons),
                context.getString(R.string.theme) -> {
                    val themeName = when (themeType) {
                        ThemeType.System -> if (isIndonesian) "Sistem" else "System"
                        ThemeType.Light -> context.getString(R.string.light)
                        ThemeType.Dark -> context.getString(R.string.dark)
                    }
                    val paletteName = when (themePalette) {
                        CLASSIC -> if (isIndonesian) "Klasik" else "Classic"
                        Doodle -> "Doodle"
                    }
                    "$themeName ($paletteName)"
                }

                context.getString(R.string.download_location) -> downloadLocation.displayPath

                else -> it
            }
        }
    }

    val isDoodle = themePalette == Doodle
    val doodleBg = colors.lightPurpleDarkGray
    val doodleTint = colors.blackWhite
    val menuArgs = remember(
        menu,
        trailingTitle,
        isPipEnabled,
        isMediaVisible,
        isProActive,
        isDoodle,
        doodleBg,
        doodleTint
    ) {
        MenuItemArgs(
            leadingIcon = menu.icon,
            leadingIconBackground = if (isDoodle) doodleBg else menu.iconBackgroundColor,
            leadingIconTint = if (isDoodle) doodleTint else null,
            leadingTitle = menu.leadingTitle,
            leadingDesc = menu.leadingDesc,
            leadingIconSize = Dp40,
            leadingIconPadding = Dp8,
            enabled = true,
            isProOnly = when (menu.leadingTitle) {
                context.getString(R.string.quick_download_notif_title) -> isProActive.not()
                else -> false
            },
            trailingType = when (menu.leadingTitle) {
                context.getString(R.string.pip) -> Switch(isPipEnabled)
                context.getString(R.string.media_visibility) -> Switch(isMediaVisible)
                else -> Default(trailingTitle = trailingTitle)
            }
        )
    }

    MeverMenuItem(
        modifier = modifier,
        menuArgs = menuArgs,
        onClick = onClick
    )
}

private fun getDetailTabForMenu(
    context: Context,
    title: String
): SettingDetailTab? = with(context) {
    when (title) {
        getString(R.string.language) -> SettingDetailTab.LANGUAGE
        getString(R.string.appearance_and_icons),
        getString(R.string.theme) -> SettingDetailTab.THEME
        getString(R.string.quick_download_notif_title) -> SettingDetailTab.QUICK_DOWNLOAD
        getString(R.string.faq) -> SettingDetailTab.FAQ
        else -> null
    }
}

private fun handleClickMenu(
    context: Context,
    title: String,
    languageCode: String,
    themeType: ThemeType,
    onClickChangeLanguage: (String) -> Unit,
    onClickNotificationPermission: () -> Unit,
    onClickChangeTheme: (ThemeType) -> Unit,
    onClickPip: () -> Unit,
    onClickQuickNotif: () -> Unit,
    onClickHideMedia: () -> Unit,
    onClickDownloadLocation: () -> Unit,
    onClickCleanCache: () -> Unit,
    onClickPaypal: () -> Unit,
    onClickQris: () -> Unit,
    onClickFaq: () -> Unit,
    onClickContact: () -> Unit,
    onClickAbout: () -> Unit
) = with(context) {
    when (title) {
        getString(R.string.language) -> onClickChangeLanguage(languageCode)
        getString(R.string.notification) -> onClickNotificationPermission()
        getString(R.string.appearance_and_icons),
        getString(R.string.theme) -> onClickChangeTheme(themeType)

        getString(R.string.pip) -> onClickPip()
        getString(R.string.quick_download_notif_title) -> onClickQuickNotif()
        getString(R.string.media_visibility) -> onClickHideMedia()
        getString(R.string.download_location) -> onClickDownloadLocation()
        getString(R.string.clean_cache) -> onClickCleanCache()
        getString(R.string.paypal) -> onClickPaypal()
        getString(R.string.qris) -> onClickQris()
        getString(R.string.faq) -> onClickFaq()
        getString(R.string.contact) -> onClickContact()
        getString(R.string.about) -> onClickAbout()
    }
}

@Composable
private fun SettingDetailPlaceholder(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(Dp32),
        horizontalAlignment = CenterHorizontally,
        verticalArrangement = Center
    ) {
        Box(
            modifier = Modifier
                .size(Dp72)
                .clip(CircleShape)
                .background(colors.lightSoftPurpleDarkPurple),
            contentAlignment = AlignCenter
        ) {
            Image(
                modifier = Modifier.width(Dp40),
                painter = painterResource(R.drawable.ic_mever),
                colorFilter = tint(colors.purpleSoftPurple),
                contentDescription = null
            )
        }
        Spacer(modifier = Modifier.height(Dp20))
        Text(
            text = stringResource(R.string.settings),
            style = typography.h3,
            color = colors.blackWhite
        )
        Spacer(modifier = Modifier.height(Dp8))
        Text(
            text = stringResource(R.string.choose_preferrence),
            style = typography.body2,
            color = colors.grayLightGray
        )
    }
}

@Composable
private fun SettingShimmer(
    isProActive: Boolean,
    modifier: Modifier = Modifier
) {
    val deviceType = LocalDeviceType.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(top = Dp64)
            .fadingEdge(
                side = Bottom,
                isVisible = true
            ),
        contentAlignment = TopCenter
    ) {
        val isWideTablet = isWideTablet(deviceType)

        if (isWideTablet) {
            Row(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(0.47f)
                        .fillMaxHeight()
                ) {
                    Spacer(modifier = Modifier.height(Dp16))
                    Box(
                        modifier = Modifier
                            .padding(start = Dp24, end = Dp16)
                            .clip(RoundedCornerShape(Dp8))
                            .meverShimmer(true)
                    ) {
                        Text(
                            text = stringResource(R.string.settings),
                            style = typography.h2.copy(fontSize = Sp32),
                            color = colors.blackWhite.copy(alpha = 0f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = Dp24, end = Dp16, top = Dp24, bottom = Dp32)
                            .height(if (isProActive) Dp72 else Dp120)
                            .clip(RoundedCornerShape(Dp20))
                            .meverShimmer(true)
                    )
                    repeat(2) { sectionIndex ->
                        Box(
                            modifier = Modifier
                                .padding(start = Dp24, end = Dp16, bottom = Dp12)
                                .width(if (sectionIndex == 0) Dp80 else Dp100)
                                .height(Dp20)
                                .clip(RoundedCornerShape(Dp4))
                                .meverShimmer(true)
                        )
                        repeat(if (sectionIndex == 0) 4 else 3) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = Dp24, end = Dp20, top = Dp12, bottom = Dp12),
                                horizontalArrangement = SpaceBetween,
                                verticalAlignment = CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = spacedBy(Dp16),
                                    verticalAlignment = CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(Dp40)
                                            .clip(CircleShape)
                                            .meverShimmer(true)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(Dp130)
                                            .height(Dp16)
                                            .clip(RoundedCornerShape(Dp4))
                                            .meverShimmer(true)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(Dp40)
                                        .clip(RoundedCornerShape(Dp8))
                                        .meverShimmer(true)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(Dp28))
                    }
                }

                VerticalDivider(
                    modifier = Modifier.fillMaxHeight(),
                    thickness = Dp1,
                    color = colors.blackWhite.copy(alpha = 0.08f)
                )

                Column(
                    modifier = Modifier
                        .weight(0.53f)
                        .fillMaxHeight()
                        .padding(Dp32),
                    horizontalAlignment = CenterHorizontally,
                    verticalArrangement = Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(Dp72)
                            .clip(CircleShape)
                            .meverShimmer(true)
                    )
                    Spacer(modifier = Modifier.height(Dp20))
                    Box(
                        modifier = Modifier
                            .width(Dp120)
                            .height(Dp20)
                            .clip(RoundedCornerShape(Dp4))
                            .meverShimmer(true)
                    )
                    Spacer(modifier = Modifier.height(Dp8))
                    Box(
                        modifier = Modifier
                            .width(Dp130)
                            .height(Dp16)
                            .clip(RoundedCornerShape(Dp4))
                            .meverShimmer(true)
                    )
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(Dp16))
                    Box(
                        modifier = Modifier
                            .padding(horizontal = Dp24)
                            .clip(RoundedCornerShape(Dp8))
                            .meverShimmer(true)
                    ) {
                        Text(
                            text = stringResource(R.string.settings),
                            style = typography.h2.copy(fontSize = Sp32),
                            color = colors.blackWhite.copy(alpha = 0f)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = Dp24, end = Dp24, top = Dp24, bottom = Dp32)
                        .height(if (isProActive) Dp72 else Dp120)
                        .clip(RoundedCornerShape(Dp20))
                        .meverShimmer(true)
                )
                repeat(3) { sectionIndex ->
                    Box(
                        modifier = Modifier
                            .padding(start = Dp24, end = Dp24, bottom = Dp12)
                            .width(if (sectionIndex == 0) Dp80 else if (sectionIndex == 1) Dp100 else Dp60)
                            .height(Dp20)
                            .clip(RoundedCornerShape(Dp4))
                            .meverShimmer(true)
                    )
                    repeat(if (sectionIndex == 0) 3 else if (sectionIndex == 1) 4 else 2) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dp24, vertical = Dp12),
                            horizontalArrangement = SpaceBetween,
                            verticalAlignment = CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = spacedBy(Dp16),
                                verticalAlignment = CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(Dp40)
                                        .clip(CircleShape)
                                        .meverShimmer(true)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(Dp130)
                                        .height(Dp16)
                                        .clip(RoundedCornerShape(Dp4))
                                        .meverShimmer(true)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(Dp40)
                                    .clip(RoundedCornerShape(Dp8))
                                    .meverShimmer(true)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(Dp28))
                }
            }
        }
    }
}
