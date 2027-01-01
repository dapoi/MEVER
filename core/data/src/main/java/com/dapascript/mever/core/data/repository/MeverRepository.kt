package com.dapascript.mever.core.data.repository

import android.graphics.Bitmap
import android.net.Uri
import com.dapascript.mever.core.common.util.state.ApiState
import com.dapascript.mever.core.common.util.storage.DownloadLocation
import com.dapascript.mever.core.data.model.local.AppConfigEntity
import com.dapascript.mever.core.data.model.local.ArtEntity
import com.dapascript.mever.core.data.model.local.ContentEntity
import com.dapascript.mever.core.data.model.local.ImageAiEntity
import com.dapascript.mever.core.data.model.local.WaStatusEntity
import com.dapascript.mever.core.data.model.local.WaType
import com.ketch.DownloadModel
import kotlinx.coroutines.flow.Flow

interface MeverRepository {
    // App Config & Search
    fun getAppConfig(): Flow<ApiState<AppConfigEntity?>>
    fun getDownloader(
        url: String,
        quality: String
    ): Flow<ApiState<List<ContentEntity>>>
    fun getImageSearch(query: String): Flow<ApiState<List<ContentEntity>>>
    fun getArtworks(
        query: String = "",
        page: Int = 1,
        limit: Int = 50
    ): Flow<ApiState<List<ArtEntity>>>
    fun getImageAiGenerator(
        prompt: String,
        artStyle: String
    ): Flow<ApiState<ImageAiEntity?>>
    fun postReportAiImage(message: String): Flow<ApiState<Unit>>
    fun uploadImage(bitmap: Bitmap, fileName: String): Flow<ApiState<String?>>

    // Downloads
    fun observeDownloads(): Flow<List<DownloadModel>>
    fun download(
        url: String,
        fileName: String,
        tag: String,
        thumbnail: String = ""
    )
    fun pauseDownload(id: Int)
    fun resumeDownload(id: Int)
    fun retryDownload(id: Int)
    fun pauseAllDownloads()
    fun deleteDownload(id: Int)
    fun deleteDownloads(ids: List<Int>)
    fun deleteAllDownloads()
    suspend fun refreshDownloadDatabase()
    fun enqueueQuickDownload(url: String)

    // Preferences (DataStore)
    fun observeDownloadLocation(): Flow<DownloadLocation>
    suspend fun saveDownloadLocation(location: DownloadLocation)
    fun <T : Any> getPreference(keyName: String, defaultValue: T): Flow<T>
    suspend fun <T : Any> savePreference(keyName: String, value: T)

    // Click Count & Ads Threshold
    fun getClickCount(): Flow<Int>
    fun getAdsThreshold(): Flow<Int>
    suspend fun incrementClickCount()

    // WhatsApp Status
    suspend fun fetchWhatsAppStatuses(
        folderUri: Uri,
        type: WaType
    ): List<WaStatusEntity>
}