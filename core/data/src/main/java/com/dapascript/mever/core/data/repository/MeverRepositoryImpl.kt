package com.dapascript.mever.core.data.repository

import android.graphics.Bitmap
import android.net.Uri
import android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME
import android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID
import android.provider.DocumentsContract.Document.COLUMN_LAST_MODIFIED
import android.provider.DocumentsContract.buildChildDocumentsUriUsingTree
import android.provider.DocumentsContract.buildDocumentUriUsingTree
import android.provider.DocumentsContract.getTreeDocumentId
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.workDataOf
import com.dapascript.mever.core.common.util.encodeMetaData
import com.dapascript.mever.core.common.util.getContentTypeFromFile
import com.dapascript.mever.core.common.util.isVideo
import com.dapascript.mever.core.common.util.parseMetaData
import com.dapascript.mever.core.common.util.sanitizeFilename
import com.dapascript.mever.core.common.util.saveBitmapToFile
import com.dapascript.mever.core.common.util.storage.DownloadBaseDirectory
import com.dapascript.mever.core.common.util.storage.DownloadLocation
import com.dapascript.mever.core.common.util.storage.DownloadLocation.Companion.DEFAULT_SUBFOLDER
import com.dapascript.mever.core.common.util.storage.StorageUtil.getDownloadFolder
import com.dapascript.mever.core.common.util.worker.WorkerConstant.ACTION_DOWNLOAD
import com.dapascript.mever.core.common.util.worker.WorkerConstant.ACTION_GENERATE_AI
import com.dapascript.mever.core.common.util.worker.WorkerConstant.KEY_ACTION
import com.dapascript.mever.core.common.util.worker.WorkerConstant.KEY_ART_STYLE
import com.dapascript.mever.core.common.util.worker.WorkerConstant.KEY_IS_FROM_NOTIF
import com.dapascript.mever.core.common.util.worker.WorkerConstant.KEY_PROMPT
import com.dapascript.mever.core.common.util.worker.WorkerConstant.KEY_QUALITY
import com.dapascript.mever.core.common.util.worker.WorkerConstant.KEY_TYPE
import com.dapascript.mever.core.common.util.worker.WorkerConstant.KEY_URL
import com.dapascript.mever.core.common.util.worker.WorkerConstant.TYPE_AUDIO
import com.dapascript.mever.core.common.util.worker.WorkerConstant.TYPE_VIDEO
import com.dapascript.mever.core.data.model.local.ContentEntity
import com.dapascript.mever.core.data.model.local.ImageAiEntity
import com.dapascript.mever.core.data.model.local.WaStatusEntity
import com.dapascript.mever.core.data.model.local.WaType
import com.dapascript.mever.core.data.repository.base.BaseRepository
import com.dapascript.mever.core.data.repository.base.BaseRepositoryArgs
import com.dapascript.mever.core.data.source.local.MeverDataStore
import com.dapascript.mever.core.data.worker.MeverWorker
import com.dapascript.mever.core.data.source.local.MeverDataStore.Companion.KEY_ADS_THRESHOLD
import com.dapascript.mever.core.data.source.local.MeverDataStore.Companion.KEY_CLICK_COUNT
import com.dapascript.mever.core.data.source.local.MeverDataStore.Companion.KEY_DOWNLOAD_BASE_DIR
import com.dapascript.mever.core.data.source.local.MeverDataStore.Companion.KEY_DOWNLOAD_SUBFOLDER
import com.dapascript.mever.core.data.source.local.MeverDataStore.Companion.MAX_ADS_THRESHOLD
import com.dapascript.mever.core.data.source.local.MeverDataStore.Companion.MIN_ADS_THRESHOLD
import com.dapascript.mever.core.data.source.remote.ApiService
import com.ketch.DownloadModel
import com.ketch.Ketch
import com.ketch.Status.CANCELLED
import com.ketch.Status.PROGRESS
import com.ketch.Status.QUEUED
import com.ketch.Status.STARTED
import com.ketch.Status.SUCCESS
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody.Part.Companion.createFormData
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject

internal class MeverRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val ketch: Ketch,
    private val dataStore: MeverDataStore,
    args: BaseRepositoryArgs
) : MeverRepository, BaseRepository(args) {

    @Volatile
    private var cachedDownloadLocation = DownloadLocation()

    private val downloadLocationReady = CompletableDeferred<DownloadLocation>()

    private val repositoryScope = CoroutineScope(SupervisorJob() + IO)

    init {
        repositoryScope.launch {
            observeDownloadLocation().collect { location ->
                cachedDownloadLocation = location
                if (downloadLocationReady.isCompleted.not()) {
                    downloadLocationReady.complete(location)
                }
            }
        }
    }

    override fun getAppConfig() = safeApiCall {
        apiService.getAppConfig().mapToEntity()
    }

    override fun getDownloader(
        url: String,
        quality: String
    ) = safeWorkerCall<List<ContentEntity>>(
        serviceType = ACTION_DOWNLOAD,
        requestParam = workDataOf(
            KEY_URL to url,
            KEY_QUALITY to quality,
            KEY_TYPE to if (quality.contains("kbps", true)) TYPE_AUDIO else TYPE_VIDEO
        )
    )

    override fun getImageSearch(query: String) = safeApiCall {
        apiService.getImageSearch(query).mapToEntity() ?: emptyList()
    }

    override fun getArtworks(
        query: String,
        page: Int,
        limit: Int
    ) = safeApiCall {
        val searchQuery = query.ifBlank { "painting" }
        apiService.getArtworks(query = searchQuery, page = page, limit = limit).mapToEntity()
    }

    override fun getImageAiGenerator(
        prompt: String,
        artStyle: String
    ) = safeWorkerCall<ImageAiEntity>(
        serviceType = ACTION_GENERATE_AI,
        requestParam = workDataOf(
            KEY_PROMPT to prompt.take(1000),
            KEY_ART_STYLE to artStyle
        )
    )

    override fun postReportAiImage(message: String) = safeApiCall {
        apiService.reportAiImage(message)
    }

    override fun uploadImage(bitmap: Bitmap, fileName: String) = safeApiCall {
        val cacheFile = File(context.cacheDir, sanitizeFilename(fileName))
        try {
            val isSaved = saveBitmapToFile(bitmap, cacheFile, true)
            if (isSaved.not()) throw Exception("Failed to save bitmap to cache")

            val reqType = "fileupload".toRequestBody("text/plain".toMediaTypeOrNull())
            val time = "1h".toRequestBody("text/plain".toMediaTypeOrNull())
            val mimeType = getContentTypeFromFile(cacheFile)
            val requestFile = cacheFile.asRequestBody(mimeType?.toMediaTypeOrNull())
            val body = createFormData("fileToUpload", cacheFile.name, requestFile)
            apiService.uploadToLitterbox(
                reqtype = reqType,
                time = time,
                fileToUpload = body
            ).string()
        } finally {
            if (cacheFile.exists()) cacheFile.delete()
        }
    }

    override fun observeDownloads() = ketch.observeDownloads()
        .onEach { downloads ->
            downloads.filter { it.status == CANCELLED }.forEach { ketch.clearDb(it.id) }
        }
        .map { downloads ->
            downloads.filter { it.status != CANCELLED }.map { item ->
                val [thumbnail, originalFileName] = parseMetaData(item.metaData)
                val folder = item.path.takeIf { it.isNotBlank() }?.let(::File)
                    ?: getDownloadFolder(cachedDownloadLocation)
                item.copy(
                    path = File(folder, item.fileName).absolutePath,
                    fileName = originalFileName ?: item.fileName,
                    metaData = thumbnail ?: ""
                )
            }.sortedWith(
                compareByDescending<DownloadModel> {
                    it.status in listOf(QUEUED, STARTED, PROGRESS)
                }.thenByDescending { it.timeQueued }
            )
        }

    override fun download(
        url: String,
        fileName: String,
        tag: String,
        thumbnail: String
    ) {
        val sanitized = sanitizeFilename(fileName)
        val enqueueDownload: (DownloadLocation) -> Unit = { location ->
            val downloadFolder = getDownloadFolder(location)
            ketch.download(
                url = url,
                path = downloadFolder.path,
                fileName = sanitized,
                tag = tag,
                metaData = encodeMetaData(thumbnail, fileName)
            )
        }
        if (downloadLocationReady.isCompleted) {
            enqueueDownload(cachedDownloadLocation)
        } else {
            repositoryScope.launch {
                enqueueDownload(downloadLocationReady.await())
            }
        }
    }

    override fun pauseDownload(id: Int) = ketch.pause(id)

    override fun resumeDownload(id: Int) = ketch.resume(id)

    override fun retryDownload(id: Int) = ketch.retry(id)

    override fun pauseAllDownloads() = ketch.pauseAll()

    override fun deleteDownload(id: Int) = ketch.clearDb(id, deleteFile = true)

    override fun deleteDownloads(ids: List<Int>) {
        ids.forEach { ketch.clearDb(it, deleteFile = true) }
    }

    override fun deleteAllDownloads() = ketch.clearAllDb(deleteFile = true)

    override suspend fun refreshDownloadDatabase() {
        val fallbackLocation = downloadLocationReady.await()
        ketch.observeDownloads().take(1).collect { downloads ->
            val missingIds = withContext(IO) {
                downloads
                    .filter {
                        if (it.status != SUCCESS) return@filter false
                        val folder = it.path.takeIf { path -> path.isNotBlank() }?.let(::File)
                            ?: getDownloadFolder(fallbackLocation)
                        File(folder, it.fileName).exists().not()
                    }
                    .map { it.id }
            }
            missingIds.forEach { ketch.clearDb(it) }
        }
    }

    override fun enqueueQuickDownload(url: String) {
        val inputData = Data.Builder()
            .putString(KEY_ACTION, ACTION_DOWNLOAD)
            .putString(KEY_URL, url)
            .putBoolean(KEY_IS_FROM_NOTIF, true)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<MeverWorker>()
            .setInputData(inputData)
            .build()

        workManager.enqueue(workRequest)
    }

    override fun observeDownloadLocation(): Flow<DownloadLocation> = combine(
        dataStore.getPreference(KEY_DOWNLOAD_BASE_DIR, DownloadBaseDirectory.DOWNLOADS.name),
        dataStore.getPreference(KEY_DOWNLOAD_SUBFOLDER, DEFAULT_SUBFOLDER)
    ) { baseDirName, subFolder ->
        DownloadLocation(
            baseDirectory = DownloadBaseDirectory.fromName(baseDirName),
            subFolder = subFolder
        )
    }.distinctUntilChanged().onEach { cachedDownloadLocation = it }

    override suspend fun saveDownloadLocation(location: DownloadLocation) {
        val sanitized = DownloadLocation(
            baseDirectory = location.baseDirectory,
            subFolder = location.sanitizedSubFolder
        )
        cachedDownloadLocation = sanitized
        if (downloadLocationReady.isCompleted.not()) {
            downloadLocationReady.complete(sanitized)
        }
        dataStore.savePreference(KEY_DOWNLOAD_BASE_DIR, sanitized.baseDirectory.name)
        dataStore.savePreference(KEY_DOWNLOAD_SUBFOLDER, sanitized.sanitizedSubFolder)
    }

    override fun <T : Any> getPreference(
        keyName: String,
        defaultValue: T
    ) = dataStore.getPreference(keyName, defaultValue)

    override suspend fun <T : Any> savePreference(keyName: String, value: T) {
        dataStore.savePreference(keyName, value)
    }

    override fun getClickCount(): Flow<Int> = dataStore.getPreference(
        keyName = KEY_CLICK_COUNT,
        defaultValue = 0
    )

    override fun getAdsThreshold(): Flow<Int> = dataStore.getPreference(
        keyName = KEY_ADS_THRESHOLD,
        defaultValue = (MIN_ADS_THRESHOLD..MAX_ADS_THRESHOLD).random()
    )

    override suspend fun incrementClickCount() {
        val currentCount = getClickCount().first()
        val threshold = getAdsThreshold().first()
        val newCount = currentCount + 1

        if (newCount >= threshold) {
            savePreference(
                keyName = KEY_CLICK_COUNT,
                value = 0
            )
            savePreference(
                keyName = KEY_ADS_THRESHOLD,
                value = (MIN_ADS_THRESHOLD..MAX_ADS_THRESHOLD).random()
            )
        } else {
            savePreference(
                keyName = KEY_CLICK_COUNT,
                value = newCount
            )
        }
    }

    override suspend fun fetchWhatsAppStatuses(
        folderUri: Uri,
        type: WaType
    ): List<WaStatusEntity> {
        val statuses = mutableListOf<WaStatusEntity>()

        try {
            val treeDocumentId = getTreeDocumentId(folderUri)
            val childrenUri = buildChildDocumentsUriUsingTree(
                folderUri,
                treeDocumentId
            )
            val projection = arrayOf(
                COLUMN_DOCUMENT_ID,
                COLUMN_DISPLAY_NAME,
                COLUMN_LAST_MODIFIED
            )

            context.contentResolver.query(
                childrenUri, projection, null, null, null
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(COLUMN_DOCUMENT_ID)
                val nameColumn = cursor.getColumnIndexOrThrow(COLUMN_DISPLAY_NAME)
                val modifiedColumn = cursor.getColumnIndexOrThrow(COLUMN_LAST_MODIFIED)

                while (cursor.moveToNext()) {
                    val documentId = cursor.getString(idColumn)
                    val name = cursor.getString(nameColumn)
                    val extension = name.substringAfterLast(".", "").lowercase()
                    val isValidMedia = extension in listOf("jpg", "mp4")

                    name?.let {
                        if (isValidMedia) {
                            val fileUri = buildDocumentUriUsingTree(folderUri, documentId)
                            val lastModified = cursor.getLong(modifiedColumn)

                            statuses.add(
                                WaStatusEntity(
                                    uri = fileUri,
                                    name = name,
                                    lastModified = lastModified,
                                    waType = type,
                                    isVideo = isVideo(name)
                                )
                            )
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return statuses
    }
}