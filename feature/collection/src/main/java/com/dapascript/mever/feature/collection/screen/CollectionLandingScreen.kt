package com.dapascript.mever.feature.collection.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle.State.RESUMED
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.base.BaseScreen
import com.dapascript.mever.core.common.ui.attr.MeverButtonAttr.MeverButtonType.Filled
import com.dapascript.mever.core.common.ui.attr.MeverButtonAttr.MeverButtonType.Outlined
import com.dapascript.mever.core.common.ui.attr.MeverCardAttr.MeverCardArgs
import com.dapascript.mever.core.common.ui.attr.MeverIconAttr.getPlatformIcon
import com.dapascript.mever.core.common.ui.attr.MeverTopBarAttr.ActionMenu
import com.dapascript.mever.core.common.ui.attr.MeverTopBarAttr.TopBarArgs
import com.dapascript.mever.core.common.ui.component.MeverButton
import com.dapascript.mever.core.common.ui.component.MeverCard
import com.dapascript.mever.core.common.ui.component.MeverCardShimmer
import com.dapascript.mever.core.common.ui.component.MeverDialog
import com.dapascript.mever.core.common.ui.component.MeverEmptyItem
import com.dapascript.mever.core.common.ui.component.MeverPopupDropDownMenu
import com.dapascript.mever.core.common.ui.component.MeverSnackbar
import com.dapascript.mever.core.common.ui.component.meverShimmer
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1160
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp3
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp32
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp48
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp5
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp64
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp720
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp80
import com.dapascript.mever.core.common.ui.theme.MeverRed
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp32
import com.dapascript.mever.core.common.util.DeviceType.PHONE
import com.dapascript.mever.core.common.util.FadeSide.Bottom
import com.dapascript.mever.core.common.util.LocalDeviceType
import com.dapascript.mever.core.common.util.isWideTablet
import com.dapascript.mever.core.common.util.PlatformType
import com.dapascript.mever.core.common.util.PlatformType.ALL
import com.dapascript.mever.core.common.util.PlatformType.ART
import com.dapascript.mever.core.common.util.PlatformType.EXPLORE
import com.dapascript.mever.core.common.util.fadingEdge
import com.dapascript.mever.core.common.util.isMusic
import com.dapascript.mever.core.common.util.isVideo
import com.dapascript.mever.core.common.util.navigateToMusic
import com.dapascript.mever.core.common.util.shareContent
import com.dapascript.mever.core.common.util.state.collectAsStateValue
import com.dapascript.mever.core.common.util.syncFileToGallery
import com.dapascript.mever.core.navigation.helper.Navigator
import com.dapascript.mever.core.navigation.route.CollectionScreenRoute.CollectionContentDetailRoute
import com.dapascript.mever.core.navigation.route.CollectionScreenRoute.CollectionContentDetailRoute.Content
import com.dapascript.mever.feature.collection.screen.attr.CollectionLandingScreenAttr.CollectionActionMenu
import com.dapascript.mever.feature.collection.screen.attr.CollectionLandingScreenAttr.CollectionActionMenu.DELETE_ALL
import com.dapascript.mever.feature.collection.screen.attr.CollectionLandingScreenAttr.CollectionActionMenu.DELETE_SELECTED
import com.dapascript.mever.feature.collection.screen.attr.CollectionLandingScreenAttr.CollectionActionMenu.HIDE_FILTER
import com.dapascript.mever.feature.collection.screen.attr.CollectionLandingScreenAttr.CollectionActionMenu.MORE
import com.dapascript.mever.feature.collection.screen.attr.CollectionLandingScreenAttr.CollectionActionMenu.PAUSE_ALL
import com.dapascript.mever.feature.collection.screen.attr.CollectionLandingScreenAttr.CollectionActionMenu.RESUME_ALL
import com.dapascript.mever.feature.collection.screen.attr.CollectionLandingScreenAttr.CollectionActionMenu.SELECT_ALL
import com.dapascript.mever.feature.collection.screen.attr.CollectionLandingScreenAttr.CollectionActionMenu.SELECT_FILES
import com.dapascript.mever.feature.collection.screen.attr.CollectionLandingScreenAttr.CollectionActionMenu.SHARE_SELECTED
import com.dapascript.mever.feature.collection.screen.attr.CollectionLandingScreenAttr.CollectionActionMenu.SHOW_FILTER
import com.dapascript.mever.feature.collection.viewmodel.CollectionLandingViewModel
import com.dapascript.mever.feature.collection.viewmodel.CollectionLandingViewModel.Companion.INITIAL_PAGE_SIZE
import com.dapascript.mever.feature.collection.viewmodel.CollectionLandingViewModel.Companion.PAGE_SIZE
import com.ketch.DownloadModel
import com.ketch.Status.FAILED
import com.ketch.Status.PAUSED
import com.ketch.Status.PROGRESS
import com.ketch.Status.SUCCESS
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import com.dapascript.mever.feature.collection.screen.attr.CollectionLandingScreenAttr.FilterChipShape
import com.dapascript.mever.feature.collection.screen.attr.CollectionLandingScreenAttr.ListBottomContentPadding
import com.dapascript.mever.feature.collection.screen.attr.CollectionLandingScreenAttr.PhoneShimmerPadding
import com.dapascript.mever.feature.collection.screen.attr.CollectionLandingScreenAttr.TabletCardVerticalPadding
import kotlinx.coroutines.launch
import java.io.File
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun CollectionLandingScreen(
    navigator: Navigator,
    viewModel: CollectionLandingViewModel = hiltViewModel()
) = with(viewModel) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val deviceType = LocalDeviceType.current
    val selectedFilter = selectedFilter.collectAsStateValue()
    val filteredDownloads = filteredDownloads.collectAsStateValue()
    val paginatedDownloads = paginatedDownloads.collectAsStateValue()
    val canLoadMore = canLoadMore.collectAsStateValue()
    val isLoadingMore = isLoadingMore.collectAsStateValue()
    val isInitialLoading = isInitialLoading.collectAsStateValue()
    val isFilterLoading = isFilterLoading.collectAsStateValue()
    val allDownloads = downloadList.collectAsStateValue()
    val isAnyDownloadActive = isAnyDownloadActive.collectAsStateValue()
    val platformTypes = platformTypes.collectAsStateValue()
    val selectedItems = selectedItems.collectAsStateValue()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val lifecycleOwner = rememberUpdatedState(LocalLifecycleOwner.current)
    var showSelector by remember { mutableStateOf(false) }
    var showFailedDialog by remember { mutableStateOf<Int?>(null) }
    var showDeleteDialog by remember { mutableStateOf<List<Int>?>(null) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var showDropDownMenu by remember { mutableStateOf(false) }
    var isSelectedAll by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf("") }
    var contentId by remember { mutableStateOf<Int?>(null) }
    var showFilter by rememberSaveable { mutableStateOf(true) }
    var titleHeight by rememberSaveable { mutableIntStateOf(0) }
    val syncedItems = remember { mutableSetOf<Int>() }
    val isExpanded = remember(listState, titleHeight, showSelector, isInitialLoading, filteredDownloads) {
        derivedStateOf {
            if (isInitialLoading || filteredDownloads == null || titleHeight == 0) return@derivedStateOf true
            listState.firstVisibleItemIndex < 1 &&
                    listState.firstVisibleItemScrollOffset < titleHeight / 2 &&
                    showSelector.not()
        }
    }
    val showActionMenu = isInitialLoading.not() && filteredDownloads.orEmpty().size > 1
    val actionMenus = remember(showActionMenu, context) {
        if (showActionMenu) {
            listOf(
                ActionMenu(
                    icon = R.drawable.ic_more,
                    nameIcon = MORE.getText(context),
                    onClickActionMenu = { showDropDownMenu = showDropDownMenu.not() }
                )
            )
        } else emptyList()
    }

    BaseScreen(
        lockOrientation = deviceType == PHONE,
        topBarArgs = TopBarArgs(
            actionMenus = actionMenus,
            title = when {
                showSelector -> stringResource(R.string.total_item_selected, selectedItems.size)
                isExpanded.value.not() && filteredDownloads.isNullOrEmpty().not() -> stringResource(
                    R.string.collection
                )

                else -> ""
            },
            isCenterTitle = showSelector.not(),
            iconBack = if (showSelector) R.drawable.ic_clear else null
        ),
        onBackHandler = {
            if (showSelector) {
                showSelector = false
                showDropDownMenu = false
                clearSelection()
            } else navigator.navigateBack()
        }
    ) {
        LaunchedEffect(lifecycleOwner.value) {
            lifecycleOwner.value.lifecycle.repeatOnLifecycle(RESUMED) {
                refreshDatabase()
            }
        }

        LaunchedEffect(listState, titleHeight) {
            delay(500.milliseconds)
            snapshotFlow { listState.isScrollInProgress }
                .distinctUntilChanged()
                .filter { it.not() }
                .collect {
                    if (titleHeight == 0 || listState.firstVisibleItemIndex > 0) return@collect

                    val threshold = titleHeight / 2
                    val currentOffset = listState.firstVisibleItemScrollOffset

                    if (currentOffset in 1 until titleHeight) {
                        val targetIndex = if (currentOffset < threshold) 0 else 1
                        listState.animateScrollToItem(targetIndex)
                    }
                }
        }

        LaunchedEffect(navigator) {
            navigator.navResult.collect { data ->
                if (data is Int) delete(data)
            }
        }

        LaunchedEffect(allDownloads) {
            allDownloads
                ?.filter { it.status == SUCCESS && it.id !in syncedItems }
                ?.forEach {
                    syncFileToGallery(context, File(it.path))
                    syncedItems.add(it.id)
                }
        }

        LaunchedEffect(selectedFilter, filteredDownloads) {
            if (selectedFilter != ALL && filteredDownloads?.isEmpty() == true) updateFilter(ALL)
        }

        BackHandler(showSelector) {
            showSelector = false
            showDropDownMenu = false
            clearSelection()
        }

        val dropDownItems = remember(
            showDropDownMenu,
            showSelector,
            selectedItems,
            filteredDownloads,
            allDownloads,
            isAnyDownloadActive,
            showFilter,
            platformTypes
        ) {
            if (showDropDownMenu.not()) emptyList()
            else CollectionActionMenu.entries.filter { menu ->
                when (menu) {
                    SELECT_ALL -> showSelector && selectedItems.size != filteredDownloads?.size
                    SELECT_FILES -> allDownloads.isNullOrEmpty()
                        .not() && showSelector.not() && isAnyDownloadActive.not()

                    DELETE_ALL -> allDownloads.isNullOrEmpty().not() && showSelector.not()
                    DELETE_SELECTED -> selectedItems.isNotEmpty()
                    SHARE_SELECTED -> selectedItems.isNotEmpty()
                    PAUSE_ALL -> allDownloads?.any { model ->
                        model.status == PROGRESS
                    } == true

                    RESUME_ALL -> allDownloads?.any { model ->
                        model.progress < model.total && model.status == PAUSED
                    } == true

                    HIDE_FILTER -> showFilter && platformTypes.size > 1 && showSelector.not()
                    SHOW_FILTER -> showFilter.not() && showSelector.not()
                    else -> false
                }
            }
        }

        MeverPopupDropDownMenu(
            modifier = Modifier.padding(top = Dp64, end = if (deviceType == PHONE) Dp24 else Dp32),
            listDropDown = dropDownItems,
            label = { it.getText(context) },
            showDropDownMenu = showDropDownMenu,
            backgroundColor = colors.whiteDarkGray,
            onDismissDropDownMenu = {
                if (isSelectedAll) isSelectedAll = false
                else showDropDownMenu = it
            },
            onClick = { menu ->
                when (menu) {
                    SELECT_ALL -> {
                        toggleSelectionAll(filteredDownloads.orEmpty())
                        isSelectedAll = true
                    }

                    SELECT_FILES -> {
                        showSelector = true
                        showDropDownMenu = false
                    }

                    DELETE_ALL -> showDeleteAllDialog = true
                    DELETE_SELECTED -> {
                        showDeleteDialog = selectedItems.map { it.id }
                        isSelectedAll = false
                    }

                    SHARE_SELECTED -> {
                        shareContent(
                            context = context,
                            files = selectedItems.map { File(it.path) }
                        )
                        isSelectedAll = false
                    }

                    PAUSE_ALL -> pauseAllDownloads()
                    HIDE_FILTER -> showFilter = false
                    SHOW_FILTER -> showFilter = true
                    else -> allDownloads?.filter { model -> model.status == PAUSED }?.forEach {
                        resumeDownload(it.id)
                    }
                }
            }
        )

        val onClickCardAction: (DownloadModel) -> Unit = remember(filteredDownloads, context, navigator) {
            { model ->
                with(model) {
                    when (status) {
                        SUCCESS -> {
                            if (isMusic(model.fileName).not()) {
                                val mediaItems = filteredDownloads
                                    ?.filterNot { isMusic(it.fileName) || it.status != SUCCESS }
                                    .orEmpty()
                                navigator.navigate(
                                    CollectionContentDetailRoute(
                                        contents = mediaItems.map {
                                            Content(
                                                id = it.id,
                                                isVideo = isVideo(it.path),
                                                media = it.path,
                                                fileName = it.fileName
                                            )
                                        },
                                        initialIndex = mediaItems.indexOfFirst { it.id == id }.coerceAtLeast(0)
                                    )
                                )
                            } else {
                                navigateToMusic(
                                    context = context,
                                    file = File(path)
                                )
                            }
                        }

                        FAILED -> showFailedDialog = id
                        PAUSED -> resumeDownload(id)
                        else -> {
                            if (total <= 0L) {
                                snackbarMessage = resources.getString(R.string.cannot_pause_large_file)
                                contentId = id
                            } else pauseDownload(id)
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isInitialLoading.not() && filteredDownloads != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            CollectionContentSection(
                selectedFilter = selectedFilter,
                listState = listState,
                showSelector = showSelector,
                selectedItems = selectedItems,
                platformTypes = if (showFilter) platformTypes else emptyList(),
                filteredDownloads = paginatedDownloads,
                canLoadMore = canLoadMore,
                isLoadingMore = isLoadingMore,
                isFilterLoading = isFilterLoading,
                onLoadMore = { loadNextPage() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = Dp64)
                    .fadingEdge(
                        side = Bottom,
                        isVisible = true
                    ),
                isExpanded = { isExpanded.value },
                onClickFilter = {
                    scope.launch {
                        listState.scrollToItem(0)
                        if (listState.firstVisibleItemIndex == 0) updateFilter(it)
                    }
                },
                onClickCard = onClickCardAction,
                onClickDelete = { showDeleteDialog = listOf(it.id) },
                onClickLong = {
                    when {
                        showSelector -> {
                            showSelector = false
                            clearSelection()
                        }

                        filteredDownloads.orEmpty().size > 1 && isAnyDownloadActive.not() -> {
                            showSelector = showSelector.not()
                            toggleSelection(it)
                        }

                        else -> showDeleteDialog = listOf(it.id)
                    }
                },
                onClickShare = {
                    shareContent(
                        context = context,
                        contentPath = it.path
                    )
                },
                onClickSelectedItem = { toggleSelection(it) },
                onSetTitleHeight = { titleHeight = it }
            )
        }

        if (isInitialLoading || filteredDownloads == null) {
            val initialShimmerCount = if (filteredDownloads.isNullOrEmpty()) {
                PAGE_SIZE
            } else filteredDownloads.size.coerceAtMost(INITIAL_PAGE_SIZE)
            CollectionShimmer(
                filterCount = platformTypes.size,
                itemCount = initialShimmerCount
            )
        }

        MeverDialog(
            showDialog = showDeleteAllDialog,
            image = null,
            title = stringResource(R.string.delete_all_title),
            description = stringResource(R.string.delete_all_desc),
            primaryActionLabel = stringResource(R.string.delete_button),
            onClickPrimaryAction = {
                scope.launch { listState.scrollToItem(0) }
                deleteAll()
                showDeleteAllDialog = false
            },
            onClickSecondaryAction = { showDeleteAllDialog = false }
        )

        showDeleteDialog?.let { ids ->
            MeverDialog(
                showDialog = true,
                image = null,
                title = stringResource(R.string.delete_title),
                description = stringResource(R.string.delete_desc),
                primaryActionLabel = stringResource(R.string.delete_button),
                onClickPrimaryAction = {
                    deleteItems(ids)
                    showDeleteDialog = null
                    showSelector = false
                    clearSelection()
                },
                onClickSecondaryAction = { showDeleteDialog = null }
            )
        }

        showFailedDialog?.let { id ->
            MeverDialog(
                showDialog = true,
                title = stringResource(R.string.download_failed_title),
                description = stringResource(R.string.download_failed_desc),
                primaryActionLabel = stringResource(R.string.delete_button),
                secondaryActionLabel = stringResource(R.string.retry),
                onDismiss = { showFailedDialog = null },
                onClickPrimaryAction = {
                    delete(id)
                    showFailedDialog = null
                },
                onClickSecondaryAction = {
                    retryDownload(id)
                    showFailedDialog = null
                }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = Dp24, end = Dp24, bottom = Dp48)
                .navigationBarsPadding(),
            contentAlignment = BottomCenter
        ) {
            MeverSnackbar(
                message = snackbarMessage,
                actionMessage = stringResource(R.string.cancel),
                snackbarColor = MeverRed,
                onClickSnackbarAction = { delete(contentId ?: 0) },
                onClearSnackbar = { snackbarMessage = "" }
            )
        }
    }
}

@Composable
private fun CollectionContentSection(
    selectedFilter: PlatformType,
    listState: LazyListState,
    showSelector: Boolean,
    selectedItems: Set<DownloadModel>,
    platformTypes: List<PlatformType>,
    filteredDownloads: List<DownloadModel>?,
    modifier: Modifier = Modifier,
    canLoadMore: Boolean = false,
    isLoadingMore: Boolean = false,
    isFilterLoading: Boolean = false,
    onLoadMore: () -> Unit = {},
    isExpanded: () -> Boolean,
    onClickFilter: (PlatformType) -> Unit,
    onClickCard: (DownloadModel) -> Unit,
    onClickDelete: (DownloadModel) -> Unit,
    onClickLong: (DownloadModel) -> Unit,
    onClickShare: (DownloadModel) -> Unit,
    onClickSelectedItem: (DownloadModel) -> Unit,
    onSetTitleHeight: (Int) -> Unit
) {
    val deviceType = LocalDeviceType.current
    val shouldLoadMore = remember(listState, canLoadMore, isLoadingMore, isFilterLoading) {
        derivedStateOf {
            if (canLoadMore.not() || isLoadingMore || isFilterLoading) return@derivedStateOf false
            val totalItems = listState.layoutInfo.totalItemsCount
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val threshold = (totalItems - 5).coerceAtLeast(0)
            totalItems > 0 && lastVisibleItem >= threshold
        }
    }

    LaunchedEffect(shouldLoadMore) {
        snapshotFlow { shouldLoadMore.value }
            .distinctUntilChanged()
            .filter { it }
            .collect { onLoadMore() }
    }

    val filterShimmerCount = remember(filteredDownloads) {
        if (filteredDownloads.isNullOrEmpty()) {
            INITIAL_PAGE_SIZE
        } else {
            filteredDownloads.size.coerceAtMost(INITIAL_PAGE_SIZE)
        }
    }

    CompositionLocalProvider(LocalOverscrollFactory provides null) {
        val headerScroll = rememberScrollState()

        filteredDownloads?.let {
            if (filteredDownloads.isNotEmpty()) {
                if (deviceType == PHONE) {
                    LazyColumn(
                        modifier = modifier,
                        state = listState,
                        contentPadding = ListBottomContentPadding
                    ) {
                        if (showSelector.not()) {
                            item(key = "collection_title", contentType = "title") {
                                Text(
                                    text = stringResource(R.string.collection),
                                    style = typography.h2.copy(fontSize = Sp32),
                                    color = colors.blackWhite,
                                    modifier = Modifier
                                        .padding(top = Dp16, start = Dp24, end = Dp24)
                                        .onSizeChanged { onSetTitleHeight(it.height) }
                                )
                            }
                        }
                        stickyHeader(key = "collection_filters", contentType = "filters") {
                            if (platformTypes.size > 1 && showSelector.not()) {
                                FilterContent(
                                    modifier = Modifier
                                        .background(colors.whiteDark)
                                        .fillMaxWidth()
                                        .horizontalScroll(headerScroll)
                                        .padding(
                                            start = Dp24,
                                            end = Dp24,
                                            top = Dp16,
                                            bottom = Dp24
                                        ),
                                    platformTypes = platformTypes,
                                    selectedFilter = selectedFilter
                                ) { filter -> onClickFilter(filter) }
                            }
                            if (isExpanded().not()) {
                                HorizontalDivider(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(Dp3),
                                    thickness = Dp1,
                                    color = colors.blackWhite.copy(alpha = 0.12f)
                                )
                            }
                        }
                        if (isFilterLoading) {
                            items(
                                count = filterShimmerCount,
                                key = { "filter_loading_indicator_$it" },
                                contentType = { "shimmer" }
                            ) {
                                MeverCardShimmer(
                                    modifier = Modifier.fillMaxWidth(),
                                    paddingValues = PhoneShimmerPadding
                                )
                            }
                        } else {
                            items(
                                items = filteredDownloads,
                                key = { it.id },
                                contentType = { it.status.name }
                            ) {
                                MeverCard(
                                    modifier = Modifier.animateItem(),
                                    showSelector = showSelector,
                                    isSelected = it in selectedItems,
                                    cardArgs = MeverCardArgs(
                                        source = it.url,
                                        tag = it.tag,
                                        fileName = it.fileName,
                                        status = it.status,
                                        progress = it.progress,
                                        total = it.total,
                                        path = it.path,
                                        urlThumbnail = it.metaData,
                                        icon = getPlatformIcon(it.tag),
                                        iconShadowColor = colors.purpleTransparent,
                                        iconBackgroundColor = colors.whiteDark,
                                        iconSize = Dp24,
                                        iconPadding = Dp5
                                    ),
                                    onClickCard = { onClickCard(it) },
                                    onClickDelete = { onClickDelete(it) },
                                    onClickLong = { onClickLong(it) },
                                    onClickShare = { onClickShare(it) },
                                    onClickSelectedItem = { onClickSelectedItem(it) }
                                )
                            }
                        }
                        if (canLoadMore || isLoadingMore) {
                            items(
                                count = 5,
                                key = { "load_more_indicator_$it" },
                                contentType = { "shimmer" }
                            ) {
                                MeverCardShimmer(
                                    modifier = Modifier.fillMaxWidth(),
                                    paddingValues = PhoneShimmerPadding
                                )
                            }
                        }
                    }
                } else {
                    BoxWithConstraints(
                        modifier = modifier,
                        contentAlignment = TopCenter
                    ) {
                        val isWideTablet = isWideTablet(deviceType)
                        val contentMaxWidth = if (isWideTablet) Dp1160 else Dp720
                        val effectiveColumns = if (isWideTablet && filteredDownloads.size > 1) 2 else 1
                        val chunkedDownloads = remember(filteredDownloads, effectiveColumns) {
                            if (effectiveColumns > 1) filteredDownloads.chunked(effectiveColumns)
                            else emptyList()
                        }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxHeight()
                                .widthIn(max = contentMaxWidth)
                                .fillMaxWidth(),
                            state = listState,
                            contentPadding = ListBottomContentPadding
                        ) {
                            if (showSelector.not()) {
                                item(key = "collection_title", contentType = "title") {
                                    Text(
                                        text = stringResource(R.string.collection),
                                        style = typography.h2.copy(fontSize = Sp32),
                                        color = colors.blackWhite,
                                        modifier = Modifier
                                            .padding(top = Dp16, start = Dp32, end = Dp32)
                                            .onSizeChanged { onSetTitleHeight(it.height) }
                                    )
                                }
                            }
                            stickyHeader(key = "collection_filters", contentType = "filters") {
                                if (platformTypes.size > 1 && showSelector.not()) {
                                    FilterContent(
                                        modifier = Modifier
                                            .background(colors.whiteDark)
                                            .fillMaxWidth()
                                            .horizontalScroll(headerScroll)
                                            .padding(
                                                start = Dp32,
                                                end = Dp32,
                                                top = Dp16,
                                                bottom = Dp24
                                            ),
                                        platformTypes = platformTypes,
                                        selectedFilter = selectedFilter
                                    ) { filter -> onClickFilter(filter) }
                                }
                                if (isExpanded().not()) {
                                    HorizontalDivider(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .shadow(Dp3),
                                        thickness = Dp1,
                                        color = colors.blackWhite.copy(alpha = 0.12f)
                                    )
                                }
                            }
                            if (isFilterLoading) {
                                val useTwoColumns = isWideTablet && filterShimmerCount > 1
                                val shimmerRows = if (useTwoColumns) (filterShimmerCount + 1) / 2 else filterShimmerCount
                                items(
                                    count = shimmerRows,
                                    key = { "filter_loading_indicator_$it" },
                                    contentType = { "tablet_shimmer" }
                                ) { rowIndex ->
                                    val itemsInRow = if (useTwoColumns) {
                                        (filterShimmerCount - rowIndex * 2).coerceIn(1, 2)
                                    } else 1
                                    TabletShimmerRow(
                                        isTwoColumn = useTwoColumns,
                                        itemsInRow = itemsInRow
                                    )
                                }
                            } else if (effectiveColumns > 1) {
                                items(
                                    items = chunkedDownloads,
                                    key = { it.first().id },
                                    contentType = { "download_grid_row" }
                                ) { rowItems ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = Dp32)
                                            .animateItem(),
                                        horizontalArrangement = spacedBy(Dp24)
                                    ) {
                                        rowItems.forEach { model ->
                                            TabletCollectionCard(
                                                modifier = Modifier.weight(1f),
                                                model = model,
                                                showSelector = showSelector,
                                                isSelected = model in selectedItems,
                                                onClickCard = onClickCard,
                                                onClickDelete = onClickDelete,
                                                onClickLong = onClickLong,
                                                onClickShare = onClickShare,
                                                onClickSelectedItem = onClickSelectedItem
                                            )
                                        }
                                        if (rowItems.size < 2) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            } else {
                                items(
                                    items = filteredDownloads,
                                    key = { it.id },
                                    contentType = { it.status.name }
                                ) { model ->
                                    TabletCollectionCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = Dp32)
                                            .animateItem(),
                                        model = model,
                                        showSelector = showSelector,
                                        isSelected = model in selectedItems,
                                        onClickCard = onClickCard,
                                        onClickDelete = onClickDelete,
                                        onClickLong = onClickLong,
                                        onClickShare = onClickShare,
                                        onClickSelectedItem = onClickSelectedItem
                                    )
                                }
                            }
                            if (canLoadMore || isLoadingMore) {
                                val loadMoreRows = if (isWideTablet) 2 else 4
                                items(
                                    count = loadMoreRows,
                                    key = { "load_more_indicator_$it" },
                                    contentType = { "tablet_shimmer" }
                                ) {
                                    TabletShimmerRow(
                                        isTwoColumn = isWideTablet,
                                        itemsInRow = if (isWideTablet) 2 else 1
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                val horizontalPadding = if (deviceType == PHONE) Dp24 else Dp32
                Column(modifier = Modifier.fillMaxSize()) {
                    Text(
                        modifier = Modifier.padding(top = Dp80, start = horizontalPadding, end = horizontalPadding),
                        text = stringResource(R.string.collection),
                        style = typography.h2.copy(fontSize = Sp32),
                        color = colors.blackWhite
                    )
                    MeverEmptyItem(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = horizontalPadding),
                        title = stringResource(R.string.no_downloads),
                        description = stringResource(R.string.empty_list_desc)
                    )
                }
            }
        } ?: CollectionShimmer(filterCount = platformTypes.size)
    }
}

@Composable
private fun TabletCollectionCard(
    model: DownloadModel,
    showSelector: Boolean,
    isSelected: Boolean,
    onClickCard: (DownloadModel) -> Unit,
    onClickDelete: (DownloadModel) -> Unit,
    onClickLong: (DownloadModel) -> Unit,
    onClickShare: (DownloadModel) -> Unit,
    onClickSelectedItem: (DownloadModel) -> Unit,
    modifier: Modifier = Modifier
) {
    MeverCard(
        modifier = modifier,
        showSelector = showSelector,
        isSelected = isSelected,
        paddingValues = TabletCardVerticalPadding,
        cardArgs = MeverCardArgs(
            source = model.url,
            tag = model.tag,
            fileName = model.fileName,
            status = model.status,
            progress = model.progress,
            total = model.total,
            path = model.path,
            urlThumbnail = model.metaData,
            icon = getPlatformIcon(model.tag),
            iconShadowColor = colors.purpleTransparent,
            iconBackgroundColor = colors.whiteDark,
            iconSize = Dp24,
            iconPadding = Dp5
        ),
        onClickCard = { onClickCard(model) },
        onClickDelete = { onClickDelete(model) },
        onClickLong = { onClickLong(model) },
        onClickShare = { onClickShare(model) },
        onClickSelectedItem = { onClickSelectedItem(model) }
    )
}

@Composable
private fun TabletShimmerRow(
    isTwoColumn: Boolean,
    modifier: Modifier = Modifier,
    itemsInRow: Int = if (isTwoColumn) 2 else 1
) {
    if (isTwoColumn) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = Dp32),
            horizontalArrangement = spacedBy(Dp24)
        ) {
            repeat(itemsInRow.coerceIn(1, 2)) {
                MeverCardShimmer(
                    modifier = Modifier.weight(1f),
                    paddingValues = TabletCardVerticalPadding
                )
            }
            if (itemsInRow < 2) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    } else {
        MeverCardShimmer(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = Dp32),
            paddingValues = TabletCardVerticalPadding
        )
    }
}

@Composable
private fun CollectionShimmer(
    filterCount: Int,
    itemCount: Int = 5
) {
    val deviceType = LocalDeviceType.current
    val horizontalPadding = if (deviceType == PHONE) Dp24 else Dp32

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = Dp64)
            .fadingEdge(
                side = Bottom,
                isVisible = true
            ),
        contentAlignment = TopCenter
    ) {
        val isWideTablet = isWideTablet(deviceType)
        val contentMaxWidth = when {
            deviceType == PHONE -> maxWidth
            isWideTablet -> Dp1160
            else -> Dp720
        }

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = contentMaxWidth)
                .fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .padding(top = Dp16, start = horizontalPadding, end = horizontalPadding)
                    .clip(RoundedCornerShape(Dp8))
                    .meverShimmer(true)
            ) {
                Text(
                    text = stringResource(R.string.collection),
                    style = typography.h2.copy(fontSize = Sp32),
                    color = colors.blackWhite.copy(alpha = 0f)
                )
            }
            if (filterCount > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = horizontalPadding, end = horizontalPadding, top = Dp16, bottom = Dp24),
                    horizontalArrangement = spacedBy(Dp8)
                ) {
                    repeat(filterCount + 1) {
                        Box(
                            modifier = Modifier
                                .width(Dp80)
                                .height(Dp32)
                                .clip(FilterChipShape)
                                .meverShimmer(true)
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(Dp16))
            }
            if (deviceType == PHONE) {
                repeat(itemCount) {
                    MeverCardShimmer(
                        modifier = Modifier.fillMaxWidth(),
                        paddingValues = PhoneShimmerPadding
                    )
                }
            } else {
                val useTwoColumns = isWideTablet && itemCount > 1
                val rowCount = if (useTwoColumns) (itemCount + 1) / 2 else itemCount
                repeat(rowCount) { rowIndex ->
                    val itemsInRow = if (useTwoColumns) {
                        (itemCount - rowIndex * 2).coerceIn(1, 2)
                    } else 1
                    TabletShimmerRow(
                        isTwoColumn = useTwoColumns,
                        itemsInRow = itemsInRow
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterContent(
    platformTypes: List<PlatformType>,
    selectedFilter: PlatformType,
    modifier: Modifier = Modifier,
    isVertical: Boolean = false,
    onClickFilter: (PlatformType) -> Unit
) {
    if (platformTypes.size > 1) {
        val nonAllPlatforms = remember(platformTypes) {
            platformTypes.filterNot { it == ALL }
        }
        val content = @Composable {
            MeverButton(
                title = stringResource(R.string.all),
                shape = FilterChipShape,
                buttonType = getButtonType(selectedFilter == ALL)
            ) { onClickFilter(ALL) }
            nonAllPlatforms.forEach { type ->
                MeverButton(
                    title = when (type) {
                        EXPLORE -> stringResource(R.string.images_finder)
                        ART -> stringResource(R.string.art_image)
                        else -> type.platformName
                    },
                    shape = FilterChipShape,
                    buttonType = getButtonType(selectedFilter == type)
                ) { onClickFilter(type) }
            }
        }

        if (isVertical) {
            Column(
                modifier = modifier,
                verticalArrangement = spacedBy(Dp8)
            ) { content() }
        } else {
            Row(
                modifier = modifier,
                horizontalArrangement = spacedBy(Dp8),
                verticalAlignment = CenterVertically
            ) { content() }
        }
    }
}

@Composable
private fun getButtonType(isFilled: Boolean) = if (isFilled) Filled(
    backgroundColor = colors.alwaysPurple,
    contentColor = colors.alwaysWhiteBlack
) else Outlined(
    borderColor = colors.alwaysPurple,
    contentColor = colors.alwaysPurple
)