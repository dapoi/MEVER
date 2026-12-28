package com.dapascript.mever.core.common.util

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.provider.OpenableColumns
import androidx.core.graphics.scale
import androidx.core.net.toUri
import com.dapascript.mever.core.common.util.storage.StorageUtil.getAudioFolder
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer

data class VideoMetadata(
    val uri: String,
    val fileName: String,
    val durationMs: Long,
    val fileSizeBytes: Long,
    val audioMimeType: String?,
    val sampleRate: Int,
    val bitrate: Int,
    val hasAudioTrack: Boolean,
    val thumbnail: Bitmap?
) {
    val outputExtension: String
        get() = if (audioMimeType?.contains("mp3", ignoreCase = true) == true) "mp3" else "m4a"

    val audioFormatLabel: String
        get() = when {
            audioMimeType.isNullOrBlank() -> "No audio"
            audioMimeType.contains("mpeg", ignoreCase = true) ||
                audioMimeType.contains("mp3", ignoreCase = true) -> "MP3"
            audioMimeType.contains("mp4a", ignoreCase = true) ||
                audioMimeType.contains("aac", ignoreCase = true) -> "AAC"
            audioMimeType.contains("opus", ignoreCase = true) -> "OPUS"
            audioMimeType.contains("vorbis", ignoreCase = true) -> "OGG"
            audioMimeType.contains("flac", ignoreCase = true) -> "FLAC"
            else -> audioMimeType.substringAfter('/').uppercase()
        }
}

object AudioExtractorProcessor {

    private const val MAX_THUMBNAIL_DIMENSION = 960

    suspend fun inspectVideo(
        context: Context,
        videoUriOrPath: String
    ): Result<VideoMetadata> = withContext(IO) {
        runCatching {
            val isContentUri = videoUriOrPath.startsWith("content://")
            val uri = videoUriOrPath.toUri()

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
            } else {
                val file = File(videoUriOrPath)
                displayName = file.name
                fileSizeBytes = if (file.exists()) file.length() else 0L
            }

            if (displayName.isBlank()) {
                displayName = uri.lastPathSegment?.substringAfterLast('/').orEmpty()
                    .ifBlank { "Video_${System.currentTimeMillis()}" }
            }

            var durationMs: Long
            var thumbnail: Bitmap?
            val retriever = MediaMetadataRetriever()
            try {
                if (isContentUri) {
                    retriever.setDataSource(context, uri)
                } else {
                    retriever.setDataSource(videoUriOrPath)
                }
                durationMs = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_DURATION
                )?.toLongOrNull() ?: 0L
                val frame = retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                thumbnail = frame?.let(::scaleBitmapIfNeeded)
            } finally {
                runCatching { retriever.release() }
            }

            var audioMimeType: String? = null
            var sampleRate = 0
            var bitrate = 0
            var hasAudioTrack = false
            val extractor = MediaExtractor()
            try {
                if (isContentUri) {
                    extractor.setDataSource(context, uri, null)
                } else {
                    extractor.setDataSource(videoUriOrPath)
                }
                for (i in 0 until extractor.trackCount) {
                    val format = extractor.getTrackFormat(i)
                    val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
                    if (mime.startsWith("audio/")) {
                        hasAudioTrack = true
                        audioMimeType = mime
                        if (format.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                            sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                        }
                        if (format.containsKey(MediaFormat.KEY_BIT_RATE)) {
                            bitrate = format.getInteger(MediaFormat.KEY_BIT_RATE)
                        }
                        if (durationMs <= 0L && format.containsKey(MediaFormat.KEY_DURATION)) {
                            durationMs = format.getLong(MediaFormat.KEY_DURATION) / 1000L
                        }
                        break
                    }
                }
            } finally {
                runCatching { extractor.release() }
            }

            VideoMetadata(
                uri = videoUriOrPath,
                fileName = displayName,
                durationMs = durationMs,
                fileSizeBytes = fileSizeBytes,
                audioMimeType = audioMimeType,
                sampleRate = sampleRate,
                bitrate = bitrate,
                hasAudioTrack = hasAudioTrack,
                thumbnail = thumbnail
            )
        }
    }

    suspend fun extractAudio(
        context: Context,
        videoUriOrPath: String,
        outputFileName: String? = null,
        onProgress: (Float) -> Unit = {}
    ): Result<File> = withContext(IO) {
        runCatching {
            val extractor = MediaExtractor()
            var muxer: MediaMuxer? = null
            var muxerStarted = false
            var outputFile: File? = null
            var completed = false

            try {
                if (videoUriOrPath.startsWith("content://")) {
                    extractor.setDataSource(context, videoUriOrPath.toUri(), null)
                } else {
                    extractor.setDataSource(videoUriOrPath)
                }

                var audioTrackIndex = -1
                var audioFormat: MediaFormat? = null
                var mimeType: String? = null

                for (i in 0 until extractor.trackCount) {
                    val format = extractor.getTrackFormat(i)
                    val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
                    if (mime.startsWith("audio/")) {
                        audioTrackIndex = i
                        audioFormat = format
                        mimeType = mime
                        break
                    }
                }

                if (audioTrackIndex == -1 || audioFormat == null) {
                    throw IllegalArgumentException("No audio track found in video")
                }

                extractor.selectTrack(audioTrackIndex)

                val durationUs = if (audioFormat.containsKey(MediaFormat.KEY_DURATION)) {
                    audioFormat.getLong(MediaFormat.KEY_DURATION)
                } else 0L

                val timeStamp = changeToCurrentDate(System.currentTimeMillis())
                val rawBaseName = outputFileName?.substringBeforeLast(".")
                    ?.let(::sanitizeFilename)
                    .orEmpty()
                val baseName = rawBaseName.ifBlank { "MEVER_$timeStamp" }
                val extension = if (mimeType?.contains("mp3", ignoreCase = true) == true) {
                    "mp3"
                } else {
                    "m4a"
                }
                val file = buildUniqueFile(getAudioFolder(), baseName, extension)
                outputFile = file

                val createdMuxer = MediaMuxer(
                    file.absolutePath,
                    MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4
                )
                muxer = createdMuxer
                val muxerTrackIndex = createdMuxer.addTrack(audioFormat)
                createdMuxer.start()
                muxerStarted = true

                val maxBufferSize = if (audioFormat.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                    audioFormat.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE)
                } else 256 * 1024

                val buffer = ByteBuffer.allocate(maxBufferSize)
                val bufferInfo = MediaCodec.BufferInfo()
                var lastReportedPercent = -1

                while (true) {
                    bufferInfo.offset = 0
                    bufferInfo.size = extractor.readSampleData(buffer, 0)

                    if (bufferInfo.size < 0) {
                        bufferInfo.size = 0
                        break
                    }

                    bufferInfo.presentationTimeUs = extractor.sampleTime
                    @Suppress("WrongConstant")
                    bufferInfo.flags = extractor.sampleFlags
                    createdMuxer.writeSampleData(muxerTrackIndex, buffer, bufferInfo)
                    if (durationUs > 0L) {
                        val progress = (bufferInfo.presentationTimeUs.toFloat() / durationUs.toFloat())
                            .coerceIn(0f, 1f)
                        val percent = (progress * 100f).toInt()
                        if (percent != lastReportedPercent) {
                            lastReportedPercent = percent
                            onProgress(progress)
                        }
                    }
                    extractor.advance()
                }

                onProgress(1f)
                completed = true
                syncFileToGallery(context, file)
                file
            } finally {
                if (muxerStarted) {
                    runCatching { muxer?.stop() }
                }
                runCatching { muxer?.release() }
                runCatching { extractor.release() }
                if (!completed) {
                    outputFile?.let { file ->
                        if (file.exists()) file.delete()
                    }
                }
            }
        }
    }

    private fun buildUniqueFile(folder: File, baseName: String, extension: String): File {
        var candidate = File(folder, "$baseName.$extension")
        var index = 1
        while (candidate.exists()) {
            candidate = File(folder, "$baseName ($index).$extension")
            index++
        }
        return candidate
    }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val largest = maxOf(width, height)
        if (largest <= MAX_THUMBNAIL_DIMENSION) return bitmap
        val ratio = MAX_THUMBNAIL_DIMENSION.toFloat() / largest.toFloat()
        val scaledWidth = (width * ratio).toInt().coerceAtLeast(1)
        val scaledHeight = (height * ratio).toInt().coerceAtLeast(1)
        val scaled = bitmap.scale(scaledWidth, scaledHeight)
        if (scaled != bitmap) {
            bitmap.recycle()
        }
        return scaled
    }
}