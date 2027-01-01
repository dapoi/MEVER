package com.dapascript.mever.feature.startup.screen

import android.content.pm.PackageManager.PERMISSION_GRANTED
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.Center
import androidx.compose.foundation.layout.Arrangement.Start
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.ColorFilter.Companion.tint
import androidx.compose.ui.layout.ContentScale.Companion.FillHeight
import androidx.compose.ui.layout.ContentScale.Companion.Fit
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.base.BaseScreen
import com.dapascript.mever.core.common.ui.attr.MeverButtonAttr.MeverButtonType.Filled
import com.dapascript.mever.core.common.ui.component.MeverButton
import com.dapascript.mever.core.common.ui.component.MeverPermissionHandler
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp28
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp32
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp40
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp48
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp52
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp6
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp64
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.ui.theme.MeverYellow
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp19
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp36
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp40
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp50
import com.dapascript.mever.core.common.util.DeviceType.PHONE
import com.dapascript.mever.core.common.util.LocalActivity
import com.dapascript.mever.core.common.util.LocalDeviceType
import com.dapascript.mever.core.common.util.getNotificationPermission
import com.dapascript.mever.core.common.util.getStoragePermission
import com.dapascript.mever.core.common.util.highlightText
import com.dapascript.mever.core.navigation.helper.Navigator
import com.dapascript.mever.core.navigation.route.HomeScreenRoute.HomeLandingRoute
import com.dapascript.mever.feature.startup.screen.attr.OnboardScreenAttr.OnboardPage
import com.dapascript.mever.feature.startup.viewmodel.OnboardViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
internal fun OnboardScreen(
    navigator: Navigator,
    viewModel: OnboardViewModel = hiltViewModel()
) = with(viewModel) {
    val deviceType = LocalDeviceType.current

    BaseScreen(
        hideDefaultTopBar = true,
        useStatusBarsPadding = false,
        lockOrientation = deviceType == PHONE,
        onBackHandler = { navigator.navigateBack() }
    ) {
        var checkPermissions by remember { mutableStateOf<List<String>>(emptyList()) }
        val activity = LocalActivity.current
        val context = LocalContext.current
        val pagerState = rememberPagerState(pageCount = { pages.size })
        val scope = rememberCoroutineScope()
        val onClickLaunch = remember(navigator, context, viewModel) {
            {
                setIsOnboarded(true)
                val permissions = getStoragePermission() + getNotificationPermission()
                if (permissions.any { context.checkSelfPermission(it) != PERMISSION_GRANTED }) {
                    checkPermissions = permissions
                } else navigator.navigateToHome()
            }
        }

        if (checkPermissions.isNotEmpty()) {
            MeverPermissionHandler(
                permissions = checkPermissions,
                onGranted = {
                    checkPermissions = emptyList()
                    navigator.navigateToHome()
                },
                onDenied = { _, _ ->
                    checkPermissions = emptyList()
                    navigator.navigateToHome()
                }
            )
        }

        BackHandler {
            if (pagerState.currentPage > 0) {
                scope.launch {
                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                }
            } else activity.finish()
        }

        CompositionLocalProvider(LocalOverscrollFactory provides null) {
            if (deviceType == PHONE) {
                OnboardPhoneContent(
                    pages = pages,
                    pagerState = pagerState,
                    scope = scope,
                    onClickLaunch = onClickLaunch
                )
            } else {
                OnboardTabletContent(
                    pages = pages,
                    pagerState = pagerState,
                    scope = scope,
                    onClickLaunch = onClickLaunch
                )
            }
        }
    }
}

@Composable
private fun OnboardPhoneContent(
    pages: List<OnboardPage>,
    pagerState: PagerState,
    scope: CoroutineScope,
    onClickLaunch: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = colors.whiteBlack)
    ) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { page ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Dp24)
            ) {
                AsyncImage(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.95f)
                        .padding(top = Dp64),
                    model = remember(pages[page].image, context) {
                        ImageRequest.Builder(context)
                            .data(pages[page].image)
                            .crossfade(true)
                            .build()
                    },
                    contentScale = FillHeight,
                    contentDescription = "Onboard Image ${page + 1}"
                )
                Spacer(modifier = Modifier.height(Dp24))
                DescriptionOnboardSection(
                    modifier = Modifier.fillMaxWidth(),
                    page = pages[page],
                    isLargeScreen = false
                )
                Spacer(modifier = Modifier.height(Dp24))
            }
        }
        OnboardFooterControls(
            pageCount = pages.size,
            pagerState = pagerState,
            scope = scope,
            onClickLaunch = onClickLaunch,
            isLargeScreen = false,
            indicatorArrangement = Center,
            modifier = Modifier
                .fillMaxWidth()
                .background(color = colors.whiteBlack)
                .padding(start = Dp24, end = Dp24, bottom = Dp16)
                .navigationBarsPadding()
        )
    }
}

@Composable
private fun OnboardTabletContent(
    pages: List<OnboardPage>,
    pagerState: PagerState,
    scope: CoroutineScope,
    onClickLaunch: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(color = colors.whiteBlack)
            .systemBarsPadding()
    ) {
        val isLandscapeSplit = maxWidth >= 840.dp || maxWidth > maxHeight

        if (isLandscapeSplit) {
            OnboardTabletLandscapeContent(
                pages = pages,
                pagerState = pagerState,
                scope = scope,
                onClickLaunch = onClickLaunch
            )
        } else {
            OnboardTabletPortraitContent(
                pages = pages,
                pagerState = pagerState,
                scope = scope,
                onClickLaunch = onClickLaunch
            )
        }
    }
}

@Composable
private fun OnboardTabletLandscapeContent(
    pages: List<OnboardPage>,
    pagerState: PagerState,
    scope: CoroutineScope,
    onClickLaunch: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Dp32, vertical = Dp24),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OnboardHeroVisualPane(
            pages = pages,
            pagerState = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
        Spacer(modifier = Modifier.width(Dp40))
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(vertical = Dp16)
            ) {
                OnboardTabletHeader(
                    pageCount = pages.size,
                    currentPageProvider = { pagerState.currentPage }
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Center
                ) {
                    Spacer(modifier = Modifier.height(Dp24))
                    OnboardAnimatedDescription(
                        pages = pages,
                        currentPageProvider = { pagerState.currentPage }
                    )
                    Spacer(modifier = Modifier.height(Dp24))
                }
                OnboardFooterControls(
                    pageCount = pages.size,
                    pagerState = pagerState,
                    scope = scope,
                    onClickLaunch = onClickLaunch,
                    isLargeScreen = true,
                    indicatorArrangement = Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun OnboardTabletPortraitContent(
    pages: List<OnboardPage>,
    pagerState: PagerState,
    scope: CoroutineScope,
    onClickLaunch: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Dp32, vertical = Dp24),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxWidth()
                .fillMaxHeight()
        ) {
            OnboardTabletHeader(
                pageCount = pages.size,
                currentPageProvider = { pagerState.currentPage }
            )
            Spacer(modifier = Modifier.height(Dp24))
            OnboardHeroVisualPane(
                pages = pages,
                pagerState = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            Spacer(modifier = Modifier.height(Dp32))
            OnboardAnimatedDescription(
                pages = pages,
                currentPageProvider = { pagerState.currentPage }
            )
            Spacer(modifier = Modifier.height(Dp32))
            OnboardFooterControls(
                pageCount = pages.size,
                pagerState = pagerState,
                scope = scope,
                onClickLaunch = onClickLaunch,
                isLargeScreen = true,
                indicatorArrangement = Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun OnboardHeroVisualPane(
    pages: List<OnboardPage>,
    pagerState: PagerState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(Dp32))
            .background(color = colors.lightSoftPurpleDarkPurple),
        contentAlignment = Alignment.Center
    ) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Dp32),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = remember(pages[page].image, context) {
                        ImageRequest.Builder(context)
                            .data(pages[page].image)
                            .crossfade(false)
                            .build()
                    },
                    contentScale = Fit,
                    contentDescription = "Onboard Image ${page + 1}"
                )
            }
        }
    }
}

@Composable
private fun OnboardTabletHeader(
    pageCount: Int,
    currentPageProvider: () -> Int,
    modifier: Modifier = Modifier
) {
    val currentPage = currentPageProvider()

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            modifier = Modifier.height(Dp28),
            painter = painterResource(R.drawable.ic_mever),
            colorFilter = tint(colors.purpleSoftPurple),
            contentDescription = "Logo Mever"
        )
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(color = colors.lightPurpleDarkPurple)
                .padding(horizontal = Dp16, vertical = Dp6)
        ) {
            Text(
                text = "${currentPage + 1} / $pageCount",
                style = typography.label2,
                color = colors.purpleSoftPurple
            )
        }
    }
}

@Composable
private fun OnboardAnimatedDescription(
    pages: List<OnboardPage>,
    currentPageProvider: () -> Int,
    modifier: Modifier = Modifier
) {
    val currentPage = currentPageProvider()

    AnimatedContent(
        modifier = modifier.fillMaxWidth(),
        targetState = currentPage,
        transitionSpec = {
            (fadeIn(animationSpec = tween(250)) + slideInVertically(
                animationSpec = tween(250),
                initialOffsetY = { it / 12 }
            )) togetherWith fadeOut(animationSpec = tween(180))
        },
        label = "OnboardDescriptionTransition"
    ) { pageIndex ->
        DescriptionOnboardSection(
            modifier = Modifier.fillMaxWidth(),
            page = pages[pageIndex],
            isLargeScreen = true
        )
    }
}

@Composable
private fun OnboardFooterControls(
    pageCount: Int,
    pagerState: PagerState,
    scope: CoroutineScope,
    onClickLaunch: () -> Unit,
    isLargeScreen: Boolean,
    indicatorArrangement: Arrangement.Horizontal,
    modifier: Modifier = Modifier
) {
    val isLastPage by remember(pagerState, pageCount) {
        derivedStateOf { pagerState.currentPage == pageCount - 1 }
    }
    val onClickNext = remember(pagerState, pageCount, scope, onClickLaunch) {
        {
            if (pagerState.currentPage < pageCount - 1) {
                scope.launch {
                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                }
            } else {
                onClickLaunch()
            }
            Unit
        }
    }

    Column(modifier = modifier) {
        PagerIndicator(
            pageCount = pageCount,
            currentPageProvider = { pagerState.currentPage },
            horizontalArrangement = indicatorArrangement,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Dp24)
        )
        ButtonOnboardSection(
            isLastPage = isLastPage,
            isLargeScreen = isLargeScreen,
            onClickNext = onClickNext,
            onClickLaunch = onClickLaunch
        )
    }
}

@Composable
private fun PagerIndicator(
    pageCount: Int,
    currentPageProvider: () -> Int,
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Center
) {
    val currentPage = currentPageProvider()

    Row(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement
    ) {
        repeat(pageCount) { index ->
            val isSelected = currentPage == index
            val width by animateDpAsState(
                targetValue = if (isSelected) Dp24 else Dp8,
                animationSpec = tween(durationMillis = 300),
                label = "indicator_size"
            )
            val alphaState = animateFloatAsState(
                targetValue = if (isSelected) 1f else 0.3f,
                animationSpec = tween(durationMillis = 300),
                label = "indicator_alpha"
            )
            val activeColor = colors.alwaysPurple
            val inactiveColor = colors.grayLightGray

            Box(
                modifier = Modifier
                    .padding(end = if (horizontalArrangement == Start) Dp12 else Dp6, start = if (horizontalArrangement == Start) 0.dp else Dp6)
                    .size(width = width, height = Dp8)
                    .drawBehind {
                        val radius = size.height / 2f
                        drawRoundRect(
                            color = if (isSelected) activeColor else inactiveColor.copy(alpha = alphaState.value),
                            cornerRadius = CornerRadius(radius, radius)
                        )
                    }
            )
        }
    }
}

@Composable
private fun DescriptionOnboardSection(
    page: OnboardPage,
    isLargeScreen: Boolean,
    modifier: Modifier = Modifier
) {
    val highlightColor = colors.alwaysPurple
    val highlightedTitle = remember(page.title, page.highlightedText, highlightColor) {
        highlightText(
            text = page.title,
            target = page.highlightedText,
            color = highlightColor
        )
    }
    val titleStyle = if (isLargeScreen) {
        typography.h2.copy(fontSize = Sp40, lineHeight = Sp50)
    } else {
        typography.h2.copy(fontSize = Sp36, lineHeight = Sp50)
    }

    Column(modifier = modifier) {
        Text(
            text = page.subtitle,
            style = if (isLargeScreen) typography.body1 else typography.body2,
            color = colors.grayLightGray
        )
        Spacer(modifier = Modifier.height(if (isLargeScreen) Dp12 else Dp8))
        Text(
            text = highlightedTitle,
            color = colors.blackWhite,
            style = titleStyle
        )
        Spacer(modifier = Modifier.height(if (isLargeScreen) Dp16 else Dp8))
        Text(
            text = page.description,
            style = if (isLargeScreen) typography.body1 else typography.body2,
            color = colors.grayLightGray
        )
    }
}

@Composable
private fun ButtonOnboardSection(
    isLastPage: Boolean,
    isLargeScreen: Boolean,
    onClickNext: () -> Unit,
    onClickLaunch: () -> Unit
) = MeverButton(
    modifier = Modifier
        .fillMaxWidth()
        .height(if (isLargeScreen) 56.dp else Dp52),
    title = if (isLastPage) stringResource(R.string.lets_start)
    else stringResource(R.string.next),
    buttonType = Filled(
        backgroundColor = colors.alwaysPurple,
        contentColor = colors.alwaysWhiteBlack
    ),
    shape = RoundedCornerShape(Dp48),
    interval = 100L,
    textSize = Sp19,
    trailingIcon = painterResource(R.drawable.ic_arrow_started),
    trailingIconTint = MeverYellow,
    onClick = if (isLastPage) onClickLaunch else onClickNext
)

private fun Navigator.navigateToHome() {
    navigate(
        route = HomeLandingRoute,
        isClearBackStacks = true
    )
}
