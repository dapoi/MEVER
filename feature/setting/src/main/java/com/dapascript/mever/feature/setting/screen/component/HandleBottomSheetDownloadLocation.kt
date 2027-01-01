package com.dapascript.mever.feature.setting.screen.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits.SingleLine
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction.Companion.Done
import androidx.compose.ui.text.style.TextOverflow.Companion.Ellipsis
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.ui.component.MeverBottomSheet
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp14
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp18
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp2
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp20
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp4
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp20
import com.dapascript.mever.core.common.util.onCustomClick
import com.dapascript.mever.core.common.util.storage.DownloadBaseDirectory
import com.dapascript.mever.core.common.util.storage.DownloadLocation
import com.dapascript.mever.core.common.util.storage.DownloadLocation.Companion.DEFAULT_SUBFOLDER

@Composable
internal fun HandleBottomSheetDownloadLocation(
    showBottomSheet: Boolean,
    currentLocation: DownloadLocation,
    onSave: (DownloadLocation) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedBaseDir by remember { mutableStateOf(currentLocation.baseDirectory) }
    val subFolderState = rememberTextFieldState(currentLocation.sanitizedSubFolder)

    LaunchedEffect(showBottomSheet, currentLocation) {
        if (showBottomSheet) {
            selectedBaseDir = currentLocation.baseDirectory
            subFolderState.setTextAndPlaceCursorAtEnd(currentLocation.sanitizedSubFolder)
        }
    }

    val previewLocation = DownloadLocation(
        baseDirectory = selectedBaseDir,
        subFolder = subFolderState.text.toString()
    )

    MeverBottomSheet(
        showBottomSheet = showBottomSheet,
        shouldDismissOnClickOutside = true,
        onDismissBottomSheet = onDismiss
    ) {
        Column(modifier = Modifier.wrapContentSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dp24, vertical = Dp16),
                verticalArrangement = spacedBy(Dp4)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = SpaceBetween,
                    verticalAlignment = CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.download_location),
                        style = typography.bodyBold1.copy(fontSize = Sp20),
                        color = colors.blackWhite
                    )
                    if (previewLocation.isDefault.not()) {
                        Text(
                            modifier = Modifier
                                .clip(RoundedCornerShape(Dp8))
                                .onCustomClick {
                                    selectedBaseDir = DownloadBaseDirectory.DOWNLOADS
                                    subFolderState.setTextAndPlaceCursorAtEnd(DEFAULT_SUBFOLDER)
                                }
                                .padding(horizontal = Dp4, vertical = Dp2),
                            text = stringResource(R.string.reset_default),
                            style = typography.labelBold2,
                            color = colors.alwaysPurple
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.download_location_desc),
                    style = typography.body2,
                    color = colors.grayMutedGray
                )
            }

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = Dp1,
                color = colors.blackWhite.copy(alpha = 0.12f)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dp24, vertical = Dp16),
                verticalArrangement = spacedBy(Dp16)
            ) {
                Column(verticalArrangement = spacedBy(Dp8)) {
                    Text(
                        text = stringResource(R.string.base_folder_label),
                        style = typography.labelBold1,
                        color = colors.blackWhite
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = spacedBy(Dp12)
                    ) {
                        DownloadBaseDirectory.entries.forEach { directory ->
                            val isSelected = directory == selectedBaseDir
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(Dp12))
                                    .background(
                                        if (isSelected) colors.lightSoftPurpleDarkPurple
                                        else colors.whiteDarkGray
                                    )
                                    .border(
                                        width = Dp1,
                                        color = if (isSelected) colors.alwaysPurple
                                        else colors.blackWhite.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(Dp12)
                                    )
                                    .clickable { selectedBaseDir = directory }
                                    .padding(vertical = Dp12, horizontal = Dp14),
                                contentAlignment = Center
                            ) {
                                Text(
                                    text = directory.displayName,
                                    style = if (isSelected) typography.bodyBold2 else typography.body2,
                                    color = if (isSelected) colors.purpleSoftPurple else colors.blackWhite,
                                    maxLines = 1,
                                    overflow = Ellipsis
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = spacedBy(Dp8)) {
                    Text(
                        text = stringResource(R.string.folder_name_label),
                        style = typography.labelBold1,
                        color = colors.blackWhite
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Dp12))
                            .background(colors.whiteDarkGray)
                            .border(
                                width = Dp1,
                                color = colors.blackWhite.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(Dp12)
                            )
                            .padding(horizontal = Dp14, vertical = Dp12),
                        verticalAlignment = CenterVertically,
                        horizontalArrangement = SpaceBetween
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (subFolderState.text.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.folder_name_hint),
                                    style = typography.body2,
                                    color = colors.grayMutedGray
                                )
                            }
                            BasicTextField(
                                state = subFolderState,
                                lineLimits = SingleLine,
                                inputTransformation = InputTransformation {
                                    if (length > 32) revertAllChanges()
                                },
                                keyboardOptions = KeyboardOptions(imeAction = Done),
                                textStyle = typography.body2.copy(color = colors.blackWhite),
                                cursorBrush = SolidColor(colors.alwaysPurple),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (subFolderState.text.isNotEmpty()) {
                            Icon(
                                modifier = Modifier
                                    .size(Dp18)
                                    .clip(RoundedCornerShape(Dp8))
                                    .clickable { subFolderState.clearText() },
                                painter = painterResource(R.drawable.ic_clear),
                                tint = colors.grayMutedGray,
                                contentDescription = null
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Dp12))
                        .background(colors.lightSoftPurpleDarkPurple)
                        .padding(horizontal = Dp14, vertical = Dp12),
                    horizontalArrangement = SpaceBetween,
                    verticalAlignment = CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.saved_to_label),
                        style = typography.label2,
                        color = colors.blackWhite.copy(alpha = 0.65f)
                    )
                    Text(
                        text = previewLocation.displayPath,
                        style = typography.labelBold1,
                        color = colors.purpleSoftPurple,
                        maxLines = 1,
                        overflow = Ellipsis
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = Dp1,
                color = colors.blackWhite.copy(alpha = 0.12f)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Dp12, start = Dp24, end = Dp24),
                verticalAlignment = CenterVertically,
                horizontalArrangement = SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Dp14))
                        .onCustomClick { onDismiss() }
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
                        .onCustomClick {
                            onSave(previewLocation)
                            onDismiss()
                        }
                        .weight(1f)
                        .padding(vertical = Dp16),
                    contentAlignment = Center
                ) {
                    Text(
                        text = stringResource(R.string.apply),
                        style = typography.bodyBold1,
                        color = colors.alwaysPurple
                    )
                }
            }
        }
    }
}
