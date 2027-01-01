package com.dapascript.mever.feature.quicktool.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.CenterEnd
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale.Companion.Crop
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.base.BaseScreen
import com.dapascript.mever.core.common.ui.attr.MeverButtonAttr.MeverButtonType.Filled
import com.dapascript.mever.core.common.ui.attr.MeverTopBarAttr.TopBarArgs
import com.dapascript.mever.core.common.ui.component.MeverAutoSizableTextField
import com.dapascript.mever.core.common.ui.component.MeverButton
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp0
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1160
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp150
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp3
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp32
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp4
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp48
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp64
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp720
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp90
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp14
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp18
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp32
import com.dapascript.mever.core.common.util.DeviceType.PHONE
import com.dapascript.mever.core.common.util.FadeSide.Bottom
import com.dapascript.mever.core.common.util.LocalDeviceType
import com.dapascript.mever.core.common.util.fadingEdge
import com.dapascript.mever.core.common.util.isWideTablet
import com.dapascript.mever.core.common.util.onCustomClick
import com.dapascript.mever.core.navigation.helper.Navigator
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolAiImageGeneratorResultRoute
import com.dapascript.mever.feature.quicktool.screen.attr.QuickToolAiImageGeneratorAttr.StyleOption
import com.dapascript.mever.feature.quicktool.viewmodel.QuickToolAiImageGeneratorViewModel

@Composable
internal fun QuickToolAiImageGeneratorScreen(
    navigator: Navigator,
    viewModel: QuickToolAiImageGeneratorViewModel = hiltViewModel()
) = with(viewModel) {
    val density = LocalDensity.current
    val deviceType = LocalDeviceType.current
    val listState = rememberLazyListState()
    val showBottomFade by remember {
        derivedStateOf { listState.canScrollForward }
    }
    var titleHeight by rememberSaveable { mutableIntStateOf(0) }
    var rightColumnHeight by remember { mutableStateOf(Dp0) }
    val isExpanded by remember(titleHeight) {
        derivedStateOf {
            if (titleHeight == 0) return@derivedStateOf true
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < (titleHeight / 2)
        }
    }
    val onGenerate = {
        navigator.navigate(
            route = QuickToolAiImageGeneratorResultRoute(
                prompt = prompt,
                artStyle = artStyleSelected?.promptKeywords.orEmpty()
            )
        )
    }

    val chunkedArtStyles = remember(artStyles) { artStyles.chunked(2) }

    BaseScreen(
        lockOrientation = deviceType == PHONE,
        topBarArgs = TopBarArgs(
            title = if (isExpanded.not()) stringResource(R.string.ai_image_generator) else ""
        ),
        onBackHandler = { navigator.navigateBack() }
    ) {
        CompositionLocalProvider(LocalOverscrollFactory provides null) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = Dp64)
            ) {
                val isPhone = deviceType == PHONE
                val isWideTablet = isWideTablet(deviceType)
                val horizontalPadding = if (isPhone) Dp24 else Dp32
                val contentMaxWidth = if (isWideTablet) Dp1160 else Dp720

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .fadingEdge(
                            side = Bottom,
                            isVisible = showBottomFade
                        )
                ) {
                    if (isExpanded.not() && titleHeight > 0) {
                        HorizontalDivider(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(Dp3),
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
                                )
                                .padding(horizontal = horizontalPadding),
                            contentPadding = PaddingValues(bottom = if (isPhone) Dp64 else Dp90),
                            state = listState
                        ) {
                            if (isWideTablet.not()) {
                                item(key = "header", contentType = "header") {
                                    HeaderSection(
                                        isExpanded = isExpanded,
                                        onSetTitleHeight = { titleHeight = it }
                                    )
                                }
                                item(key = "prompt_field", contentType = "prompt_field") {
                                    MeverAutoSizableTextField(
                                        heightFreeTextContainer = Dp150,
                                        value = prompt,
                                        fontSize = Sp18,
                                        minFontSize = Sp14,
                                        maxLines = 4,
                                        onClickInspire = { prompt = getInspirePrompt().lowercase() },
                                        onValueChange = { prompt = it }
                                    )
                                }
                                item(key = "style_header", contentType = "style_header") {
                                    ArtStyleHeader(
                                        modifier = Modifier.padding(vertical = Dp24),
                                        artStyleSelected = artStyleSelected,
                                        onClear = { artStyleSelected = null }
                                    )
                                }
                                item(key = "style_grid", contentType = "style_grid") {
                                    Column(verticalArrangement = spacedBy(Dp16)) {
                                        chunkedArtStyles.forEach { rowItems ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = spacedBy(Dp16)
                                            ) {
                                                rowItems.forEach { item ->
                                                    ArtStyleItem(
                                                        style = item,
                                                        isSelected = artStyleSelected == item,
                                                        onSelect = { style -> artStyleSelected = style },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                                if (rowItems.size < 2) Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                                item(key = "generate_button", contentType = "generate_button") {
                                    Spacer(modifier = Modifier.size(Dp32))
                                    MeverButton(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(Dp48),
                                        title = stringResource(R.string.generate),
                                        buttonType = Filled(
                                            backgroundColor = colors.alwaysPurple,
                                            contentColor = colors.alwaysWhiteBlack
                                        ),
                                        isEnabled = prompt.isNotEmpty(),
                                        onClick = onGenerate
                                    )
                                }
                            } else {
                                item(key = "header", contentType = "header") {
                                    HeaderSection(
                                        isExpanded = isExpanded,
                                        onSetTitleHeight = { titleHeight = it }
                                    )
                                }
                                item(key = "tablet_split", contentType = "tablet_split") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = Dp16),
                                        horizontalArrangement = spacedBy(Dp32)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .then(
                                                    if (rightColumnHeight > Dp0) Modifier.height(
                                                        rightColumnHeight
                                                    )
                                                    else Modifier
                                                ),
                                            verticalArrangement = spacedBy(Dp24)
                                        ) {
                                            MeverAutoSizableTextField(
                                                modifier = Modifier.weight(1f),
                                                value = prompt,
                                                fontSize = Sp18,
                                                minFontSize = Sp14,
                                                maxLines = 4,
                                                onClickInspire = {
                                                    prompt = getInspirePrompt().lowercase()
                                                },
                                                onValueChange = { prompt = it }
                                            )
                                            MeverButton(
                                                modifier = Modifier
                                                    .height(Dp64)
                                                    .fillMaxWidth(),
                                                title = stringResource(R.string.generate),
                                                buttonType = Filled(
                                                    backgroundColor = colors.alwaysPurple,
                                                    contentColor = colors.alwaysWhiteBlack
                                                ),
                                                isEnabled = prompt.isNotEmpty(),
                                                onClick = onGenerate
                                            )
                                        }
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .onSizeChanged {
                                                    rightColumnHeight =
                                                        with(density) { it.height.toDp() }
                                                }
                                        ) {
                                            ArtStyleHeader(
                                                modifier = Modifier.padding(bottom = Dp24),
                                                artStyleSelected = artStyleSelected,
                                                onClear = { artStyleSelected = null }
                                            )
                                            Column(verticalArrangement = spacedBy(Dp16)) {
                                                chunkedArtStyles.forEach { rowItems ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = spacedBy(Dp16)
                                                    ) {
                                                        rowItems.forEach { item ->
                                                            ArtStyleItem(
                                                                style = item,
                                                                isSelected = artStyleSelected == item,
                                                                onSelect = { style ->
                                                                    artStyleSelected = style
                                                                },
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                        }
                                                        if (rowItems.size < 2) Spacer(
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderSection(
    isExpanded: Boolean,
    onSetTitleHeight: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Text(
                modifier = Modifier
                    .padding(top = Dp16, bottom = Dp8)
                    .onSizeChanged { onSetTitleHeight(it.height) },
                text = stringResource(R.string.ai_image_generator),
                style = typography.h2.copy(fontSize = Sp32),
                color = colors.blackWhite
            )
        }
        Text(
            modifier = Modifier.padding(bottom = Dp24),
            text = stringResource(R.string.ai_image_generator_desc),
            style = typography.body2,
            color = colors.grayLightGray
        )
    }
}

@Composable
private fun ArtStyleHeader(
    artStyleSelected: StyleOption?,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        Text(
            text = stringResource(R.string.art_style),
            style = typography.bodyBold1,
            color = colors.blackWhite
        )
        Spacer(modifier = Modifier.size(Dp4))
        Text(
            text = stringResource(R.string.optional),
            style = typography.body2,
            color = colors.blackWhite
        )
        artStyleSelected?.let {
            Box(modifier = Modifier.weight(1f)) {
                Text(
                    modifier = Modifier
                        .align(CenterEnd)
                        .clip(RoundedCornerShape(Dp12))
                        .onCustomClick { onClear() },
                    text = stringResource(R.string.clear),
                    style = typography.bodyBold2,
                    color = colors.alwaysPurple
                )
            }
        }
    }
}

@Composable
private fun ArtStyleItem(
    style: StyleOption,
    isSelected: Boolean,
    onSelect: (StyleOption) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = CenterHorizontally,
        verticalArrangement = spacedBy(Dp4)
    ) {
        Image(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(Dp12))
                .then(
                    if (isSelected) Modifier.border(
                        width = Dp4,
                        color = colors.alwaysPurple,
                        shape = RoundedCornerShape(Dp12)
                    )
                    else Modifier
                )
                .clickable { onSelect(style) },
            painter = painterResource(style.image),
            contentScale = Crop,
            contentDescription = style.styleName
        )
        Text(
            text = style.styleName,
            style = typography.bodyBold3,
            color = colors.blackWhite,
            textAlign = TextAlign.Center
        )
    }
}

private fun getInspirePrompt() = listOf(
    "Forgotten king returning after a thousand years",
    "Last dragon protecting an ancient secret",
    "Girl who can control gravity",
    "Masked traveler with an unknown past",
    "Guardian of an abandoned city",
    "Legendary swordsman with no shadow",
    "Queen made entirely of crystal",
    "Warrior blessed by the stars",
    "Thief who steals magical abilities",
    "Musician whose songs change reality",
    "Prince cursed to become a monster",
    "Strongest mage in history",
    "Spirit wandering through empty worlds",
    "Traveler who never ages",
    "Villain everyone secretly admires",
    "Living constellation walking across the night sky",
    "Person who can rewrite destiny",
    "Guardian of forgotten dreams",
    "Explorer discovering a lost civilization",
    "Legend whispered across generations"
).random()