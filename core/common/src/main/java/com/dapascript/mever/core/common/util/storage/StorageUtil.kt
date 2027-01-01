package com.dapascript.mever.core.common.util.storage

import android.content.Context
import android.os.Build.VERSION.SDK_INT
import android.os.Build.VERSION_CODES.R
import android.os.Environment
import android.os.Environment.DIRECTORY_DOCUMENTS
import android.os.Environment.DIRECTORY_DOWNLOADS
import android.os.Environment.getExternalStoragePublicDirectory
import android.os.StatFs
import android.os.storage.StorageManager
import java.io.File
import kotlin.math.roundToInt

object StorageUtil {

    data class StorageInfo(
        val totalBytes: Long,
        val freeBytes: Long,
        val usedBytes: Long,
        val usedPercent: Int,
        val freePercent: Int
    )

    fun getStorageInfo(context: Context): StorageInfo {
        val storageManager = context.getSystemService(StorageManager::class.java)

        val primaryDir = if (SDK_INT >= R) {
            storageManager.primaryStorageVolume.directory
        } else {
            @Suppress("DEPRECATION")
            Environment.getExternalStorageDirectory()
        } ?: Environment.getDataDirectory()
        val statFs = StatFs(primaryDir.absolutePath)
        val totalBytes = statFs.totalBytes
        val freeBytes = statFs.availableBytes
        val usedBytes = (totalBytes - freeBytes).coerceAtLeast(0L)
        val usedPercent = if (totalBytes > 0L) {
            ((usedBytes * 100.0) / totalBytes).roundToInt()
        } else 0
        val freePercent = 100 - usedPercent

        return StorageInfo(
            totalBytes = totalBytes,
            freeBytes = freeBytes,
            usedBytes = usedBytes,
            usedPercent = usedPercent,
            freePercent = freePercent
        )
    }

    fun isStorageFull(storageInfo: StorageInfo?): Boolean {
        if (storageInfo == null) return false
        val minimumFreeBytes = 500 * 1024 * 1024
        return storageInfo.freeBytes < minimumFreeBytes
    }

    fun getMeverFolder(): File = getDownloadFolder(DownloadLocation())

    fun getDownloadFolder(location: DownloadLocation): File {
        val environmentDir = when (location.baseDirectory) {
            DownloadBaseDirectory.DOWNLOADS -> DIRECTORY_DOWNLOADS
            DownloadBaseDirectory.DOCUMENTS -> DIRECTORY_DOCUMENTS
        }
        val baseDir = getExternalStoragePublicDirectory(environmentDir)
        val folder = File(baseDir, location.sanitizedSubFolder)
        if (folder.exists().not()) folder.mkdirs()
        return folder
    }

    fun getAudioFolder(): File {
        val folder = getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
        if (folder.exists().not()) folder.mkdirs()
        return folder
    }
}