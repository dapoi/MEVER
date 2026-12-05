package com.dapascript.mever.core.common.ui.component

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction.Companion.Done
import androidx.compose.ui.text.input.KeyboardType.Companion.Uri
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp20
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp3
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp4
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp48
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.util.clearFocusOnKeyboardDismiss
import com.dapascript.mever.core.common.util.onCustomClick
import com.dapascript.mever.core.common.util.pasteFromClipboard

@Composable
fun MeverTextField(
    context: Context,
    state: TextFieldState,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(Dp48),
    maxLines: Int = 1,
    singleLine: Boolean = true,
    hint: Int? = null,
    showBackgroundAndShadow: Boolean = true,
    leadingContent: @Composable (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null
) {
    val focusManager = LocalFocusManager.current
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .then(
                if (showBackgroundAndShadow) {
                    Modifier
                        .padding(vertical = Dp3)
                        .shadow(elevation = Dp3, shape = shape)
                        .background(color = colors.whiteDarkGray, shape = shape)
                        .clip(shape)
                } else Modifier
            ),
        verticalAlignment = CenterVertically
    ) {
        if (leadingContent != null) {
            leadingContent()
        } else {
            Icon(
                modifier = Modifier
                    .padding(horizontal = Dp16, vertical = Dp12)
                    .clip(CircleShape)
                    .background(color = Transparent, shape = CircleShape)
                    .size(Dp24)
                    .onCustomClick {
                        pasteFromClipboard(context)?.let {
                            state.setTextAndPlaceCursorAtEnd(it)
                        }
                    },
                painter = painterResource(R.drawable.ic_link),
                contentDescription = "Leading icon",
                tint = colors.blackWhite
            )
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .then(
                    if (showBackgroundAndShadow.not()) {
                        Modifier.padding(horizontal = Dp12)
                    } else Modifier
                ),
            verticalAlignment = CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (state.text.isEmpty()) {
                    Text(
                        text = stringResource(hint ?: R.string.paste_url),
                        style = typography.body2,
                        color = if (showBackgroundAndShadow) colors.grayLightGray else colors.alwaysGray
                    )
                }
                BasicTextField(
                    state = state,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clearFocusOnKeyboardDismiss(focusManager),
                    interactionSource = interactionSource,
                    lineLimits = if (singleLine) TextFieldLineLimits.SingleLine else TextFieldLineLimits.MultiLine(maxHeightInLines = maxLines),
                    cursorBrush = SolidColor(if (showBackgroundAndShadow) colors.blackWhite else colors.alwaysGray),
                    textStyle = typography.body2.copy(color = colors.blackWhite),
                    keyboardOptions = KeyboardOptions(keyboardType = Uri, imeAction = Done),
                    onKeyboardAction = { focusManager.clearFocus() }
                )
            }
            if (state.text.isNotEmpty()) {
                if (showBackgroundAndShadow) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = Dp16, vertical = Dp12)
                            .clip(CircleShape)
                            .size(Dp24)
                            .clickable { state.clearText() }
                    ) {
                        Icon(
                            modifier = Modifier.fillMaxSize(),
                            painter = painterResource(R.drawable.ic_clear),
                            contentDescription = "Clear",
                            tint = colors.blackWhite
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(Dp4))
                    IconButton(
                        modifier = Modifier.size(Dp24),
                        onClick = { state.clearText() }
                    ) {
                        Icon(
                            modifier = Modifier.size(Dp20),
                            painter = painterResource(R.drawable.ic_clear),
                            tint = colors.alwaysGray,
                            contentDescription = "Clear"
                        )
                    }
                }
            }
        }
        trailingContent?.invoke()
    }
}

@Composable
fun MeverTextField(
    context: Context,
    value: String,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(Dp48),
    maxLines: Int = 1,
    singleLine: Boolean = true,
    hint: Int? = null,
    showBackgroundAndShadow: Boolean = true,
    onValueChange: (String) -> Unit,
    leadingContent: @Composable (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null
) {
    val state = rememberTextFieldState(value)

    LaunchedEffect(value) {
        if (state.text.toString() != value) {
            state.setTextAndPlaceCursorAtEnd(value)
        }
    }

    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }
            .collect { newText ->
                if (newText != value) {
                    onValueChange(newText)
                }
            }
    }

    MeverTextField(
        context = context,
        state = state,
        modifier = modifier,
        shape = shape,
        maxLines = maxLines,
        singleLine = singleLine,
        hint = hint,
        showBackgroundAndShadow = showBackgroundAndShadow,
        leadingContent = leadingContent,
        trailingContent = trailingContent
    )
}