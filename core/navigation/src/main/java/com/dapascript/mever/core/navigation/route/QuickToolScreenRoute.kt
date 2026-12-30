package com.dapascript.mever.core.navigation.route

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation3.runtime.NavKey
import com.dapascript.mever.core.common.ui.theme.MeverLightBlue
import com.dapascript.mever.core.common.ui.theme.MeverLightGreen
import com.dapascript.mever.core.common.ui.theme.MeverLightOrange
import com.dapascript.mever.core.common.ui.theme.MeverLightPink
import com.dapascript.mever.core.common.ui.theme.MeverLightPurple
import com.dapascript.mever.core.common.ui.theme.MeverLightRed
import com.dapascript.mever.core.common.ui.theme.MeverLightTeal
import com.dapascript.mever.core.common.ui.theme.MeverPurple
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.colors
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.isDarkMode
import com.dapascript.mever.core.common.ui.theme.MeverThemeAttr.isDoodle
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
                MEDIA_OPTIMIZER, WA, REMOVE_BG, FIND_IMAGE, AI_IMAGE, ART_IMAGE, AUDIO_EXTRACTOR;

                val isPro: Boolean
                    get() = this == MEDIA_OPTIMIZER

                @Composable
                fun getCardColor() = when {
                    isDoodle -> colors.lightPurpleDarkGray
                    isDarkMode -> when (this) {
                        MEDIA_OPTIMIZER -> Color(0xFF00A884)
                        WA -> Color(0xFF25D366)
                        REMOVE_BG -> MeverPurple
                        FIND_IMAGE -> Color(0xFFF59E0B)
                        AI_IMAGE -> Color(0xFFD946EF)
                        ART_IMAGE -> Color(0xFF38BDF8)
                        AUDIO_EXTRACTOR -> Color(0xFFEF4444)
                    }
                    else -> when (this) {
                        MEDIA_OPTIMIZER -> MeverLightTeal
                        WA -> MeverLightGreen
                        REMOVE_BG -> MeverLightPurple
                        FIND_IMAGE -> MeverLightOrange
                        AI_IMAGE -> MeverLightPink
                        ART_IMAGE -> MeverLightBlue
                        AUDIO_EXTRACTOR -> MeverLightRed
                    }
                }

                fun getRoute(): QuickToolScreenRoute = when (this) {
                    MEDIA_OPTIMIZER -> QuickToolMediaOptimizerRoute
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
    data object QuickToolMediaOptimizerRoute : QuickToolScreenRoute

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
