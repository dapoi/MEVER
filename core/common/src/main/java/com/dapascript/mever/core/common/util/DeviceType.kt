package com.dapascript.mever.core.common.util

import androidx.compose.foundation.layout.BoxWithConstraintsScope
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp720
import com.dapascript.mever.core.common.ui.theme.Dimens.Dp840

enum class DeviceType {
    PHONE, TABLET, DESKTOP
}

fun BoxWithConstraintsScope.isWideTablet(deviceType: DeviceType): Boolean =
    deviceType != DeviceType.PHONE && (maxWidth >= Dp840 || (maxWidth >= Dp720 && maxWidth > maxHeight))