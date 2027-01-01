package com.dapascript.mever.core.common.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale.Companion.Fit
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow.Companion.Ellipsis
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp14
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp150
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp2
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp4
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp6
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.util.onCustomClick
import com.dapascript.mever.core.common.util.storage.DownloadLocation

@Composable
fun MeverDownloadLocationDialog(
    showDialog: Boolean,
    currentLocation: DownloadLocation,
    onOpenFolder: () -> Unit,
    onChangeLocation: () -> Unit,
    onDismiss: () -> Unit
) {
    MeverDialog(
        showDialog = showDialog,
        image = null,
        title = stringResource(R.string.download_location),
        description = null,
        primaryActionLabel = stringResource(R.string.open_folder),
        secondaryActionLabel = stringResource(R.string.change_location),
        onDismiss = onDismiss,
        onClickPrimaryAction = {
            onDismiss()
            onOpenFolder()
        },
        onClickSecondaryAction = {
            onDismiss()
            onChangeLocation()
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Dp4),
            horizontalAlignment = CenterHorizontally,
            verticalArrangement = spacedBy(Dp12)
        ) {
            Image(
                modifier = Modifier.height(Dp150),
                painter = painterResource(R.drawable.ic_storage),
                contentScale = Fit,
                contentDescription = null
            )
            Surface(
                shape = CircleShape,
                color = colors.lightSoftPurpleDarkPurple,
                border = BorderStroke(
                    width = Dp1,
                    color = colors.purpleSoftPurple.copy(alpha = 0.2f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = Dp12, vertical = Dp6),
                    verticalAlignment = CenterVertically,
                    horizontalArrangement = spacedBy(Dp6)
                ) {
                    Icon(
                        modifier = Modifier.size(Dp14),
                        painter = painterResource(R.drawable.ic_folder),
                        tint = colors.purpleSoftPurple,
                        contentDescription = null
                    )
                    Text(
                        text = currentLocation.displayPath,
                        style = typography.labelBold1,
                        color = colors.purpleSoftPurple,
                        maxLines = 1,
                        overflow = Ellipsis
                    )
                }
            }
            Text(
                text = stringResource(R.string.download_location_action_desc),
                textAlign = TextAlign.Center,
                style = typography.label1,
                color = colors.grayMutedGray
            )
        }
    }
}

@Composable
fun MeverSavedLocationRow(
    location: String,
    modifier: Modifier = Modifier,
    label: String = stringResource(R.string.saved_to_label),
    labelStyle: TextStyle = typography.label2,
    labelColor: Color = colors.blackWhite.copy(alpha = 0.6f),
    accentColor: Color = colors.purpleSoftPurple,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dp8))
            .onCustomClick { onClick() }
            .padding(vertical = Dp2),
        horizontalArrangement = SpaceBetween,
        verticalAlignment = CenterVertically
    ) {
        Text(
            text = label,
            style = labelStyle,
            color = labelColor
        )
        Row(
            verticalAlignment = CenterVertically,
            horizontalArrangement = spacedBy(Dp4)
        ) {
            Text(
                text = location,
                style = typography.labelBold1,
                color = accentColor,
                maxLines = 1
            )
            Icon(
                modifier = Modifier.size(Dp14),
                imageVector = ImageVector.vectorResource(R.drawable.ic_arrow_started),
                tint = accentColor,
                contentDescription = null
            )
        }
    }
}
