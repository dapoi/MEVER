package com.dapascript.mever.core.navigation.route

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface CollectionScreenRoute : NavKey {
    @Serializable
    data object CollectionLandingRoute : CollectionScreenRoute

    @Serializable
    data class CollectionContentDetailRoute(
        val contents: List<Content>,
        val initialIndex: Int
    ) : CollectionScreenRoute {
        @Serializable
        data class Content(
            val id: Int,
            val isVideo: Boolean,
            val fileName: String,
            val media: String,
            val isDownloadable: Boolean = false,
            val isPreview: Boolean = false,
            val isDeletable: Boolean = true
        )
    }
}