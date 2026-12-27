package com.dapascript.mever.feature.home.screen.attr

import androidx.compose.runtime.Composable
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.navigation.route.AiScreenRoute.AiBackgroundRemovalRoute
import com.dapascript.mever.core.navigation.route.AiScreenRoute.AiImageGeneratorLandingRoute
import com.dapascript.mever.core.navigation.route.ExploreScreenRoute.ArtImageRoute
import com.dapascript.mever.core.navigation.route.ExploreScreenRoute.ImageFinderRoute
import com.dapascript.mever.core.navigation.route.HomeScreenRoute.HomeQuickToolsRoute.FeatureCard.QuickToolsType
import com.dapascript.mever.core.navigation.route.HomeScreenRoute.HomeQuickToolsRoute.FeatureCard.QuickToolsType.AI_IMAGE
import com.dapascript.mever.core.navigation.route.HomeScreenRoute.HomeQuickToolsRoute.FeatureCard.QuickToolsType.ART_IMAGE
import com.dapascript.mever.core.navigation.route.HomeScreenRoute.HomeQuickToolsRoute.FeatureCard.QuickToolsType.AUDIO_EXTRACTOR
import com.dapascript.mever.core.navigation.route.HomeScreenRoute.HomeQuickToolsRoute.FeatureCard.QuickToolsType.FIND_IMAGE
import com.dapascript.mever.core.navigation.route.HomeScreenRoute.HomeQuickToolsRoute.FeatureCard.QuickToolsType.REMOVE_BG
import com.dapascript.mever.core.navigation.route.HomeScreenRoute.HomeQuickToolsRoute.FeatureCard.QuickToolsType.WA
import com.dapascript.mever.core.navigation.route.HomeScreenRoute.VideoToMp3Route
import com.dapascript.mever.core.navigation.route.WaScreenRoute.WaStatusLandingRoute

internal object HomeLandingScreenAttr {
    @Composable
    internal fun QuickToolsType.getCardColor() = when (this) {
        WA -> colors.lightGreenDarkGray
        REMOVE_BG -> colors.lightPurpleDarkGray
        FIND_IMAGE -> colors.lightOrangeDarkGray
        AI_IMAGE -> colors.lightPinkDarkGray
        ART_IMAGE -> colors.lightBlueDarkGray
        AUDIO_EXTRACTOR -> colors.lightRedDarkGray
    }

    internal fun QuickToolsType.getRoute() = when (this) {
        WA -> WaStatusLandingRoute
        REMOVE_BG -> AiBackgroundRemovalRoute
        FIND_IMAGE -> ImageFinderRoute
        AI_IMAGE -> AiImageGeneratorLandingRoute
        ART_IMAGE -> ArtImageRoute
        AUDIO_EXTRACTOR -> VideoToMp3Route
    }
}