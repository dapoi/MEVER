package com.dapascript.mever.feature.setting.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.Center as ArrangementCenter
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment.Companion.BottomStart
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.TopEnd
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale.Companion.Crop
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.base.BaseScreen
import com.dapascript.mever.core.common.ui.attr.MeverButtonAttr.MeverButtonType
import com.dapascript.mever.core.common.ui.component.MeverButton
import com.dapascript.mever.core.common.ui.component.MeverImage
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp10
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp14
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp18
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp2
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp20
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp200
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp32
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp40
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp48
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp52
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp6
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.ui.theme.MeverBlack
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.isDarkMode
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.ui.theme.MeverTransparent
import com.dapascript.mever.core.common.ui.theme.MeverWhite
import com.dapascript.mever.core.common.ui.theme.TextDimens.Sp22
import com.dapascript.mever.core.common.util.DeviceType.PHONE
import com.dapascript.mever.core.common.util.LocalActivity
import com.dapascript.mever.core.common.util.LocalDeviceType
import com.dapascript.mever.core.common.util.isWideTablet
import com.dapascript.mever.core.common.util.navigateToBrowser
import com.dapascript.mever.core.common.util.recreateActivity
import com.dapascript.mever.core.navigation.helper.Navigator
import com.dapascript.mever.feature.setting.screen.attr.SettingPaywallAttr.PaywallBenefits
import com.dapascript.mever.feature.setting.screen.attr.SettingPaywallAttr.PaywallBenefitsCardShape
import com.dapascript.mever.feature.setting.screen.attr.SettingPaywallAttr.PaywallCtaShape
import com.dapascript.mever.feature.setting.screen.attr.SettingPaywallAttr.PaywallHeaderBottomShape
import com.dapascript.mever.feature.setting.screen.attr.SettingPaywallAttr.PaywallIconBoxShape
import com.dapascript.mever.feature.setting.screen.attr.SettingPaywallAttr.PaywallPillShape
import com.dapascript.mever.feature.setting.viewmodel.SettingPaywallViewModel

@Composable
internal fun SettingPaywallScreen(
    navigator: Navigator,
    viewModel: SettingPaywallViewModel = hiltViewModel()
) = with(viewModel) {
    val deviceType = LocalDeviceType.current

    BaseScreen(
        hideDefaultTopBar = true,
        useStatusBarsPadding = false,
        lockOrientation = deviceType == PHONE,
        onBackHandler = {
            if (isPurchasing.not()) navigator.navigateBack()
        }
    ) {
        val context = LocalContext.current
        val activity = LocalActivity.current
        val formattedPrice = selectedPackage?.product?.price?.formatted
        val noActiveSubMsg = stringResource(R.string.restore_no_active_subscription)

        SettingPaywallContent(
            formattedPrice = formattedPrice,
            hasSelectedPackage = selectedPackage != null,
            isLoadingOfferings = isLoadingOfferings,
            isPurchasing = isPurchasing,
            statusMessage = statusMessage,
            onClickClose = { if (isPurchasing.not()) navigator.navigateBack() },
            onClickPrimary = {
                if (selectedPackage != null) {
                    purchaseSelectedPackage(activity) {
                        recreateActivity(context, activity)
                    }
                } else {
                    fetchOfferings()
                }
            },
            onClickRestore = {
                restorePurchases(noActiveSubMsg) {
                    recreateActivity(context, activity)
                }
            },
            onClickTerms = { navigateToBrowser(context, "https://mever.my.id/license") },
            onClickPrivacy = { navigateToBrowser(context, "https://mever.my.id/privacy-policy") }
        )
    }
}

@Composable
private fun SettingPaywallContent(
    formattedPrice: String?,
    hasSelectedPackage: Boolean,
    isLoadingOfferings: Boolean,
    isPurchasing: Boolean,
    statusMessage: String?,
    onClickClose: () -> Unit,
    onClickPrimary: () -> Unit,
    onClickRestore: () -> Unit,
    onClickTerms: () -> Unit,
    onClickPrivacy: () -> Unit
) {
    val deviceType = LocalDeviceType.current
    val isDarkMode = isDarkMode
    val paywallHeader = remember(isDarkMode) {
        if (isDarkMode) R.drawable.paywall_header_dark else R.drawable.paywall_header
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.whiteDark)
    ) {
        val isWideTablet = isWideTablet(deviceType)

        if (isWideTablet) {
            PaywallTabletSplitLayout(
                paywallHeader = paywallHeader,
                formattedPrice = formattedPrice,
                hasSelectedPackage = hasSelectedPackage,
                isLoadingOfferings = isLoadingOfferings,
                isPurchasing = isPurchasing,
                statusMessage = statusMessage,
                onClickPrimary = onClickPrimary,
                onClickRestore = onClickRestore,
                onClickTerms = onClickTerms,
                onClickPrivacy = onClickPrivacy
            )
        } else {
            PaywallStackedLayout(
                paywallHeader = paywallHeader,
                isTabletPortrait = deviceType != PHONE,
                formattedPrice = formattedPrice,
                hasSelectedPackage = hasSelectedPackage,
                isLoadingOfferings = isLoadingOfferings,
                isPurchasing = isPurchasing,
                statusMessage = statusMessage,
                onClickPrimary = onClickPrimary,
                onClickRestore = onClickRestore,
                onClickTerms = onClickTerms,
                onClickPrivacy = onClickPrivacy
            )
        }

        // Floating Top-Right Close Button
        val closeBgModifier = if (isWideTablet) {
            Modifier
                .background(
                    color = colors.blackWhite.copy(alpha = 0.08f),
                    shape = CircleShape
                )
        } else {
            Modifier
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            MeverBlack.copy(alpha = 0.55f),
                            MeverBlack.copy(alpha = 0.35f)
                        )
                    ),
                    shape = CircleShape
                )
                .border(
                    width = Dp1,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            MeverWhite.copy(alpha = 0.3f),
                            MeverWhite.copy(alpha = 0.08f)
                        )
                    ),
                    shape = CircleShape
                )
        }

        Box(
            modifier = Modifier
                .align(TopEnd)
                .statusBarsPadding()
                .padding(end = if (isWideTablet) Dp24 else Dp16, top = if (isWideTablet) Dp16 else Dp8)
                .size(Dp40)
                .clip(CircleShape)
                .then(closeBgModifier)
                .clickable(enabled = isPurchasing.not(), onClick = onClickClose),
            contentAlignment = Center
        ) {
            Icon(
                modifier = Modifier.size(Dp20),
                imageVector = ImageVector.vectorResource(R.drawable.ic_clear),
                contentDescription = "Close",
                tint = if (isWideTablet) colors.blackWhite else MeverWhite.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun PaywallTabletSplitLayout(
    paywallHeader: Int,
    formattedPrice: String?,
    hasSelectedPackage: Boolean,
    isLoadingOfferings: Boolean,
    isPurchasing: Boolean,
    statusMessage: String?,
    onClickPrimary: () -> Unit,
    onClickRestore: () -> Unit,
    onClickTerms: () -> Unit,
    onClickPrivacy: () -> Unit
) {
    val scrollState = rememberScrollState()

    Row(modifier = Modifier.fillMaxSize()) {
        // Left Hero Artwork + Brand Pitch Pane
        Box(
            modifier = Modifier
                .weight(0.46f)
                .fillMaxHeight()
        ) {
            Image(
                modifier = Modifier.fillMaxSize(),
                painter = painterResource(paywallHeader),
                contentDescription = null,
                contentScale = Crop,
                alignment = BiasAlignment(horizontalBias = 0.72f, verticalBias = 0f)
            )
            if (isDarkMode) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MeverBlack.copy(alpha = 0.25f))
                )
            }
            // Horizontal fade-out on right edge into the right pane
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to MeverTransparent,
                                0.58f to MeverTransparent,
                                0.85f to colors.whiteDark.copy(alpha = 0.7f),
                                1.0f to colors.whiteDark
                            )
                        )
                    )
            )
            // Vertical fade-out at bottom for crisp headline legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to MeverTransparent,
                                0.42f to MeverTransparent,
                                0.65f to colors.whiteDark.copy(alpha = 0.88f),
                                0.80f to colors.whiteDark.copy(alpha = 0.98f),
                                1.0f to colors.whiteDark
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(BottomStart)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(Dp32),
                verticalArrangement = spacedBy(Dp10)
            ) {
                Row(
                    modifier = Modifier
                        .clip(PaywallPillShape)
                        .background(colors.alwaysPurple.copy(alpha = 0.12f))
                        .border(
                            width = Dp1,
                            color = colors.alwaysPurple.copy(alpha = 0.35f),
                            shape = PaywallPillShape
                        )
                        .padding(horizontal = Dp14, vertical = Dp6),
                    verticalAlignment = CenterVertically,
                    horizontalArrangement = spacedBy(Dp6)
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_crown),
                        contentDescription = null,
                        tint = colors.alwaysPurple,
                        modifier = Modifier.size(Dp16)
                    )
                    Text(
                        text = stringResource(R.string.mever_pro),
                        style = typography.labelBold1,
                        color = colors.alwaysPurple
                    )
                }
                Text(
                    text = stringResource(R.string.paywall_title),
                    style = typography.h1,
                    color = colors.blackWhite
                )
                Text(
                    text = stringResource(R.string.paywall_desc),
                    style = typography.body1,
                    color = colors.blackWhite.copy(alpha = 0.7f)
                )
            }
        }

        // Right Interactive Checkout Pane
        Box(
            modifier = Modifier
                .weight(0.54f)
                .fillMaxHeight()
                .background(colors.whiteDark)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = Dp32, vertical = Dp24)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(scrollState),
                    verticalArrangement = ArrangementCenter
                ) {
                    Spacer(modifier = Modifier.height(Dp24))
                    PaywallBenefitsSection()
                    Spacer(modifier = Modifier.height(Dp24))
                }

                PaywallCheckoutFooter(
                    formattedPrice = formattedPrice,
                    hasSelectedPackage = hasSelectedPackage,
                    isLoadingOfferings = isLoadingOfferings,
                    isPurchasing = isPurchasing,
                    statusMessage = statusMessage,
                    isLargeScreen = true,
                    onClickPrimary = onClickPrimary,
                    onClickRestore = onClickRestore,
                    onClickTerms = onClickTerms,
                    onClickPrivacy = onClickPrivacy
                )
            }
        }
    }
}

@Composable
private fun PaywallStackedLayout(
    paywallHeader: Int,
    isTabletPortrait: Boolean,
    formattedPrice: String?,
    hasSelectedPackage: Boolean,
    isLoadingOfferings: Boolean,
    isPurchasing: Boolean,
    statusMessage: String?,
    onClickPrimary: () -> Unit,
    onClickRestore: () -> Unit,
    onClickTerms: () -> Unit,
    onClickPrivacy: () -> Unit
) {
    val isDarkMode = isDarkMode
    val scrollState = rememberScrollState()
    val showDivider by remember {
        derivedStateOf { scrollState.canScrollForward }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState),
            horizontalAlignment = CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isTabletPortrait) 280.dp else Dp200)
                    .clip(PaywallHeaderBottomShape)
            ) {
                MeverImage(
                    modifier = Modifier.fillMaxSize(),
                    source = paywallHeader,
                    contentScale = Crop
                )
                if (isDarkMode) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MeverBlack.copy(alpha = 0.25f))
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    MeverTransparent,
                                    MeverTransparent,
                                    colors.whiteDark.copy(alpha = 0.3f),
                                    colors.whiteDark.copy(alpha = 0.85f),
                                    colors.whiteDark.copy(alpha = 0.95f)
                                )
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .then(
                        if (isTabletPortrait) Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                        else Modifier.fillMaxWidth()
                    )
                    .padding(
                        horizontal = if (isTabletPortrait) Dp32 else Dp20,
                        vertical = Dp8
                    ),
                horizontalAlignment = CenterHorizontally,
                verticalArrangement = spacedBy(Dp16)
            ) {
                Row(
                    modifier = Modifier
                        .clip(PaywallPillShape)
                        .background(colors.alwaysPurple.copy(alpha = 0.12f))
                        .border(
                            width = Dp1,
                            color = colors.alwaysPurple.copy(alpha = 0.35f),
                            shape = PaywallPillShape
                        )
                        .padding(horizontal = Dp14, vertical = Dp6),
                    verticalAlignment = CenterVertically,
                    horizontalArrangement = spacedBy(Dp6)
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_crown),
                        contentDescription = null,
                        tint = colors.alwaysPurple,
                        modifier = Modifier.size(Dp16)
                    )
                    Text(
                        text = stringResource(R.string.mever_pro),
                        style = typography.labelBold1,
                        color = colors.alwaysPurple
                    )
                }

                Column(
                    horizontalAlignment = CenterHorizontally,
                    verticalArrangement = spacedBy(Dp6)
                ) {
                    Text(
                        text = stringResource(R.string.paywall_title),
                        style = typography.h3.copy(fontSize = Sp22),
                        color = colors.blackWhite,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.paywall_desc),
                        style = typography.body2,
                        color = colors.blackWhite.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = Dp10)
                    )
                }

                PaywallBenefitsSection()

                Spacer(modifier = Modifier.height(Dp12))
            }
        }

        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = Dp1,
                color = colors.blackWhite.copy(alpha = 0.1f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.whiteDark)
                .navigationBarsPadding(),
            horizontalAlignment = CenterHorizontally
        ) {
            PaywallCheckoutFooter(
                modifier = Modifier
                    .then(
                        if (isTabletPortrait) Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                        else Modifier.fillMaxWidth()
                    )
                    .padding(
                        horizontal = if (isTabletPortrait) Dp32 else Dp20,
                        vertical = Dp12
                    ),
                formattedPrice = formattedPrice,
                hasSelectedPackage = hasSelectedPackage,
                isLoadingOfferings = isLoadingOfferings,
                isPurchasing = isPurchasing,
                statusMessage = statusMessage,
                isLargeScreen = isTabletPortrait,
                onClickPrimary = onClickPrimary,
                onClickRestore = onClickRestore,
                onClickTerms = onClickTerms,
                onClickPrivacy = onClickPrivacy
            )
        }
    }
}

@Composable
private fun PaywallCheckoutFooter(
    formattedPrice: String?,
    hasSelectedPackage: Boolean,
    isLoadingOfferings: Boolean,
    isPurchasing: Boolean,
    statusMessage: String?,
    isLargeScreen: Boolean,
    onClickPrimary: () -> Unit,
    onClickRestore: () -> Unit,
    onClickTerms: () -> Unit,
    onClickPrivacy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = CenterHorizontally,
        verticalArrangement = spacedBy(Dp10)
    ) {
        Column(
            horizontalAlignment = CenterHorizontally,
            verticalArrangement = spacedBy(Dp2)
        ) {
            Text(
                text = when {
                    isLoadingOfferings -> stringResource(R.string.please_wait)
                    formattedPrice != null -> "$formattedPrice ${stringResource(R.string.per_month)}"
                    else -> stringResource(R.string.unable_to_load_packages)
                },
                style = typography.bodyBold1,
                color = colors.blackWhite,
                textAlign = TextAlign.Center
            )
            if (hasSelectedPackage) {
                Text(
                    text = stringResource(R.string.cancel_anytime_google_play),
                    style = typography.label3,
                    color = colors.blackWhite.copy(alpha = 0.6f)
                )
            }
        }

        if (statusMessage.isNullOrBlank().not()) {
            Text(
                text = statusMessage,
                style = typography.body2,
                color = colors.alwaysPurple,
                textAlign = TextAlign.Center
            )
        }

        MeverButton(
            title = stringResource(
                if (hasSelectedPackage || isLoadingOfferings) R.string.continue_label
                else R.string.retry
            ),
            buttonType = MeverButtonType.Filled(
                backgroundColor = colors.alwaysPurple,
                contentColor = colors.alwaysWhiteBlack
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isLargeScreen) Dp52 else Dp48),
            shape = PaywallCtaShape,
            textStyle = typography.bodyBold1,
            isEnabled = isPurchasing.not(),
            isLoading = isPurchasing || isLoadingOfferings,
            trailingIcon = if (hasSelectedPackage) painterResource(R.drawable.ic_arrow_started) else null,
            trailingIconSize = Dp18,
            iconSpacing = Dp8,
            onClick = onClickPrimary
        )

        Row(
            horizontalArrangement = spacedBy(Dp16),
            verticalAlignment = CenterVertically
        ) {
            Text(
                text = stringResource(R.string.restore_purchases),
                style = typography.label2,
                color = colors.alwaysGray,
                modifier = Modifier.clickable(enabled = isPurchasing.not(), onClick = onClickRestore)
            )
            Text(
                text = "•",
                style = typography.label2,
                color = colors.alwaysGray
            )
            Text(
                text = stringResource(R.string.terms),
                style = typography.label2,
                color = colors.alwaysGray,
                modifier = Modifier.clickable(onClick = onClickTerms)
            )
            Text(
                text = "•",
                style = typography.label2,
                color = colors.alwaysGray
            )
            Text(
                text = stringResource(R.string.privacy),
                style = typography.label2,
                color = colors.alwaysGray,
                modifier = Modifier.clickable(onClick = onClickPrivacy)
            )
        }
    }
}

@Composable
private fun PaywallBenefitsSection() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(PaywallBenefitsCardShape)
            .border(
                width = Dp1,
                color = colors.alwaysPurple.copy(alpha = 0.25f),
                shape = PaywallBenefitsCardShape
            ),
        color = colors.lightPurpleDarkGray
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Dp6)
        ) {
            PaywallBenefits.forEachIndexed { index, benefit ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dp16, vertical = Dp10),
                    verticalAlignment = CenterVertically,
                    horizontalArrangement = spacedBy(Dp14)
                ) {
                    Box(
                        modifier = Modifier
                            .size(Dp40)
                            .clip(PaywallIconBoxShape)
                            .background(
                                if (isDarkMode) colors.whiteDarkGray
                                else MeverWhite
                            )
                            .border(
                                width = Dp1,
                                color = colors.alwaysPurple.copy(alpha = 0.15f),
                                shape = PaywallIconBoxShape
                            ),
                        contentAlignment = Center
                    ) {
                        Icon(
                            imageVector = ImageVector.vectorResource(benefit.iconRes),
                            contentDescription = stringResource(benefit.titleRes),
                            tint = colors.alwaysPurple,
                            modifier = Modifier.size(Dp20)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = spacedBy(Dp2)
                    ) {
                        Text(
                            text = stringResource(benefit.titleRes),
                            style = typography.bodyBold2,
                            color = colors.blackWhite
                        )
                        Text(
                            text = stringResource(benefit.descRes),
                            style = typography.label2,
                            color = colors.blackWhite.copy(alpha = 0.65f)
                        )
                    }

                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_round_checked),
                        contentDescription = "Included in Pro",
                        tint = colors.alwaysPurple,
                        modifier = Modifier.size(Dp18)
                    )
                }

                if (index < PaywallBenefits.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dp16),
                        thickness = Dp1,
                        color = colors.blackWhite.copy(alpha = 0.06f)
                    )
                }
            }
        }
    }
}
