package com.dapascript.mever.feature.setting.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.Alignment.Companion.TopEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.base.BaseScreen
import com.dapascript.mever.core.common.ui.attr.MeverButtonAttr.MeverButtonType
import com.dapascript.mever.core.common.ui.attr.MeverTopBarAttr.TopBarArgs
import com.dapascript.mever.core.common.ui.component.MeverButton
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp1
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp12
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp14
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp16
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp18
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp2
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp20
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp3
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp32
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp4
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp40
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp48
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp6
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp60
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp8
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.isDarkMode
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.typography
import com.dapascript.mever.core.common.ui.theme.MeverWhite
import com.dapascript.mever.core.common.util.DeviceType.PHONE
import com.dapascript.mever.core.common.util.LocalDeviceType
import com.dapascript.mever.core.common.util.navigateToBrowser
import com.dapascript.mever.core.common.util.state.collectAsStateValue
import com.dapascript.mever.core.navigation.helper.Navigator
import com.dapascript.mever.feature.setting.viewmodel.SettingSubscriptionDetailViewModel
import androidx.compose.ui.unit.dp
import com.dapascript.mever.feature.setting.screen.attr.SettingSubscriptionDetailAttr.PLAY_STORE_SUBSCRIPTION_URL
import com.dapascript.mever.feature.setting.screen.attr.SettingSubscriptionDetailAttr.SubscriptionBenefitItem

@Composable
internal fun SettingSubscriptionDetailScreen(
    navigator: Navigator,
    isEmbedded: Boolean = false,
    viewModel: SettingSubscriptionDetailViewModel = hiltViewModel()
) = with(viewModel) {
    val context = LocalContext.current
    val deviceType = LocalDeviceType.current
    val expirationDateStr = expirationDateString.collectAsStateValue()
    val willRenew = proWillRenew.collectAsStateValue()

    val screenContent: @Composable () -> Unit = {
        SettingSubscriptionDetailContent(
            expirationDateStr = expirationDateStr,
            willRenew = willRenew,
            isEmbedded = isEmbedded,
            onManageSubscriptionClick = {
                navigateToBrowser(context, PLAY_STORE_SUBSCRIPTION_URL)
            }
        )
    }

    if (isEmbedded) {
        screenContent()
    } else {
        BaseScreen(
            lockOrientation = deviceType == PHONE,
            topBarArgs = TopBarArgs(title = stringResource(R.string.subscription_details)),
            onBackHandler = { navigator.navigateBack() },
            content = screenContent
        )
    }
}

@Composable
internal fun SettingSubscriptionDetailContent(
    expirationDateStr: String?,
    willRenew: Boolean,
    onManageSubscriptionClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEmbedded: Boolean = false
) {
    val deviceType = LocalDeviceType.current
    val scrollState = rememberScrollState()
    val showTopDivider by remember {
        derivedStateOf { scrollState.canScrollBackward }
    }
    val showBottomDivider by remember {
        derivedStateOf { scrollState.canScrollForward }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .then(if (isEmbedded) Modifier else Modifier.padding(top = Dp60))
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .then(
                        if (deviceType == PHONE || isEmbedded) Modifier.fillMaxWidth()
                        else Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxWidth()
                    )
                    .verticalScroll(scrollState)
                    .padding(horizontal = if (deviceType == PHONE) Dp20 else Dp32, vertical = Dp16),
                verticalArrangement = spacedBy(Dp20)
            ) {
                MembershipPassCard(
                    expirationDateStr = expirationDateStr,
                    willRenew = willRenew
                )

                IncludedBenefitsSection()

                GooglePlayInfoCard()

                Spacer(modifier = Modifier.height(Dp4))
            }

            if (showTopDivider && isEmbedded.not()) {
                HorizontalDivider(
                    modifier = Modifier
                        .align(TopCenter)
                        .fillMaxWidth()
                        .shadow(Dp3),
                    thickness = Dp1,
                    color = colors.blackWhite.copy(alpha = 0.12f)
                )
            }
        }

        SubscriptionBottomBar(
            showDivider = showBottomDivider,
            onManageSubscriptionClick = onManageSubscriptionClick
        )
    }
}

@Composable
private fun MembershipPassCard(
    expirationDateStr: String?,
    willRenew: Boolean
) {
    val accent = colors.alwaysPurple
    val onAccent = colors.alwaysWhiteBlack

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dp24))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        accent,
                        accent.copy(alpha = 0.84f)
                    )
                )
            )
            .border(
                width = Dp1,
                color = onAccent.copy(alpha = 0.18f),
                shape = RoundedCornerShape(Dp24)
            )
    ) {
        // Subtle decorative background glow & crown watermark
        Box(
            modifier = Modifier
                .align(TopEnd)
                .offset(x = 32.dp, y = (-28).dp)
                .size(140.dp)
                .clip(CircleShape)
                .background(onAccent.copy(alpha = 0.08f))
        )
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_crown),
            contentDescription = null,
            tint = onAccent.copy(alpha = 0.09f),
            modifier = Modifier
                .align(TopEnd)
                .offset(x = 12.dp, y = 10.dp)
                .size(96.dp)
                .rotate(16f)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dp20),
            verticalArrangement = spacedBy(Dp18)
        ) {
            // Header row: Crown badge + Active status pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = SpaceBetween,
                verticalAlignment = CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(Dp48)
                        .clip(RoundedCornerShape(Dp14))
                        .background(onAccent.copy(alpha = 0.18f))
                        .border(
                            width = Dp1,
                            color = onAccent.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(Dp14)
                        ),
                    contentAlignment = Center
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_crown),
                        contentDescription = stringResource(R.string.mever_pro),
                        tint = onAccent,
                        modifier = Modifier.size(Dp24)
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Dp20))
                        .background(onAccent.copy(alpha = 0.18f))
                        .border(
                            width = Dp1,
                            color = onAccent.copy(alpha = 0.28f),
                            shape = RoundedCornerShape(Dp20)
                        )
                        .padding(horizontal = Dp12, vertical = Dp6),
                    verticalAlignment = CenterVertically,
                    horizontalArrangement = spacedBy(Dp6)
                ) {
                    Box(
                        modifier = Modifier
                            .size(Dp6)
                            .clip(CircleShape)
                            .background(onAccent)
                    )
                    Text(
                        text = stringResource(R.string.active),
                        style = typography.labelBold1,
                        color = onAccent
                    )
                }
            }

            // Membership Title & Subtitle
            Column(verticalArrangement = spacedBy(Dp4)) {
                Text(
                    text = stringResource(R.string.mever_pro),
                    style = typography.h2,
                    color = onAccent
                )
                Text(
                    text = stringResource(R.string.pro_membership_active),
                    style = typography.body2,
                    color = onAccent.copy(alpha = 0.82f)
                )
            }

            // Renewal / Expiration Pill
            expirationDateStr?.let { dateStr ->
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Dp12))
                        .background(onAccent.copy(alpha = 0.14f))
                        .border(
                            width = Dp1,
                            color = onAccent.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(Dp12)
                        )
                        .padding(horizontal = Dp12, vertical = Dp8),
                    verticalAlignment = CenterVertically,
                    horizontalArrangement = spacedBy(Dp8)
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_calendar),
                        contentDescription = null,
                        tint = onAccent,
                        modifier = Modifier.size(Dp16)
                    )
                    Text(
                        text = if (willRenew) {
                            stringResource(R.string.renews_on, dateStr)
                        } else {
                            stringResource(R.string.expires_on, dateStr)
                        },
                        style = typography.labelBold1,
                        color = onAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun IncludedBenefitsSection() {
    val benefits = remember {
        listOf(
            SubscriptionBenefitItem(
                iconRes = R.drawable.ic_no_ads,
                titleRes = R.string.feature_no_ads,
                descRes = R.string.feature_no_ads_desc
            ),
            SubscriptionBenefitItem(
                iconRes = R.drawable.ic_media_optimizer,
                titleRes = R.string.feature_media_optimizer,
                descRes = R.string.feature_media_optimizer_desc
            ),
            SubscriptionBenefitItem(
                iconRes = R.drawable.ic_quick_download_notif,
                titleRes = R.string.quick_download_notif_title,
                descRes = R.string.feature_quick_download_desc
            ),
            SubscriptionBenefitItem(
                iconRes = R.drawable.ic_art_gallery,
                titleRes = R.string.feature_doodle_theme,
                descRes = R.string.feature_doodle_theme_desc
            )
        )
    }

    Column(verticalArrangement = spacedBy(Dp12)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = CenterVertically,
            horizontalArrangement = spacedBy(Dp12)
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                thickness = Dp1,
                color = colors.blackWhite.copy(alpha = 0.1f)
            )
            Text(
                text = stringResource(R.string.included_benefits),
                style = typography.labelBold1,
                color = colors.blackWhite.copy(alpha = 0.6f)
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                thickness = Dp1,
                color = colors.blackWhite.copy(alpha = 0.1f)
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Dp20))
                .border(
                    width = Dp1,
                    color = colors.alwaysPurple.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(Dp20)
                ),
            color = colors.lightPurpleDarkGray
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Dp6)
            ) {
                benefits.forEachIndexed { index, (iconRes, titleRes, descRes) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dp16, vertical = Dp12),
                        verticalAlignment = CenterVertically,
                        horizontalArrangement = spacedBy(Dp14)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(Dp40)
                                .clip(RoundedCornerShape(Dp12))
                                .background(
                                    if (isDarkMode) colors.whiteDarkGray
                                    else MeverWhite
                                )
                                .border(
                                    width = Dp1,
                                    color = colors.alwaysPurple.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(Dp12)
                                ),
                            contentAlignment = Center
                        ) {
                            Icon(
                                imageVector = ImageVector.vectorResource(iconRes),
                                contentDescription = stringResource(titleRes),
                                tint = colors.alwaysPurple,
                                modifier = Modifier.size(Dp20)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = spacedBy(Dp2)
                        ) {
                            Text(
                                text = stringResource(titleRes),
                                style = typography.bodyBold2,
                                color = colors.blackWhite
                            )
                            Text(
                                text = stringResource(descRes),
                                style = typography.label2,
                                color = colors.blackWhite.copy(alpha = 0.65f)
                            )
                        }

                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.ic_round_checked),
                            contentDescription = stringResource(R.string.active),
                            tint = colors.alwaysPurple,
                            modifier = Modifier.size(Dp18)
                        )
                    }

                    if (index < benefits.lastIndex) {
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
}

@Composable
private fun GooglePlayInfoCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dp16))
            .background(colors.whiteDarkGray)
            .border(
                width = Dp1,
                color = colors.blackWhite.copy(alpha = 0.08f),
                shape = RoundedCornerShape(Dp16)
            )
            .padding(horizontal = Dp14, vertical = Dp12),
        verticalAlignment = CenterVertically,
        horizontalArrangement = spacedBy(Dp12)
    ) {
        Box(
            modifier = Modifier
                .size(Dp32)
                .clip(CircleShape)
                .background(colors.alwaysPurple.copy(alpha = 0.12f)),
            contentAlignment = Center
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_about),
                contentDescription = null,
                tint = colors.alwaysPurple,
                modifier = Modifier.size(Dp18)
            )
        }
        Text(
            text = stringResource(R.string.managed_via_google_play),
            style = typography.label2,
            color = colors.blackWhite.copy(alpha = 0.72f),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SubscriptionBottomBar(
    showDivider: Boolean,
    onManageSubscriptionClick: () -> Unit
) {
    val deviceType = LocalDeviceType.current

    if (showDivider) {
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = Dp1,
            color = colors.blackWhite.copy(alpha = 0.08f)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.whiteDark)
            .navigationBarsPadding(),
        horizontalAlignment = CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .then(
                    if (deviceType == PHONE) Modifier.fillMaxWidth()
                    else Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth()
                )
                .padding(horizontal = if (deviceType == PHONE) Dp20 else Dp32, vertical = Dp12),
            horizontalAlignment = CenterHorizontally,
            verticalArrangement = spacedBy(Dp8)
        ) {
            MeverButton(
                title = stringResource(R.string.manage_subscription),
                buttonType = MeverButtonType.Filled(
                    backgroundColor = colors.lightPurpleDarkGray,
                    contentColor = colors.alwaysPurple,
                    borderColor = colors.alwaysPurple.copy(alpha = 0.35f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dp48),
                shape = RoundedCornerShape(Dp24),
                textStyle = typography.bodyBold1,
                trailingIcon = painterResource(R.drawable.ic_link),
                trailingIconSize = Dp16,
                iconSpacing = Dp8,
                onClick = onManageSubscriptionClick
            )
            Text(
                text = stringResource(R.string.cancel_anytime_google_play),
                style = typography.label3,
                color = colors.blackWhite.copy(alpha = 0.55f),
                textAlign = TextAlign.Center
            )
        }
    }
}
