package com.dapascript.mever.feature.home.screen

import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Alignment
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
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp189
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp64
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp32
import com.dapascript.mever.core.common.util.FadeSide.Bottom
import com.dapascript.mever.core.common.util.fadingEdge
import com.dapascript.mever.core.common.util.state.collectAsStateValue
import com.dapascript.mever.core.navigation.helper.Navigator
import com.dapascript.mever.core.navigation.route.HomeScreenRoute.HomeQuickToolsRoute
import com.dapascript.mever.feature.home.screen.attr.HomeLandingScreenAttr.getCardColor
import com.dapascript.mever.feature.home.screen.attr.HomeLandingScreenAttr.getRoute
import com.dapascript.mever.feature.home.viewmodel.HomeLandingViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

@Composable
internal fun HomeQuickToolsScreen(
    navigator: Navigator,
    args: HomeQuickToolsRoute,
    viewModel: HomeLandingViewModel = hiltViewModel(),
) = with(viewModel) {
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
        topBarArgs = TopBarArgs(title = if (isCollapsed) stringResource(R.string.quick_tools) else ""),
        onBackHandler = { navigator.navigateBack() }
    ) {
        CompositionLocalProvider(LocalOverscrollFactory provides null) {
            Box(modifier = Modifier.fillMaxSize()) {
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
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(bottom = Dp189),
                        state = listState
                    ) {
                        item {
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
                                    modifier = Modifier.padding(horizontal = Dp24)
                                )
                                Spacer(modifier = Modifier.height(Dp24))
                            }
                        }
                        items(items = args.featureCards) { data ->
                            MeverFeatureCard(
                                modifier = Modifier.padding(
                                    start = Dp24,
                                    end = Dp24,
                                    bottom = Dp16
                                ),
                                icon = data.icon,
                                title = data.featureName,
                                desc = data.featureDesc,
                                cardColor = data.toolsType.getCardColor(),
                                titleStyle = typography.bodyBold2,
                                descStyle = typography.body3,
                                onClick = { navigator.navigate(data.toolsType.getRoute()) }
                            )
                        }
                    }
                }
                MeverBannerAd(
                    isProActive = isProActive,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                )
            }
        }
    }
}
