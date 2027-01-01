package com.dapascript.mever.feature.home.screen.component

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.ScrollState.Companion.Saver
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap.Companion.Round
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign.Companion.End
import androidx.compose.ui.text.style.TextAlign.Companion.Start
import androidx.compose.ui.text.style.TextOverflow.Companion.Ellipsis
import androidx.compose.ui.unit.Dp
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.ui.component.MeverBannerAd
import com.dapascript.mever.core.common.ui.component.MeverBottomSheet
import com.dapascript.mever.core.common.ui.component.MeverImage
import com.dapascript.mever.core.common.ui.component.MeverSavedLocationRow
import com.dapascript.mever.core.common.ui.component.meverShimmer
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp14
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp2
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp20
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp250
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp4
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp20
import com.dapascript.mever.core.common.util.isMusic
import com.dapascript.mever.core.common.util.onCustomClick
import com.dapascript.mever.core.common.util.storage.DownloadLocation
import com.dapascript.mever.core.data.model.local.ContentEntity
import androidx.compose.ui.text.style.TextAlign.Companion.Center as TextAlignCenter

@Composable
internal fun HandleBottomSheetDownload(
    listContent: List<ContentEntity>,
    isDownloadProcessing: Boolean,
    isInPreview: Boolean,
    loadingItemIndex: Int?,
    modifier: Modifier = Modifier,
    isProActive: Boolean = false,
    downloadLocation: DownloadLocation = DownloadLocation(),
    onClickSavedLocation: () -> Unit = {},
    onClickDownload: (List<String>) -> Unit,
    onClickPreview: (Int) -> Unit,
    onClickDismiss: () -> Unit
) {
    var stableListContent by remember { mutableStateOf(listContent) }
    val contentKey by remember {
        derivedStateOf { stableListContent.firstOrNull()?.downloadUrl.orEmpty() }
    }
    val scrollState = rememberSaveable(contentKey, saver = Saver) { ScrollState(0) }
    var selectMultipleItems by rememberSaveable(contentKey) { mutableStateOf(emptySet<Int>()) }
    var showBottomSheet by remember { mutableStateOf(false) }
    val isMusic by remember {
        derivedStateOf { isMusic(stableListContent.firstOrNull()?.fileName.orEmpty()) }
    }

    LaunchedEffect(listContent, isInPreview) {
        val isNotEmpty = listContent.isNotEmpty()
        showBottomSheet = isNotEmpty && isInPreview.not()
        if (isNotEmpty) stableListContent = listContent
    }

    MeverBottomSheet(
        modifier = modifier,
        isAlwaysRectangular = scrollState.canScrollForward || scrollState.canScrollBackward,
        isDisableContentDrag = scrollState.canScrollForward || scrollState.canScrollBackward,
        showBottomSheet = showBottomSheet,
        onDismissBottomSheet = onClickDismiss
    ) {
        Column(modifier = Modifier.wrapContentSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Dp16, horizontal = Dp24),
                verticalAlignment = CenterVertically,
                horizontalArrangement = SpaceBetween
            ) {
                Text(
                    text = stringResource(
                        if (isDownloadProcessing) R.string.please_wait
                        else R.string.choose_file
                    ),
                    textAlign = if (isMusic) Start else TextAlignCenter,
                    style = typography.bodyBold1.copy(fontSize = Sp20),
                    color = colors.blackWhite
                )
                if (stableListContent.size > 1 && isDownloadProcessing.not()) Text(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Dp8))
                        .clickable {
                            selectMultipleItems =
                                if (selectMultipleItems.size == stableListContent.size) emptySet()
                                else stableListContent.indices.toSet()
                        },
                    text = stringResource(
                        if (selectMultipleItems.size == stableListContent.size) R.string.deselect_all
                        else R.string.select_all
                    ),
                    style = typography.bodyBold2,
                    color = colors.alwaysPurple
                )
            }
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Dp8),
                thickness = Dp1,
                color = colors.blackWhite.copy(alpha = 0.12f)
            )
            Column(
                modifier = Modifier
                    .weight(weight = 1f, fill = false)
                    .then(
                        if (isDownloadProcessing.not()) Modifier.verticalScroll(scrollState)
                        else Modifier
                    ),
                verticalArrangement = spacedBy(Dp4)
            ) {
                if (isMusic) Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Dp16, horizontal = Dp24),
                    contentAlignment = Center
                ) {
                    MeverImage(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = Dp250)
                            .height(Dp250)
                            .clip(RoundedCornerShape(Dp12)),
                        source = if (isDownloadProcessing) null else stableListContent.first().thumbnail.ifEmpty { R.drawable.ic_music }
                    )
                }
                stableListContent.forEachIndexed { index, content ->
                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                        MeverCheckBoxButton(
                            value = getValueSelector(index, content),
                            isChecked = selectMultipleItems.contains(index),
                            isPreviewLoading = loadingItemIndex == index,
                            isDownloadProcessing = isDownloadProcessing,
                            showPreviewButton = isMusic.not(),
                            onClickPreview = { onClickPreview(index) },
                            onChooseValue = {
                                selectMultipleItems = if (selectMultipleItems.contains(index)) {
                                    selectMultipleItems - index
                                } else {
                                    selectMultipleItems + index
                                }
                            }
                        )
                    }
                }
            }
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = Dp1,
                color = colors.blackWhite.copy(alpha = 0.12f)
            )
            if (isDownloadProcessing.not()) {
                MeverSavedLocationRow(
                    modifier = Modifier.padding(horizontal = Dp24, vertical = Dp12),
                    location = downloadLocation.displayPath,
                    onClick = onClickSavedLocation
                )
                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(),
                    thickness = Dp1,
                    color = colors.blackWhite.copy(alpha = 0.12f)
                )
            }
            MeverBannerAd(
                isProActive = isProActive,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Dp8)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dp24),
                verticalAlignment = CenterVertically,
                horizontalArrangement = SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Dp14))
                        .onCustomClick { onClickDismiss() }
                        .weight(1f)
                        .padding(vertical = Dp16),
                    contentAlignment = Center
                ) {
                    Text(
                        text = stringResource(R.string.cancel),
                        style = typography.bodyBold1,
                        color = colors.blackWhite
                    )
                }
                Box(
                    modifier = Modifier
                        .width(Dp2)
                        .height(Dp20)
                        .background(
                            color = colors.blackWhite.copy(alpha = .08f),
                            shape = RoundedCornerShape(Dp8)
                        )
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Dp14))
                        .onCustomClick(
                            enabled = isDownloadProcessing.not() && selectMultipleItems.isNotEmpty()
                        ) {
                            onClickDownload(selectMultipleItems.mapNotNull {
                                stableListContent.getOrNull(
                                    it
                                )?.downloadUrl
                            })
                        }
                        .weight(1f)
                        .padding(vertical = Dp16),
                    contentAlignment = Center
                ) {
                    Text(
                        text = stringResource(R.string.download),
                        style = typography.bodyBold1,
                        color = if (isDownloadProcessing || selectMultipleItems.isEmpty()) {
                            colors.alwaysPurple.copy(alpha = 0.38f)
                        } else colors.alwaysPurple
                    )
                }
            }
        }
    }
}

@Composable
private fun MeverCheckBoxButton(
    value: String,
    isChecked: Boolean,
    isPreviewLoading: Boolean,
    isDownloadProcessing: Boolean,
    showPreviewButton: Boolean,
    onClickPreview: () -> Unit,
    onChooseValue: () -> Unit
) = Row(
    modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(Dp8))
        .clickable(enabled = isDownloadProcessing.not()) { onChooseValue() }
        .padding(vertical = Dp12, horizontal = Dp24),
    verticalAlignment = CenterVertically,
    horizontalArrangement = spacedBy(Dp16)
) {
    if (isDownloadProcessing.not()) {
        Box(
            modifier = Modifier.clip(CircleShape),
            contentAlignment = Center
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(
                    if (isChecked) R.drawable.ic_round_checked
                    else R.drawable.ic_round_unchecked
                ),
                contentDescription = "Radio button",
                tint = colors.alwaysPurple
            )
        }
        Text(
            modifier = Modifier.weight(1f),
            text = value,
            maxLines = 2,
            overflow = Ellipsis,
            style = typography.body1,
            color = colors.blackWhite
        )
        if (showPreviewButton) {
            when {
                isPreviewLoading.not() -> Text(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Dp8))
                        .onCustomClick { if (isPreviewLoading.not()) onClickPreview() },
                    text = stringResource(R.string.preview),
                    textAlign = End,
                    style = typography.bodyBold2,
                    color = colors.alwaysPurple
                )

                else -> CircularProgressIndicator(
                    modifier = Modifier.size(Dp20),
                    strokeCap = Round,
                    color = colors.alwaysPurple
                )
            }
        }
    } else {
        Box(
            modifier = Modifier
                .size(Dp24)
                .clip(RoundedCornerShape(Dp4))
                .meverShimmer()
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(Dp20)
                .clip(RoundedCornerShape(Dp4))
                .meverShimmer()
        )
        if (showPreviewButton) {
            Box(
                modifier = Modifier
                    .width(Dp1 * 48)
                    .height(Dp20)
                    .clip(RoundedCornerShape(Dp4))
                    .meverShimmer()
            )
        }
    }
}

@Composable
private fun getValueSelector(
    index: Int,
    content: ContentEntity
) = if (content.quality.isNotEmpty()) {
    stringResource(R.string.quality, content.quality)
} else content.fileName.ifEmpty {
    when {
        content.type.contains("mp4") -> stringResource(R.string.video, index + 1)
        content.type.contains("mp3") -> stringResource(R.string.audio)
        else -> stringResource(R.string.image, index + 1)
    }
}