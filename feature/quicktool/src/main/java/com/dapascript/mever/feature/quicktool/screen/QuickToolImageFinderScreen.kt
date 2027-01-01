package com.dapascript.mever.feature.quicktool.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.Center
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.ColorFilter.Companion.tint
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.base.BaseScreen
import com.dapascript.mever.core.common.ui.attr.MeverTopBarAttr.TopBarArgs
import com.dapascript.mever.core.common.ui.component.MeverBannerAd
import com.dapascript.mever.core.common.ui.component.MeverDialog
import com.dapascript.mever.core.common.ui.component.MeverImage
import com.dapascript.mever.core.common.ui.component.MeverTextField
import com.dapascript.mever.core.common.ui.component.meverShimmer
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1160
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp160
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp3
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp32
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp64
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp18
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp32
import com.dapascript.mever.core.common.util.DeviceType.PHONE
import com.dapascript.mever.core.common.util.FadeSide.Bottom
import com.dapascript.mever.core.common.util.LocalDeviceType
import com.dapascript.mever.core.common.util.changeToCurrentDate
import com.dapascript.mever.core.common.util.fadingEdge
import com.dapascript.mever.core.common.util.onCustomClick
import com.dapascript.mever.core.common.util.state.collectAsStateValue
import com.dapascript.mever.core.navigation.helper.Navigator
import com.dapascript.mever.core.navigation.route.CollectionScreenRoute.CollectionContentDetailRoute
import com.dapascript.mever.core.navigation.route.CollectionScreenRoute.CollectionContentDetailRoute.Content
import com.dapascript.mever.core.navigation.route.CollectionScreenRoute.CollectionLandingRoute
import com.dapascript.mever.feature.quicktool.viewmodel.QuickToolImageFinderViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import java.lang.System.currentTimeMillis
import kotlin.time.Duration.Companion.seconds

@OptIn(FlowPreview::class)
@Composable
internal fun QuickToolImageFinderScreen(
    navigator: Navigator,
    viewModel: QuickToolImageFinderViewModel = hiltViewModel(),
) = with(viewModel) {
    val imageFinderState = imageFinderResponseState.collectAsStateValue()
    val isProActive = isProActive.collectAsStateValue()
    val context = LocalContext.current
    val deviceType = LocalDeviceType.current
    val gridState = rememberLazyStaggeredGridState()
    var errorMessage by remember { mutableStateOf("") }
    var lastQuery by rememberSaveable { mutableStateOf("") }
    var titleHeight by rememberSaveable { mutableIntStateOf(0) }
    var lastExpandedState by rememberSaveable { mutableStateOf(true) }
    val isExpanded = remember(gridState, titleHeight, contents, lastExpandedState) {
        derivedStateOf {
            if (titleHeight == 0) return@derivedStateOf true
            if (contents == null) return@derivedStateOf lastExpandedState

            val currentExpanded = gridState.firstVisibleItemIndex == 0 &&
                    gridState.firstVisibleItemScrollOffset < (titleHeight / 2)
            currentExpanded
        }
    }
    val showBottomFade by remember {
        derivedStateOf { gridState.canScrollForward }
    }
    val expanded by isExpanded

    BaseScreen(
        lockOrientation = deviceType == PHONE,
        topBarArgs = TopBarArgs(
            title = if (isExpanded.value.not()) stringResource(R.string.images_finder) else ""
        ),
        onBackHandler = { navigator.navigateBack() }
    ) {
        LaunchedEffect(expanded, contents) {
            if (contents != null) {
                lastExpandedState = expanded
            }
        }

        LaunchedEffect(gridState, titleHeight) {
            delay(1.seconds)
            snapshotFlow { gridState.isScrollInProgress }
                .distinctUntilChanged()
                .filter { it.not() }
                .collect {
                    if (titleHeight == 0 || gridState.firstVisibleItemIndex > 0) return@collect

                    val threshold = titleHeight / 2
                    val currentOffset = gridState.firstVisibleItemScrollOffset

                    if (currentOffset in 1 until titleHeight) {
                        val targetIndex = if (currentOffset < threshold) 0 else 1
                        gridState.animateScrollToItem(targetIndex)
                    }
                }
        }

        LaunchedEffect(navigator) {
            navigator.navResult.collect { url ->
                if (url is String) {
                    val timeStamp = changeToCurrentDate(currentTimeMillis())
                    val fileName = "MEVER_${timeStamp}.jpg"
                    startDownload(url, fileName)
                    navigator.navigate(CollectionLandingRoute)
                }
            }
        }

        LaunchedEffect(query) {
            snapshotFlow { query }
                .debounce(2.seconds)
                .map { it.trim() }
                .distinctUntilChanged()
                .collectLatest {
                    if (it.isNotEmpty() && lastQuery != it) {
                        lastQuery = it
                        getImageFinderSearch(it)
                    }
                }
        }

        LaunchedEffect(imageFinderState) {
            imageFinderState.handleUiState(
                onLoading = {
                    contents = null
                    errorMessage = ""
                },
                onSuccess = { contents = it },
                onFailed = {
                    contents = null
                    errorMessage = it.orEmpty()
                }
            )
        }

        MeverDialog(
            showDialog = errorMessage.isNotEmpty(),
            description = errorMessage,
            onClickPrimaryAction = {
                errorMessage = ""
                getImageFinderSearch(query.ifEmpty { randomQuery() })
            },
            onClickSecondaryAction = { navigator.navigateBack() }
        )

        val isPhone = deviceType == PHONE
        val horizontalPadding = if (isPhone) Dp24 else Dp32

        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = Dp64)
                    .fadingEdge(
                        side = Bottom,
                        isVisible = showBottomFade
                    ),
                horizontalAlignment = CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .then(
                            if (isPhone) Modifier.fillMaxWidth()
                            else Modifier
                                .widthIn(max = Dp1160)
                                .fillMaxWidth()
                        )
                        .onSizeChanged { titleHeight = it.height }
                ) {
                    Spacer(modifier = Modifier.height(Dp16))
                    AnimatedVisibility(
                        visible = expanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = horizontalPadding),
                            verticalArrangement = spacedBy(Dp8)
                        ) {
                            Text(
                                text = stringResource(R.string.images_finder),
                                style = typography.h2.copy(fontSize = Sp32),
                                color = colors.blackWhite
                            )
                            Text(
                                modifier = Modifier.padding(bottom = Dp24),
                                text = stringResource(R.string.images_finder_desc),
                                style = typography.body2,
                                color = colors.grayLightGray
                            )
                        }
                    }
                    MeverTextField(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPadding)
                            .background(colors.whiteDark),
                        context = context,
                        value = query,
                        hint = R.string.keyword_hint,
                        leadingContent = {
                            Icon(
                                modifier = Modifier
                                    .padding(horizontal = Dp16, vertical = Dp12)
                                    .size(Dp24),
                                painter = painterResource(R.drawable.ic_search),
                                contentDescription = "Search icon",
                                tint = colors.blackWhite
                            )
                        },
                        onValueChange = { query = it }
                    )
                    Spacer(modifier = Modifier.height(Dp24))
                }
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(Dp3),
                    thickness = Dp1,
                    color = colors.blackWhite.copy(alpha = 0.12f)
                )
                Spacer(modifier = Modifier.height(Dp1))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = TopCenter
                ) {
                    val gridModifier = if (isPhone) Modifier.fillMaxSize()
                    else Modifier
                        .widthIn(max = Dp1160)
                        .fillMaxSize()

                    contents?.let { result ->
                        if (result.isNotEmpty()) LazyVerticalStaggeredGrid(
                            modifier = gridModifier,
                            state = gridState,
                            columns = if (isPhone) StaggeredGridCells.Fixed(2)
                            else StaggeredGridCells.Adaptive(180.dp),
                            contentPadding = PaddingValues(
                                start = horizontalPadding,
                                end = horizontalPadding,
                                top = Dp24,
                                bottom = Dp160
                            ),
                            verticalItemSpacing = Dp16,
                            horizontalArrangement = spacedBy(Dp16)
                        ) {
                            itemsIndexed(
                                items = result,
                                key = { _, item -> item.id },
                                contentType = { _, _ -> "image_finder_item" }
                            ) { index, item ->
                                MeverImage(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(if (index % 3 == 0) 0.8f else if (index % 2 == 0) 1.2f else 1f)
                                        .clip(RoundedCornerShape(Dp8))
                                        .onCustomClick {
                                            navigator.navigate(
                                                route = CollectionContentDetailRoute(
                                                    contents = result.mapIndexed { contentIndex, contentEntity ->
                                                        Content(
                                                            id = contentIndex,
                                                            isDownloadable = true,
                                                            isPreview = true,
                                                            isVideo = false,
                                                            media = contentEntity.downloadUrl,
                                                            fileName = contentEntity.fileName
                                                        )
                                                    },
                                                    initialIndex = index
                                                )
                                            )
                                        },
                                    source = item.thumbnail
                                )
                            }
                        } else KeywordNotFoundComponent()
                    } ?: LazyVerticalGrid(
                        modifier = gridModifier.padding(horizontal = horizontalPadding),
                        columns = if (isPhone) GridCells.Fixed(2)
                        else GridCells.Adaptive(180.dp),
                        contentPadding = PaddingValues(vertical = Dp24),
                        verticalArrangement = spacedBy(Dp16),
                        horizontalArrangement = spacedBy(Dp16)
                    ) {
                        items(20) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(Dp8))
                                    .meverShimmer()
                            )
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

@Composable
private fun KeywordNotFoundComponent() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Center,
        horizontalAlignment = CenterHorizontally
    ) {
        Image(
            modifier = Modifier.size(Dp64),
            painter = painterResource(R.drawable.ic_clear),
            colorFilter = tint(colors.blackWhite.copy(0.4f)),
            contentDescription = null
        )
        Spacer(modifier = Modifier.height(Dp16))
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(R.string.no_result),
            textAlign = TextAlign.Center,
            style = typography.body1.copy(fontSize = Sp18),
            color = colors.blackWhite.copy(0.4f)
        )
    }
}