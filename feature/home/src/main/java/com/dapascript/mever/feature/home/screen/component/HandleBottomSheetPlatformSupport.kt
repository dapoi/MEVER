package com.dapascript.mever.feature.home.screen.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.ui.component.MeverBottomSheet
import com.dapascript.mever.core.common.ui.component.MeverPlatformSupportedItem
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp10
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp4
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp48
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.ui.theme.Dimens.DpHalf
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp18
import com.dapascript.mever.core.common.util.DeviceType.PHONE
import com.dapascript.mever.core.common.util.LocalDeviceType
import com.dapascript.mever.core.common.util.PlatformType
import com.dapascript.mever.core.common.util.onCustomClick
import com.dapascript.mever.feature.home.screen.attr.HomeLandingScreenAttr.AlwaysExcludedPlatforms
import com.dapascript.mever.feature.home.screen.attr.HomeLandingScreenAttr.YouTubePlatforms

@Composable
internal fun HandleBottomSheetPlatformSupport(
    showPlatformSupportDialog: Boolean,
    youtubeResolutions: List<String>,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit
) = MeverBottomSheet(
    modifier = modifier,
    isDisableContentDrag = true,
    skipPartiallyExpanded = false,
    shouldDismissOnClickOutside = true,
    showBottomSheet = showPlatformSupportDialog,
    onDismissBottomSheet = onDismiss
) {
    val isLargeScreen = LocalDeviceType.current != PHONE
    val hasYouTube = youtubeResolutions.isNotEmpty()
    val platforms = remember(hasYouTube) {
        PlatformType.entries
            .filterNot { platform ->
                platform in AlwaysExcludedPlatforms || (hasYouTube.not() && platform in YouTubePlatforms)
            }
            .map { it.platformName }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = CenterHorizontally
    ) {
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Dp8),
            text = stringResource(R.string.platforms_supported),
            textAlign = TextAlign.Center,
            style = typography.bodyBold1.copy(fontSize = Sp18),
            color = colors.blackWhite
        )
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = DpHalf,
            color = colors.lightGrayGray
        )
        Column(
            modifier = Modifier
                .weight(weight = 1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dp16),
            verticalArrangement = Arrangement.spacedBy(Dp16)
        ) {
            Spacer(modifier = Modifier.size(Dp4))
            if (isLargeScreen) {
                val rows = remember(platforms) { platforms.chunked(2) }
                rows.forEachIndexed { rowIndex, rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dp16)
                    ) {
                        rowItems.forEach { platform ->
                            MeverPlatformSupportedItem(
                                modifier = Modifier.weight(1f),
                                iconSize = Dp48,
                                iconPadding = Dp10,
                                platformName = platform
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    if (rowIndex < rows.lastIndex) HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(),
                        thickness = DpHalf,
                        color = colors.lightGrayGray
                    )
                }
            } else {
                platforms.forEachIndexed { index, platform ->
                    MeverPlatformSupportedItem(
                        modifier = Modifier.fillMaxWidth(),
                        iconSize = Dp48,
                        iconPadding = Dp10,
                        platformName = platform
                    )

                    if (index < platforms.size - 1) HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(),
                        thickness = DpHalf,
                        color = colors.lightGrayGray
                    )
                }
            }
            Spacer(modifier = Modifier.size(Dp4))
        }
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = DpHalf,
            color = colors.lightGrayGray
        )
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dp16, vertical = Dp8),
            text = stringResource(R.string.disclaimer_supported_platforms),
            textAlign = TextAlign.Center,
            style = typography.body2,
            color = colors.blackWhite.copy(alpha = 0.6f)
        )
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .onCustomClick { onDismiss() }
                .padding(horizontal = Dp16, vertical = Dp8),
            text = stringResource(R.string.close),
            textAlign = TextAlign.Center,
            style = typography.bodyBold1,
            color = colors.alwaysPurple
        )
    }
}