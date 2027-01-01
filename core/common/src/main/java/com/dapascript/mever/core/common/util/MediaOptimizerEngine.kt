package com.dapascript.mever.core.common.util

import android.content.Context
import com.dapascript.mever.core.common.util.storage.DownloadLocation

interface MediaOptimizerEngine {
    suspend fun inspectMedia(
        context: Context,
        uriOrPath: String
    ): Result<MediaInspectInfo>

    suspend fun optimizeMedia(
        context: Context,
        info: MediaInspectInfo,
        preset: OptimizationPreset,
        downloadLocation: DownloadLocation = DownloadLocation(),
        onProgress: (Float) -> Unit = {}
    ): Result<OptimizationResult>
}
