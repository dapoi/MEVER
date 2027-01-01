package com.dapascript.mever.feature.home.screen.attr

import androidx.compose.foundation.layout.PaddingValues
import com.dapascript.mever.core.common.util.PlatformType
import com.dapascript.mever.core.common.util.PlatformType.AI
import com.dapascript.mever.core.common.util.PlatformType.ALL
import com.dapascript.mever.core.common.util.PlatformType.ART
import com.dapascript.mever.core.common.util.PlatformType.DOUYIN
import com.dapascript.mever.core.common.util.PlatformType.EXPLORE
import com.dapascript.mever.core.common.util.PlatformType.FACEBOOK
import com.dapascript.mever.core.common.util.PlatformType.INSTAGRAM
import com.dapascript.mever.core.common.util.PlatformType.PINTEREST
import com.dapascript.mever.core.common.util.PlatformType.TIKTOK
import com.dapascript.mever.core.common.util.PlatformType.X
import com.dapascript.mever.core.common.util.PlatformType.YOUTUBE
import com.dapascript.mever.core.common.util.PlatformType.YOUTUBE_MUSIC

internal object HomeLandingScreenAttr {
    val ZeroPaddingValues = PaddingValues()
    val DisplayedPlatforms = listOf(FACEBOOK, INSTAGRAM, TIKTOK, X, PINTEREST)
    val ExcludedBadgePlatforms = setOf(AI, ALL, EXPLORE, YOUTUBE, YOUTUBE_MUSIC, DOUYIN)
    val OtherPlatformsCount = PlatformType.entries.count {
        it !in DisplayedPlatforms && it !in ExcludedBadgePlatforms
    }
    val AlwaysExcludedPlatforms = setOf(ART, AI, ALL, EXPLORE)
    val YouTubePlatforms = setOf(YOUTUBE, YOUTUBE_MUSIC)
}
