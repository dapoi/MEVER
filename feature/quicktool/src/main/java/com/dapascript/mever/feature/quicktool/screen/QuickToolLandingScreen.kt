package com.dapascript.mever.feature.quicktool.screen

import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.base.BaseScreen
import com.dapascript.mever.core.common.ui.attr.MeverTopBarAttr.TopBarArgs
import com.dapascript.mever.core.common.ui.component.MeverBannerAd
import com.dapascript.mever.core.common.ui.component.MeverFeatureCard
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1160
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp189
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp32
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp64
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp720
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp32
import com.dapascript.mever.core.common.util.DeviceType.PHONE
import com.dapascript.mever.core.common.util.FadeSide.Bottom
import com.dapascript.mever.core.common.util.LocalDeviceType
import com.dapascript.mever.core.common.util.fadingEdge
import com.dapascript.mever.core.common.util.isWideTablet
import com.dapascript.mever.core.common.util.state.collectAsStateValue
import com.dapascript.mever.core.navigation.helper.Navigator
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolLandingRoute
import com.dapascript.mever.feature.quicktool.viewmodel.QuickToolLandingViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

@Composable
internal fun QuickToolLandingScreen(
    navigator: Navigator,
    args: QuickToolLandingRoute,
    viewModel: QuickToolLandingViewModel = hiltViewModel(),
) = with(viewModel) {
    val deviceType = LocalDeviceType.current
    val isProActive = isProActive.collectAsStateValue()
    val listState = rememberLazyListState()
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

    BaseScreen(
        lockOrientation = deviceType == PHONE,
        topBarArgs = TopBarArgs(title = if (isCollapsed) stringResource(R.string.quick_tools) else ""),
        onBackHandler = { navigator.navigateBack() }
    ) {
        CompositionLocalProvider(LocalOverscrollFactory provides null) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isPhone = deviceType == PHONE
                val isWideTablet = isWideTablet(deviceType)
                val columns = when {
                    isWideTablet -> 3
                    isPhone.not() -> 2
                    else -> 1
                }
                val horizontalPadding = if (isPhone) Dp24 else Dp32
                val contentMaxWidth = if (isWideTablet) Dp1160 else Dp720
                val chunkedCards = remember(args.featureCards, columns) {
                    if (columns > 1) args.featureCards.chunked(columns) else emptyList()
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = Dp64)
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
                            contentPadding = PaddingValues(bottom = Dp189),
                            state = listState
                        ) {
                            item(key = "header", contentType = "header") {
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
                                        text = stringResource(R.string.quick_tools),
                                        style = typography.h2.copy(fontSize = Sp32),
                                        color = colors.blackWhite,
                                        modifier = Modifier.padding(horizontal = horizontalPadding)
                                    )
                                }
                            }
                            item(key = "header_spacer", contentType = "spacer") {
                                Spacer(modifier = Modifier.height(Dp24))
                            }
                            if (columns == 1) {
                                items(
                                    items = args.featureCards,
                                    key = { it.toolsType.name },
                                    contentType = { "feature_card" }
                                ) { data ->
                                    MeverFeatureCard(
                                        modifier = Modifier.padding(
                                            start = horizontalPadding,
                                            end = horizontalPadding,
                                            bottom = Dp16
                                        ),
                                        icon = data.icon,
                                        title = data.featureName,
                                        desc = data.featureDesc,
                                        cardColor = data.toolsType.getCardColor(),
                                        titleStyle = typography.bodyBold2,
                                        descStyle = typography.body3,
                                        showProBadge = data.toolsType.isPro && isProActive.not(),
                                        onClick = { navigator.navigate(data.toolsType.getRoute()) }
                                    )
                                }
                            } else {
                                items(
                                    items = chunkedCards,
                                    key = { row -> row.joinToString("_") { it.toolsType.name } },
                                    contentType = { "feature_card_row" }
                                ) { rowCards ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Max)
                                            .padding(
                                                start = horizontalPadding,
                                                end = horizontalPadding,
                                                bottom = Dp16
                                            ),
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
                                                titleStyle = typography.bodyBold2,
                                                descStyle = typography.body3,
                                                showProBadge = data.toolsType.isPro && isProActive.not(),
                                                onClick = { navigator.navigate(data.toolsType.getRoute()) }
                                            )
                                        }
                                        repeat(columns - rowCards.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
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
            }
        }
    }
}
