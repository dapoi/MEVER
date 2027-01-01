package com.dapascript.mever.core.common.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Bitmap.CompressFormat.JPEG
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.os.Build
import android.provider.OpenableColumns
import androidx.annotation.OptIn
import androidx.compose.runtime.Immutable
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import androidx.core.net.toUri
import androidx.exifinterface.media.ExifInterface
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.FrameDropEffect
import androidx.media3.effect.Presentation
import androidx.media3.transformer.AudioEncoderSettings
import androidx.media3.transformer.Composition
import androidx.media3.transformer.DefaultEncoderFactory
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.VideoEncoderSettings
import com.dapascript.mever.core.common.util.storage.DownloadLocation
import com.dapascript.mever.core.common.util.storage.StorageUtil.getDownloadFolder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

enum class MediaKind {
    VIDEO,
    PHOTO
}

enum class OptimizationPreset {
    BALANCED,
    HIGH_QUALITY,
    COMPACT
}

@Immutable
data class MediaInspectInfo(
    val uri: String,
    val fileName: String,
    val mediaKind: MediaKind,
    val mimeType: String,
    val width: Int,
    val height: Int,
    val durationMs: Long,
    val fileSizeBytes: Long,
    val videoBitrate: Int,
    val videoCodecLabel: String,
    val thumbnail: Bitmap?
) {
    val resolutionLabel: String
        get() = if (width > 0 && height > 0) "${width}×${height}" else "—"

    val shortSide: Int
        get() = min(width, height)

    val longSide: Int
        get() = max(width, height)

    val isAlreadyH264: Boolean
        get() = videoCodecLabel.equals("H.264", ignoreCase = true)
}

@Immutable
data class OptimizationResult(
    val file: File?,
    val outputWidth: Int,
    val outputHeight: Int,
    val originalSizeBytes: Long,
    val outputSizeBytes: Long,
    val mediaKind: MediaKind,
    val savedPercent: Int,
    val isAlreadyOptimal: Boolean = false
)

object MediaOptimizerProcessor : MediaOptimizerEngine {

    private const val MAX_THUMBNAIL_DIMENSION = 960
    private const val DEFAULT_AUDIO_BITRATE_BPS = 128_000
    private const val COMPACT_AUDIO_BITRATE_BPS = 96_000
    private const val MIN_VIDEO_BITRATE_BPS = 150_000
    private const val BYTES_PER_MB = 1024L * 1024L
    private const val BALANCED_VIDEO_TARGET_BYTES = (13.5 * BYTES_PER_MB).toLong()
    private const val HIGH_QUALITY_VIDEO_TARGET_BYTES = 26L * BYTES_PER_MB
    private const val COMPACT_VIDEO_TARGET_BYTES = 8L * BYTES_PER_MB

    fun calculateTargetShortSide(
        info: MediaInspectInfo,
        preset: OptimizationPreset
    ): Int {
        val presetMaxShortSide = when (preset) {
            OptimizationPreset.BALANCED -> 720
            OptimizationPreset.HIGH_QUALITY -> 1080
            OptimizationPreset.COMPACT -> if (info.durationMs > 60_000L) 480 else 540
        }
        val sourceShort = info.shortSide
        val resolved = if (sourceShort > 0) min(sourceShort, presetMaxShortSide) else presetMaxShortSide
        // Ensure even dimension for H.264 hardware encoder compatibility
        return (resolved and 1.inv()).coerceAtLeast(240)
    }

    fun calculateTargetAudioBitrate(preset: OptimizationPreset): Int = when (preset) {
        OptimizationPreset.COMPACT -> COMPACT_AUDIO_BITRATE_BPS
        OptimizationPreset.BALANCED,
        OptimizationPreset.HIGH_QUALITY -> DEFAULT_AUDIO_BITRATE_BPS
    }

    fun calculateTargetVideoBitrate(
        info: MediaInspectInfo,
        preset: OptimizationPreset
    ): Int {
        val durationSec = (info.durationMs / 1000.0).coerceAtLeast(1.0)
        val targetAudioBps = calculateTargetAudioBitrate(preset)

        val sizeDerivedTotalBps = if (info.fileSizeBytes > 0L && info.durationMs > 0L) {
            ((info.fileSizeBytes * 8.0) / durationSec).roundToInt()
        } else 0
        val overallSourceBps = when {
            sizeDerivedTotalBps > 0 && info.videoBitrate > 0 -> min(sizeDerivedTotalBps, info.videoBitrate)
            sizeDerivedTotalBps > 0 -> sizeDerivedTotalBps
            info.videoBitrate > 0 -> info.videoBitrate
            else -> 0
        }
        val effectiveSourceVideoBps = if (overallSourceBps > 0) {
            (overallSourceBps - DEFAULT_AUDIO_BITRATE_BPS).coerceAtLeast(MIN_VIDEO_BITRATE_BPS)
        } else 0

        val (targetBytes, maxBps) = when (preset) {
            OptimizationPreset.BALANCED -> BALANCED_VIDEO_TARGET_BYTES to 2_500_000
            OptimizationPreset.HIGH_QUALITY -> HIGH_QUALITY_VIDEO_TARGET_BYTES to 3_800_000
            OptimizationPreset.COMPACT -> COMPACT_VIDEO_TARGET_BYTES to 1_100_000
        }

        // Compute bitrate strictly from the target file size budget without an inflated floor
        val totalTargetBps = ((targetBytes * 8.0) / durationSec).toLong()
        val videoBudgetBps = (totalTargetBps - targetAudioBps)
            .coerceIn(MIN_VIDEO_BITRATE_BPS.toLong(), maxBps.toLong())
            .toInt()

        var resolved = videoBudgetBps

        // Account for hardware VBR encoder variance and never inflate above source video bitrate
        if (effectiveSourceVideoBps > 0) {
            val sourceFactor = when (preset) {
                OptimizationPreset.COMPACT -> 0.45
                OptimizationPreset.BALANCED -> if (info.isAlreadyH264) 0.68 else 0.78
                OptimizationPreset.HIGH_QUALITY -> if (info.isAlreadyH264) 0.78 else 0.85
            }
            val sourceCeiling = (effectiveSourceVideoBps * sourceFactor)
                .roundToInt()
                .coerceAtLeast(MIN_VIDEO_BITRATE_BPS)
            resolved = min(resolved, sourceCeiling)
        }

        return resolved.coerceIn(MIN_VIDEO_BITRATE_BPS, maxBps)
    }

    fun calculatePhotoMaxLongSide(preset: OptimizationPreset): Int = when (preset) {
        OptimizationPreset.BALANCED -> 1600
        OptimizationPreset.HIGH_QUALITY -> 2048
        OptimizationPreset.COMPACT -> 1280
    }

    fun calculatePhotoQuality(preset: OptimizationPreset): Int = when (preset) {
        OptimizationPreset.BALANCED -> 90
        OptimizationPreset.HIGH_QUALITY -> 92
        OptimizationPreset.COMPACT -> 80
    }

    fun estimateOutputSizeBytes(
        info: MediaInspectInfo,
        preset: OptimizationPreset
    ): Long {
        return when (info.mediaKind) {
            MediaKind.VIDEO -> {
                val durationSec = (info.durationMs / 1000.0).coerceAtLeast(1.0)
                val videoBps = calculateTargetVideoBitrate(info, preset)
                val audioBps = calculateTargetAudioBitrate(preset)
                val estimated = ((videoBps + audioBps) / 8.0 * durationSec * 1.03).toLong()
                val capped = if (info.fileSizeBytes > 0L) min(estimated, info.fileSizeBytes) else estimated
                capped.coerceAtLeast(64 * 1024L)
            }

            MediaKind.PHOTO -> {
                val maxLong = calculatePhotoMaxLongSide(preset)
                val scaleRatio = if (info.longSide > maxLong && info.longSide > 0) {
                    maxLong.toDouble() / info.longSide.toDouble()
                } else 1.0
                val outW = (info.width * scaleRatio).roundToInt().coerceAtLeast(1)
                val outH = (info.height * scaleRatio).roundToInt().coerceAtLeast(1)
                val qualityFactor = when (preset) {
                    OptimizationPreset.BALANCED -> 0.22
                    OptimizationPreset.HIGH_QUALITY -> 0.28
                    OptimizationPreset.COMPACT -> 0.13
                }
                val estimated = (outW.toLong() * outH.toLong() * qualityFactor).toLong()
                if (info.fileSizeBytes > 0L) {
                    min(estimated, (info.fileSizeBytes * 0.92).toLong()).coerceAtLeast(32 * 1024L)
                } else {
                    estimated.coerceAtLeast(32 * 1024L)
                }
            }
        }
    }

    fun calculateSavedPercent(originalSizeBytes: Long, outputSizeBytes: Long): Int {
        if (originalSizeBytes <= 0L) return 0
        val diff = originalSizeBytes - outputSizeBytes
        return ((diff.toDouble() / originalSizeBytes.toDouble()) * 100.0)
            .roundToInt()
            .coerceAtLeast(0)
    }

    override suspend fun inspectMedia(
        context: Context,
        uriOrPath: String
    ): Result<MediaInspectInfo> = withContext(IO) {
        runCatching {
            val isContentUri = uriOrPath.startsWith("content://")
            val uri = uriOrPath.toUri()

            var displayName = ""
            var fileSizeBytes = 0L

            if (isContentUri) {
                context.contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                            displayName = cursor.getString(nameIdx).orEmpty()
                        }
                        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                            fileSizeBytes = cursor.getLong(sizeIdx)
                        }
                    }
                }
                if (fileSizeBytes <= 0L) {
                    fileSizeBytes = runCatching {
                        context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                            afd.length.takeIf { it > 0L } ?: 0L
                        } ?: 0L
                    }.getOrDefault(0L)
                }
            } else {
                val file = File(uriOrPath)
                displayName = file.name
                fileSizeBytes = if (file.exists()) file.length() else 0L
            }

            if (displayName.isBlank()) {
                displayName = uri.lastPathSegment?.substringAfterLast('/').orEmpty()
                    .ifBlank { "Media_${System.currentTimeMillis()}" }
            }

            val detectedMime = if (isContentUri) {
                context.contentResolver.getType(uri).orEmpty()
            } else {
                getContentTypeFromFile(File(uriOrPath)).orEmpty()
            }

            val isVideo = detectedMime.startsWith("video/", ignoreCase = true) ||
                displayName.substringAfterLast('.', "").lowercase() in setOf("mp4", "mkv", "mov", "webm", "3gp", "avi")

            if (isVideo) {
                inspectVideoInternal(
                    context = context,
                    uriOrPath = uriOrPath,
                    isContentUri = isContentUri,
                    displayName = displayName,
                    fileSizeBytes = fileSizeBytes,
                    mimeType = detectedMime.ifBlank { "video/mp4" }
                )
            } else {
                inspectPhotoInternal(
                    context = context,
                    uriOrPath = uriOrPath,
                    isContentUri = isContentUri,
                    displayName = displayName,
                    fileSizeBytes = fileSizeBytes,
                    mimeType = detectedMime.ifBlank { "image/jpeg" }
                )
            }
        }
    }

    private fun inspectVideoInternal(
        context: Context,
        uriOrPath: String,
        isContentUri: Boolean,
        displayName: String,
        fileSizeBytes: Long,
        mimeType: String
    ): MediaInspectInfo {
        val uri = uriOrPath.toUri()
        var width: Int
        var height: Int
        var durationMs: Long
        var videoBitrate: Int
        var thumbnail: Bitmap?

        val retriever = MediaMetadataRetriever()
        try {
            if (isContentUri) {
                retriever.setDataSource(context, uri)
            } else {
                retriever.setDataSource(uriOrPath)
            }
            val rawW = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
            val rawH = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
            val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
            if (rotation == 90 || rotation == 270) {
                width = rawH
                height = rawW
            } else {
                width = rawW
                height = rawH
            }
            durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            videoBitrate = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toIntOrNull() ?: 0
            val frame = retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            thumbnail = frame?.let(::scaleBitmapIfNeeded)
        } finally {
            runSafely { retriever.release() }
        }

        var codecMime: String? = null
        val extractor = MediaExtractor()
        try {
            if (isContentUri) {
                extractor.setDataSource(context, uri, null)
            } else {
                extractor.setDataSource(uriOrPath)
            }
            for (i in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(i)
                val trackMime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                if (trackMime.startsWith("video/")) {
                    codecMime = trackMime
                    if (videoBitrate <= 0 && format.containsKey(MediaFormat.KEY_BIT_RATE)) {
                        videoBitrate = format.getInteger(MediaFormat.KEY_BIT_RATE)
                    }
                    break
                }
            }
        } catch (_: Exception) {
            // Fall back to retriever metadata
        } finally {
            runSafely { extractor.release() }
        }

        if (durationMs <= 0L && width <= 0 && height <= 0) {
            error("Unable to inspect selected video")
        }

        return MediaInspectInfo(
            uri = uriOrPath,
            fileName = displayName,
            mediaKind = MediaKind.VIDEO,
            mimeType = mimeType,
            width = width,
            height = height,
            durationMs = durationMs,
            fileSizeBytes = fileSizeBytes,
            videoBitrate = videoBitrate,
            videoCodecLabel = mapCodecLabel(codecMime),
            thumbnail = thumbnail
        )
    }

    private fun inspectPhotoInternal(
        context: Context,
        uriOrPath: String,
        isContentUri: Boolean,
        displayName: String,
        fileSizeBytes: Long,
        mimeType: String
    ): MediaInspectInfo {
        val orientation = readExifOrientation(context, uriOrPath, isContentUri)

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        openMediaInputStream(context, uriOrPath, isContentUri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }

        val rawW = bounds.outWidth
        val rawH = bounds.outHeight
        if (rawW <= 0 || rawH <= 0) {
            error("Unable to inspect selected photo")
        }

        val isRotated90 = orientation == ExifInterface.ORIENTATION_ROTATE_90 ||
            orientation == ExifInterface.ORIENTATION_ROTATE_270 ||
            orientation == ExifInterface.ORIENTATION_TRANSPOSE ||
            orientation == ExifInterface.ORIENTATION_TRANSVERSE

        val width = if (isRotated90) rawH else rawW
        val height = if (isRotated90) rawW else rawH

        val sampleSize = calculateInSampleSize(rawW, rawH, MAX_THUMBNAIL_DIMENSION)
        val thumbOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decodedThumb = openMediaInputStream(context, uriOrPath, isContentUri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, thumbOpts)
        }
        val orientedThumb = decodedThumb?.let { applyExifOrientation(it, orientation) }
            ?.let(::scaleBitmapIfNeeded)

        return MediaInspectInfo(
            uri = uriOrPath,
            fileName = displayName,
            mediaKind = MediaKind.PHOTO,
            mimeType = mimeType,
            width = width,
            height = height,
            durationMs = 0L,
            fileSizeBytes = fileSizeBytes,
            videoBitrate = 0,
            videoCodecLabel = mimeType.substringAfter('/').uppercase().ifBlank { "IMAGE" },
            thumbnail = orientedThumb
        )
    }

    override suspend fun optimizeMedia(
        context: Context,
        info: MediaInspectInfo,
        preset: OptimizationPreset,
        downloadLocation: DownloadLocation,
        onProgress: (Float) -> Unit
    ): Result<OptimizationResult> {
        return when (info.mediaKind) {
            MediaKind.VIDEO -> optimizeVideo(
                context = context,
                info = info,
                preset = preset,
                downloadLocation = downloadLocation,
                onProgress = onProgress
            )

            MediaKind.PHOTO -> optimizePhoto(
                context = context,
                info = info,
                preset = preset,
                downloadLocation = downloadLocation,
                onProgress = onProgress
            )
        }
    }

    @OptIn(UnstableApi::class)
    private suspend fun optimizeVideo(
        context: Context,
        info: MediaInspectInfo,
        preset: OptimizationPreset,
        downloadLocation: DownloadLocation,
        onProgress: (Float) -> Unit
    ): Result<OptimizationResult> = runCatching {
        val outputDir = getDownloadFolder(downloadLocation)
        val baseName = "MEVER_HD_${changeToCurrentDate(System.currentTimeMillis())}"
        val tempFile = File(context.cacheDir, "${baseName}_tmp.mp4")
        if (tempFile.exists()) tempFile.delete()
        val finalFile = resolveUniqueFile(outputDir, baseName, "mp4")

        val targetShortSide = calculateTargetShortSide(info, preset)
        val targetBitrate = calculateTargetVideoBitrate(info, preset)
        val targetAudioBitrate = calculateTargetAudioBitrate(preset)
        val iFrameIntervalSec = if (preset == OptimizationPreset.COMPACT) 4f else 3f
        val bitrateMode = resolvePreferredBitrateMode()

        try {
            var exportResult = runVideoTranscode(
                context = context,
                uri = info.uri,
                outputFile = tempFile,
                targetShortSide = targetShortSide,
                targetBitrate = targetBitrate,
                targetAudioBitrate = targetAudioBitrate,
                iFrameIntervalSec = iFrameIntervalSec,
                bitrateMode = bitrateMode,
                onProgress = { progress -> onProgress(progress * 0.96f) }
            )

            // Retry with tighter bitrate if hardware encoder overshot our size budget or original size
            val presetMaxBytes = when (preset) {
                OptimizationPreset.BALANCED -> BALANCED_VIDEO_TARGET_BYTES
                OptimizationPreset.HIGH_QUALITY -> HIGH_QUALITY_VIDEO_TARGET_BYTES
                OptimizationPreset.COMPACT -> COMPACT_VIDEO_TARGET_BYTES
            }
            val firstPassSize = tempFile.length()
            val exceededBudget = firstPassSize > presetMaxBytes
            val overshotOriginal = info.fileSizeBytes > 0L &&
                firstPassSize >= (info.fileSizeBytes * 0.94).toLong()

            if (exceededBudget || overshotOriginal) {
                val targetFactor = when (preset) {
                    OptimizationPreset.COMPACT -> 0.60
                    OptimizationPreset.BALANCED -> 0.72
                    OptimizationPreset.HIGH_QUALITY -> 0.80
                }
                val budgetCap = (presetMaxBytes * 0.90).toLong()
                val desiredMax = if (info.fileSizeBytes > 0L) {
                    min(budgetCap, (info.fileSizeBytes * targetFactor).toLong())
                } else {
                    budgetCap
                }
                val shrinkRatio = (desiredMax.toDouble() / firstPassSize.coerceAtLeast(1L).toDouble())
                    .coerceIn(0.30, 0.78)
                val retryBitrate = (targetBitrate * shrinkRatio)
                    .roundToInt()
                    .coerceAtLeast(MIN_VIDEO_BITRATE_BPS)
                val retryAudioBitrate = if (preset == OptimizationPreset.COMPACT || retryBitrate < 500_000) {
                    64_000
                } else {
                    COMPACT_AUDIO_BITRATE_BPS
                }
                val retryShortSide = if (preset == OptimizationPreset.COMPACT) {
                    min(targetShortSide, 480)
                } else {
                    targetShortSide
                }

                val retryFile = File(context.cacheDir, "${baseName}_retry.mp4")
                if (retryFile.exists()) retryFile.delete()
                try {
                    val retryResult = runVideoTranscode(
                        context = context,
                        uri = info.uri,
                        outputFile = retryFile,
                        targetShortSide = retryShortSide,
                        targetBitrate = retryBitrate,
                        targetAudioBitrate = retryAudioBitrate,
                        iFrameIntervalSec = 4f,
                        bitrateMode = bitrateMode,
                        onProgress = { progress -> onProgress(0.5f + progress * 0.46f) }
                    )
                    if (retryFile.exists() && retryFile.length() in 1L until firstPassSize) {
                        tempFile.delete()
                        retryFile.renameTo(tempFile)
                        exportResult = retryResult
                    } else {
                        retryFile.delete()
                    }
                } catch (_: Throwable) {
                    if (retryFile.exists()) retryFile.delete()
                }
            }

            val shouldKeepOriginal = info.isAlreadyH264 &&
                info.fileSizeBytes > 0L &&
                info.fileSizeBytes <= presetMaxBytes &&
                tempFile.length() >= (info.fileSizeBytes * 0.95).toLong()

            if (shouldKeepOriginal) {
                withContext(IO) {
                    if (tempFile.exists()) tempFile.delete()
                }
                onProgress(1f)
                return@runCatching OptimizationResult(
                    file = null,
                    outputWidth = info.width,
                    outputHeight = info.height,
                    originalSizeBytes = info.fileSizeBytes,
                    outputSizeBytes = info.fileSizeBytes,
                    mediaKind = MediaKind.VIDEO,
                    savedPercent = 0,
                    isAlreadyOptimal = true
                )
            }

            withContext(IO) {
                tempFile.copyTo(finalFile, overwrite = true)
                tempFile.delete()
                syncFileToGallery(context, finalFile)
            }
            onProgress(1f)

            val rawOutW = if (exportResult.width > 0) exportResult.width else info.width
            val rawOutH = if (exportResult.height > 0) exportResult.height else info.height
            val sourceIsPortrait = info.height > info.width
            val encodedIsLandscape = rawOutW > rawOutH
            val outW = if (sourceIsPortrait && encodedIsLandscape) rawOutH else rawOutW
            val outH = if (sourceIsPortrait && encodedIsLandscape) rawOutW else rawOutH
            val outputSize = finalFile.length()

            OptimizationResult(
                file = finalFile,
                outputWidth = outW,
                outputHeight = outH,
                originalSizeBytes = info.fileSizeBytes,
                outputSizeBytes = outputSize,
                mediaKind = MediaKind.VIDEO,
                savedPercent = calculateSavedPercent(info.fileSizeBytes, outputSize)
            )
        } catch (e: Throwable) {
            if (tempFile.exists()) tempFile.delete()
            if (finalFile.exists()) finalFile.delete()
            throw e
        }
    }

    @OptIn(UnstableApi::class)
    private suspend fun runVideoTranscode(
        context: Context,
        uri: String,
        outputFile: File,
        targetShortSide: Int,
        targetBitrate: Int,
        targetAudioBitrate: Int,
        iFrameIntervalSec: Float,
        bitrateMode: Int,
        onProgress: (Float) -> Unit
    ): ExportResult {
        // Pair Presentation with FrameDropEffect(30fps) so Media3 always transcodes
        // at our target bitrate even when the input is already H.264 at the same resolution
        // (Presentation.isNoOp() returns true when dimensions already match).
        val videoEffects = buildList {
            if (targetShortSide > 0) {
                add(Presentation.createForShortSide(targetShortSide))
            }
            add(FrameDropEffect.createDefaultFrameDropEffect(30f))
        }

        val editedMediaItem = EditedMediaItem.Builder(MediaItem.fromUri(uri.toUri()))
            .setEffects(Effects(emptyList(), videoEffects))
            .build()

        return withContext(Main) {
            suspendCancellableCoroutine { continuation ->
                val encoderFactory = DefaultEncoderFactory.Builder(context)
                    .setRequestedVideoEncoderSettings(
                        VideoEncoderSettings.Builder()
                            .setBitrate(targetBitrate)
                            .setBitrateMode(bitrateMode)
                            .setiFrameIntervalSeconds(iFrameIntervalSec)
                            .build()
                    )
                    .setRequestedAudioEncoderSettings(
                        AudioEncoderSettings.Builder()
                            .setBitrate(targetAudioBitrate)
                            .build()
                    )
                    .build()

                val progressScope = CoroutineScope(SupervisorJob() + Main)
                var progressJob: Job? = null

                val transformer = Transformer.Builder(context)
                    .setVideoMimeType(MimeTypes.VIDEO_H264)
                    .setAudioMimeType(MimeTypes.AUDIO_AAC)
                    .setEncoderFactory(encoderFactory)
                    .addListener(object : Transformer.Listener {
                        override fun onCompleted(
                            composition: Composition,
                            exportResult: ExportResult
                        ) {
                            progressJob?.cancel()
                            if (continuation.isActive) {
                                onProgress(1f)
                                continuation.resume(exportResult)
                            }
                        }

                        override fun onError(
                            composition: Composition,
                            exportResult: ExportResult,
                            exportException: ExportException
                        ) {
                            progressJob?.cancel()
                            if (continuation.isActive) {
                                continuation.resumeWithException(exportException)
                            }
                        }
                    })
                    .build()

                continuation.invokeOnCancellation {
                    progressJob?.cancel()
                    runSafely { transformer.cancel() }
                    if (outputFile.exists()) outputFile.delete()
                }

                try {
                    transformer.start(editedMediaItem, outputFile.absolutePath)
                    progressJob = progressScope.launch {
                        val holder = ProgressHolder()
                        while (isActive) {
                            delay(150.milliseconds)
                            val state = transformer.getProgress(holder)
                            if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                                onProgress((holder.progress / 100f).coerceIn(0f, 0.99f))
                            }
                        }
                    }
                } catch (e: Throwable) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(e)
                    }
                }
            }
        }
    }

    private suspend fun optimizePhoto(
        context: Context,
        info: MediaInspectInfo,
        preset: OptimizationPreset,
        downloadLocation: DownloadLocation,
        onProgress: (Float) -> Unit
    ): Result<OptimizationResult> = withContext(IO) {
        runCatching {
            currentCoroutineContext().ensureActive()
            onProgress(0.15f)
            val isContentUri = info.uri.startsWith("content://")
            val orientation = readExifOrientation(context, info.uri, isContentUri)
            val maxLongSide = calculatePhotoMaxLongSide(preset)

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            openMediaInputStream(context, info.uri, isContentUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxLongSide * 2)
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }

            val rawBitmap = openMediaInputStream(context, info.uri, isContentUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: error("Failed to decode selected photo")

            currentCoroutineContext().ensureActive()
            onProgress(0.40f)
            val oriented = applyExifOrientation(rawBitmap, orientation)
            val currentLong = max(oriented.width, oriented.height)
            val wasDownscaled = currentLong > maxLongSide
            val resized = if (wasDownscaled) {
                val scale = maxLongSide.toFloat() / currentLong.toFloat()
                val targetW = (oriented.width * scale).roundToInt().coerceAtLeast(1)
                val targetH = (oriented.height * scale).roundToInt().coerceAtLeast(1)
                oriented.scale(targetW, targetH, filter = true).also {
                    if (it !== oriented) oriented.recycle()
                }
            } else {
                oriented
            }

            currentCoroutineContext().ensureActive()
            onProgress(0.60f)
            // Flatten alpha onto white so transparent PNGs never turn black in JPEG
            val opaqueBitmap = flattenAlphaIfNeeded(resized)

            currentCoroutineContext().ensureActive()
            onProgress(0.75f)
            val shouldSharpen = wasDownscaled && (
                preset == OptimizationPreset.BALANCED ||
                    preset == OptimizationPreset.HIGH_QUALITY
                )
            val finalBitmap = if (shouldSharpen) {
                applySubtleSharpen(opaqueBitmap).also {
                    if (it !== opaqueBitmap) opaqueBitmap.recycle()
                }
            } else {
                opaqueBitmap
            }

            currentCoroutineContext().ensureActive()
            onProgress(0.88f)
            val outputDir = getDownloadFolder(downloadLocation)
            val baseName = "MEVER_HD_${changeToCurrentDate(System.currentTimeMillis())}"
            val finalFile = resolveUniqueFile(outputDir, baseName, "jpg")

            try {
                val encodedBytes = encodePhotoWithoutBloat(
                    bitmap = finalBitmap,
                    preset = preset,
                    originalSizeBytes = info.fileSizeBytes
                )
                val isAlreadyJpeg = info.mimeType.equals("image/jpeg", ignoreCase = true) ||
                    info.mimeType.equals("image/jpg", ignoreCase = true)
                val keepOriginalJpeg = isAlreadyJpeg &&
                    !wasDownscaled &&
                    info.fileSizeBytes > 0L &&
                    encodedBytes.size >= (info.fileSizeBytes * 0.95).toLong()

                if (keepOriginalJpeg) {
                    onProgress(1f)
                    return@runCatching OptimizationResult(
                        file = null,
                        outputWidth = info.width,
                        outputHeight = info.height,
                        originalSizeBytes = info.fileSizeBytes,
                        outputSizeBytes = info.fileSizeBytes,
                        mediaKind = MediaKind.PHOTO,
                        savedPercent = 0,
                        isAlreadyOptimal = true
                    )
                }

                FileOutputStream(finalFile).use { it.write(encodedBytes) }
                syncFileToGallery(context, finalFile)
                onProgress(1f)

                val outW = finalBitmap.width
                val outH = finalBitmap.height
                val outputSize = finalFile.length()

                OptimizationResult(
                    file = finalFile,
                    outputWidth = outW,
                    outputHeight = outH,
                    originalSizeBytes = info.fileSizeBytes,
                    outputSizeBytes = outputSize,
                    mediaKind = MediaKind.PHOTO,
                    savedPercent = calculateSavedPercent(info.fileSizeBytes, outputSize)
                )
            } finally {
                if (!finalBitmap.isRecycled) finalBitmap.recycle()
            }
        }
    }

    private fun flattenAlphaIfNeeded(source: Bitmap): Bitmap {
        if (!source.hasAlpha()) return source
        val opaque = createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(opaque)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(source, 0f, 0f, null)
        source.recycle()
        return opaque
    }

    /**
     * Encodes the bitmap as JPEG at the preset quality, stepping quality down if re-encoding
     * an already-compressed photo would otherwise inflate its file size.
     */
    private fun encodePhotoWithoutBloat(
        bitmap: Bitmap,
        preset: OptimizationPreset,
        originalSizeBytes: Long
    ): ByteArray {
        val stream = ByteArrayOutputStream()
        var quality = calculatePhotoQuality(preset)
        val minQuality = if (preset == OptimizationPreset.COMPACT) 45 else 70
        val maxAllowedBytes = if (originalSizeBytes > 0L) {
            val factor = if (preset == OptimizationPreset.COMPACT) 0.72 else 0.95
            (originalSizeBytes * factor).toLong()
        } else {
            Long.MAX_VALUE
        }

        while (true) {
            stream.reset()
            bitmap.compress(JPEG, quality, stream)
            val candidate = stream.toByteArray()
            if (candidate.size <= maxAllowedBytes || quality <= minQuality) {
                return candidate
            }
            quality = (quality - 5).coerceAtLeast(minQuality)
        }
    }

    /**
     * Gentle 3x3 unsharp-mask pass to counteract WhatsApp's fast-downscale softness
     * without introducing harsh ringing halos.
     */
    private fun applySubtleSharpen(source: Bitmap): Bitmap {
        val w = source.width
        val h = source.height
        val strength = 0.16f

        if (w < 3 || h < 3) return source

        val src = IntArray(w * h)
        val dst = IntArray(w * h)
        source.getPixels(src, 0, w, 0, 0, w, h)
        src.copyInto(dst)

        val centerWeight = 1f + 4f * strength
        val sideWeight = -strength

        for (y in 1 until h - 1) {
            val rowOffset = y * w
            val prevRow = (y - 1) * w
            val nextRow = (y + 1) * w
            for (x in 1 until w - 1) {
                val c = src[rowOffset + x]
                val u = src[prevRow + x]
                val d = src[nextRow + x]
                val l = src[rowOffset + x - 1]
                val r = src[rowOffset + x + 1]

                val a = (c ushr 24) and 0xFF
                val red = (
                    ((c ushr 16) and 0xFF) * centerWeight +
                        (((u ushr 16) and 0xFF) + ((d ushr 16) and 0xFF) + ((l ushr 16) and 0xFF) + ((r ushr 16) and 0xFF)) * sideWeight
                    ).roundToInt().coerceIn(0, 255)
                val green = (
                    ((c ushr 8) and 0xFF) * centerWeight +
                        (((u ushr 8) and 0xFF) + ((d ushr 8) and 0xFF) + ((l ushr 8) and 0xFF) + ((r ushr 8) and 0xFF)) * sideWeight
                    ).roundToInt().coerceIn(0, 255)
                val blue = (
                    (c and 0xFF) * centerWeight +
                        ((u and 0xFF) + (d and 0xFF) + (l and 0xFF) + (r and 0xFF)) * sideWeight
                    ).roundToInt().coerceIn(0, 255)

                dst[rowOffset + x] = (a shl 24) or (red shl 16) or (green shl 8) or blue
            }
        }

        return createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
            setPixels(dst, 0, w, 0, 0, w, h)
        }
    }

    /**
     * Prefer CBR when supported by an H.264 encoder so Android 15/16's VQ CodecSeeding
     * (`vq-target-bpp-*`) does not override low target bitrates upward during VBR encoding.
     */
    private fun resolvePreferredBitrateMode(): Int {
        val supportsHardwareCbr = runCatching {
            val h264Encoders = MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.filter { codecInfo ->
                codecInfo.isEncoder &&
                    codecInfo.supportedTypes.any { it.equals(MimeTypes.VIDEO_H264, ignoreCase = true) }
            }
            val preferredEncoder = h264Encoders.firstOrNull { codecInfo ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    !codecInfo.isSoftwareOnly
                } else {
                    !codecInfo.name.startsWith("OMX.google.", ignoreCase = true) &&
                        !codecInfo.name.startsWith("c2.android.", ignoreCase = true)
                }
            } ?: h264Encoders.firstOrNull()

            preferredEncoder
                ?.getCapabilitiesForType(MimeTypes.VIDEO_H264)
                ?.encoderCapabilities
                ?.isBitrateModeSupported(MediaCodecInfo.EncoderCapabilities.BITRATE_MODE_CBR) == true
        }.getOrDefault(false)

        return if (supportsHardwareCbr) {
            MediaCodecInfo.EncoderCapabilities.BITRATE_MODE_CBR
        } else {
            MediaCodecInfo.EncoderCapabilities.BITRATE_MODE_VBR
        }
    }

    private fun mapCodecLabel(mime: String?): String = when {
        mime.isNullOrBlank() -> "MP4"
        mime.contains("avc", ignoreCase = true) || mime.contains("h264", ignoreCase = true) -> "H.264"
        mime.contains("hevc", ignoreCase = true) || mime.contains("h265", ignoreCase = true) -> "HEVC"
        mime.contains("av01", ignoreCase = true) || mime.contains("av1", ignoreCase = true) -> "AV1"
        mime.contains("vp9", ignoreCase = true) -> "VP9"
        mime.contains("vp8", ignoreCase = true) -> "VP8"
        else -> mime.substringAfter('/').uppercase()
    }

    private fun openMediaInputStream(
        context: Context,
        uriOrPath: String,
        isContentUri: Boolean
    ) = if (isContentUri) {
        context.contentResolver.openInputStream(uriOrPath.toUri())
    } else {
        File(uriOrPath).takeIf { it.exists() }?.inputStream()
    }

    private fun readExifOrientation(
        context: Context,
        uriOrPath: String,
        isContentUri: Boolean
    ): Int = runCatching {
        openMediaInputStream(context, uriOrPath, isContentUri)?.use { stream ->
            ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL
    }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

    private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true).also {
            if (it !== bitmap) bitmap.recycle()
        }
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var sampleSize = 1
        val longSide = max(width, height)
        while (longSide / (sampleSize * 2) >= maxDim) {
            sampleSize *= 2
        }
        return sampleSize.coerceAtLeast(1)
    }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap): Bitmap {
        val maxDim = max(bitmap.width, bitmap.height)
        if (maxDim <= MAX_THUMBNAIL_DIMENSION) return bitmap
        val ratio = MAX_THUMBNAIL_DIMENSION.toFloat() / maxDim.toFloat()
        val targetW = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val targetH = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        return bitmap.scale(targetW, targetH, filter = true).also {
            if (it !== bitmap) bitmap.recycle()
        }
    }

    private fun resolveUniqueFile(dir: File, baseName: String, extension: String): File {
        var candidate = File(dir, "$baseName.$extension")
        var counter = 1
        while (candidate.exists()) {
            candidate = File(dir, "${baseName}_$counter.$extension")
            counter++
        }
        return candidate
    }
}