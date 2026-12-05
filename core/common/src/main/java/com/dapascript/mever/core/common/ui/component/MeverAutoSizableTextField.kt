package com.dapascript.mever.core.common.ui.component

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.platform.LocalLocaleList
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.Paragraph
import androidx.compose.ui.text.input.ImeAction.Companion.Done
import androidx.compose.ui.text.input.KeyboardType.Companion.Uri
import androidx.compose.ui.text.style.TextAlign.Companion.End
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp22
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp3
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp32
import com.dapascript.mever.core.common.util.clearFocusOnKeyboardDismiss
import com.dapascript.mever.core.common.util.onCustomClick
import kotlin.Int.Companion.MAX_VALUE
import kotlin.math.ceil

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun MeverAutoSizableTextField(
    value: String,
    minFontSize: TextUnit,
    modifier: Modifier = Modifier,
    isReadOnly: Boolean = false,
    fontSize: TextUnit = Sp32,
    maxLines: Int = MAX_VALUE,
    shape: RoundedCornerShape = RoundedCornerShape(Dp12),
    scaleFactor: Float = 0.9f,
    heightFreeTextContainer: Dp? = null,
    onClickInspire: (() -> Unit)? = null,
    onValueChange: (String) -> Unit
) = BoxWithConstraints(modifier = modifier) {
    val interactionSource = remember { MutableInteractionSource() }
    val focusManager = LocalFocusManager.current
    val state = rememberTextFieldState(value)

    LaunchedEffect(value) {
        if (state.text.toString() != value) {
            state.setTextAndPlaceCursorAtEnd(value)
        }
    }

    LaunchedEffect(state.text) {
        val newText = state.text.toString()
        if (newText != value) {
            onValueChange(newText)
        }
    }

    var nFontSize = fontSize
    val calculateParagraph = @Composable {
        Paragraph(
            text = value,
            style = typography.body1.copy(fontSize = nFontSize),
            constraints = Constraints(
                maxWidth = ceil(with(LocalDensity.current) { maxWidth.toPx() }).toInt()
            ),
            density = LocalDensity.current,
            fontFamilyResolver = LocalFontFamilyResolver.current,
            defaultLocaleList = LocalLocaleList.current,
            maxLines = maxLines
        )
    }

    var intrinsics = calculateParagraph()
    with(LocalDensity.current) {
        val containerHeight = heightFreeTextContainer?.toPx() ?: maxHeight.toPx()
        while ((intrinsics.height > containerHeight || intrinsics.didExceedMaxLines) && nFontSize >= minFontSize) {
            nFontSize *= scaleFactor
            intrinsics = calculateParagraph()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .shadow(elevation = Dp3, shape = shape)
            .background(color = colors.whiteDarkGray, shape = shape)
            .clip(shape),
        verticalArrangement = SpaceBetween
    ) {
        BasicTextField(
            state = state,
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dp8)
                .then(heightFreeTextContainer?.let { Modifier.height(it) } ?: Modifier.weight(1f))
                .clearFocusOnKeyboardDismiss(focusManager),
            textStyle = typography.body1.copy(
                fontSize = nFontSize,
                color = colors.blackWhite
            ),
            interactionSource = interactionSource,
            keyboardOptions = KeyboardOptions(keyboardType = Uri, imeAction = Done),
            onKeyboardAction = { focusManager.clearFocus() },
            readOnly = isReadOnly,
            lineLimits = if (maxLines == 1) TextFieldLineLimits.SingleLine else TextFieldLineLimits.MultiLine(maxHeightInLines = maxLines),
            inputTransformation = InputTransformation.maxLengthTrim(1000),
            decorator = TextFieldDecorator { innerTextField ->
                if (value.isEmpty()) Text(
                    text = stringResource(R.string.type_anything),
                    style = typography.body1.copy(color = colors.grayLightGray)
                )
                innerTextField()
            }
        )
        onClickInspire?.let {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dp8),
                horizontalArrangement = spacedBy(Dp8)
            ) {
                Icon(
                    modifier = Modifier
                        .size(Dp22)
                        .clip(shape)
                        .clickable { it.invoke() },
                    painter = painterResource(R.drawable.ic_inspire),
                    tint = colors.blackWhite,
                    contentDescription = "Inspire"
                )
                if (value.isNotEmpty()) Icon(
                    modifier = Modifier
                        .size(Dp22)
                        .clip(shape)
                        .onCustomClick { onValueChange("") },
                    imageVector = ImageVector.vectorResource(R.drawable.ic_clear),
                    tint = colors.blackWhite,
                    contentDescription = "Clear"
                )
                Text(
                    modifier = Modifier.weight(1f),
                    text = "${value.length} / 1000",
                    textAlign = End,
                    color = colors.grayLightGray
                )
            }
        }
    }
}
