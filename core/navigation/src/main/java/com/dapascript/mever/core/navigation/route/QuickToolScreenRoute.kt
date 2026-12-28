package com.dapascript.mever.core.navigation.route

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import kotlinx.serialization.Serializable

@Serializable
sealed interface QuickToolScreenRoute : NavKey {
    @Serializable
    data class QuickToolLandingRoute(val featureCards: List<FeatureCard>) : QuickToolScreenRoute {
        @Serializable
        data class FeatureCard(
            val featureName: String,
            val featureDesc: String,
            val icon: Int,
            val toolsType: QuickToolType
        ) {
            @Serializable
            enum class QuickToolType {
                WA, REMOVE_BG, FIND_IMAGE, AI_IMAGE, ART_IMAGE, AUDIO_EXTRACTOR;

                @Composable
                fun getCardColor() = when (this) {
                    WA -> colors.lightGreenDarkGray
                    REMOVE_BG -> colors.lightPurpleDarkGray
                    FIND_IMAGE -> colors.lightOrangeDarkGray
                    AI_IMAGE -> colors.lightPinkDarkGray
                    ART_IMAGE -> colors.lightBlueDarkGray
                    AUDIO_EXTRACTOR -> colors.lightRedDarkGray
                }

                fun getRoute(): QuickToolScreenRoute = when (this) {
                    WA -> QuickToolWaStatusRoute
                    REMOVE_BG -> QuickToolAiBackgroundRemovalRoute
                    FIND_IMAGE -> QuickToolImageFinderRoute
                    AI_IMAGE -> QuickToolAiImageGeneratorRoute
                    ART_IMAGE -> QuickToolArtImageRoute
                    AUDIO_EXTRACTOR -> QuickToolVideoToAudioRoute
                }
            }
        }
    }

    @Serializable
    data object QuickToolVideoToAudioRoute : QuickToolScreenRoute

    @Serializable
    data object QuickToolAiImageGeneratorRoute : QuickToolScreenRoute

    @Serializable
    data class QuickToolAiImageGeneratorResultRoute(
        val prompt: String,
        val artStyle: String,
        val imageResponse: String = "",
        val isFromDeeplink: Boolean = false
    ) : QuickToolScreenRoute

    @Serializable
    data object QuickToolAiBackgroundRemovalRoute : QuickToolScreenRoute

    @Serializable
    data object QuickToolImageFinderRoute : QuickToolScreenRoute

    @Serializable
    data object QuickToolArtImageRoute : QuickToolScreenRoute

    @Serializable
    data object QuickToolWaStatusRoute : QuickToolScreenRoute
}
