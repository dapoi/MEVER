package com.dapascript.mever.feature.setting.screen.attr

internal object SettingSubscriptionDetailAttr {
    const val PLAY_STORE_SUBSCRIPTION_URL =
        "https://play.google.com/store/account/subscriptions?package=com.dapascript.mever"

    internal data class SubscriptionBenefitItem(
        val iconRes: Int,
        val titleRes: Int,
        val descRes: Int
    )
}
