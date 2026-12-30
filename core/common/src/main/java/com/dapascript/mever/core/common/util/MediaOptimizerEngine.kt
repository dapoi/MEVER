package com.dapascript.mever.core.common.util

import android.content.Context

interface MediaOptimizerEngine {
    suspend fun inspectMedia(
        context: Context,
        uriOrPath: String
    ): Result<MediaInspectInfo>

    suspend fun optimizeMedia(
        context: Context,
        info: MediaInspectInfo,
        preset: OptimizationPreset,
        onProgress: (Float) -> Unit = {}
    ): Result<OptimizationResult>
}
