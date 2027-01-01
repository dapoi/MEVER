package com.dapascript.mever.feature.setting.screen.attr

import androidx.compose.foundation.shape.RoundedCornerShape
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp10
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp20
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp24
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp32

internal object SettingPaywallAttr {
    val PaywallPillShape = RoundedCornerShape(Dp20)
    val PaywallBenefitsCardShape = RoundedCornerShape(Dp20)
    val PaywallIconBoxShape = RoundedCornerShape(Dp10)
    val PaywallCtaShape = RoundedCornerShape(Dp24)
    val PaywallHeaderBottomShape = RoundedCornerShape(bottomStart = Dp32, bottomEnd = Dp32)

    internal data class PaywallBenefit(
        val iconRes: Int,
        val titleRes: Int,
        val descRes: Int
    )

    val PaywallBenefits = listOf(
        PaywallBenefit(
            iconRes = R.drawable.ic_no_ads,
            titleRes = R.string.feature_no_ads,
            descRes = R.string.feature_no_ads_desc
        ),
        PaywallBenefit(
            iconRes = R.drawable.ic_media_optimizer,
            titleRes = R.string.feature_media_optimizer,
            descRes = R.string.feature_media_optimizer_desc
        ),
        PaywallBenefit(
            iconRes = R.drawable.ic_quick_download_notif,
            titleRes = R.string.quick_download_notif_title,
            descRes = R.string.feature_quick_download_desc
        ),
        PaywallBenefit(
            iconRes = R.drawable.ic_art_gallery,
            titleRes = R.string.feature_doodle_theme,
            descRes = R.string.feature_doodle_theme_desc
        )
    )
}
