package com.dapascript.mever.feature.quicktool.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.dapascript.mever.core.navigation.base.BaseNavGraph
import com.dapascript.mever.core.navigation.helper.Navigator
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolAiBackgroundRemovalRoute
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolAiImageGeneratorRoute
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolAiImageGeneratorResultRoute
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolArtImageRoute
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolImageFinderRoute
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolLandingRoute
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolMediaOptimizerRoute
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolVideoToAudioRoute
import com.dapascript.mever.core.navigation.route.QuickToolScreenRoute.QuickToolWaStatusRoute
import com.dapascript.mever.feature.quicktool.screen.QuickToolAiBackgroundRemovalScreen
import com.dapascript.mever.feature.quicktool.screen.QuickToolAiImageGeneratorScreen
import com.dapascript.mever.feature.quicktool.screen.QuickToolAiImageGeneratorResultScreen
import com.dapascript.mever.feature.quicktool.screen.QuickToolArtImageScreen
import com.dapascript.mever.feature.quicktool.screen.QuickToolImageFinderScreen
import com.dapascript.mever.feature.quicktool.screen.QuickToolLandingScreen
import com.dapascript.mever.feature.quicktool.screen.QuickToolMediaOptimizerScreen
import com.dapascript.mever.feature.quicktool.screen.QuickToolVideoToAudioScreen
import com.dapascript.mever.feature.quicktool.screen.QuickToolWaStatusScreen
import javax.inject.Inject

internal class QuickToolNavGraphImpl @Inject constructor() : BaseNavGraph {
    override fun EntryProviderScope<NavKey>.createGraph(navigator: Navigator) {
        entry<QuickToolLandingRoute> { args -> QuickToolLandingScreen(navigator, args) }
        entry<QuickToolMediaOptimizerRoute> { QuickToolMediaOptimizerScreen(navigator) }
        entry<QuickToolVideoToAudioRoute> { QuickToolVideoToAudioScreen(navigator) }
        entry<QuickToolAiImageGeneratorRoute> { QuickToolAiImageGeneratorScreen(navigator) }
        entry<QuickToolAiImageGeneratorResultRoute> { args ->
            QuickToolAiImageGeneratorResultScreen(navigator = navigator, args = args)
        }
        entry<QuickToolAiBackgroundRemovalRoute> { QuickToolAiBackgroundRemovalScreen(navigator) }
        entry<QuickToolImageFinderRoute> { QuickToolImageFinderScreen(navigator) }
        entry<QuickToolArtImageRoute> { QuickToolArtImageScreen(navigator) }
        entry<QuickToolWaStatusRoute> { QuickToolWaStatusScreen(navigator) }
    }
}
