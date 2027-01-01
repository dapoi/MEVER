package com.dapascript.mever.core.common.util

import android.R.anim.fade_in
import android.R.anim.fade_out
import android.app.Activity
import android.app.Activity.OVERRIDE_TRANSITION_OPEN
import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.Intent.ACTION_SENDTO
import android.content.Intent.ACTION_VIEW
import android.content.Intent.EXTRA_EMAIL
import android.content.Intent.EXTRA_SUBJECT
import android.content.Intent.EXTRA_TEXT
import android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.content.pm.PackageManager
import android.content.pm.PackageManager.NameNotFoundException
import android.graphics.Bitmap
import android.graphics.Bitmap.CompressFormat.JPEG
import android.graphics.Bitmap.CompressFormat.PNG
import android.graphics.Bitmap.Config.ARGB_8888
import android.graphics.BitmapFactory
import android.graphics.BitmapFactory.decodeStream
import android.graphics.Canvas
import android.graphics.Paint
import android.media.MediaScannerConnection
import android.net.Uri
import android.net.Uri.fromParts
import android.os.Build.VERSION.SDK_INT
import android.os.Build.VERSION_CODES.Q
import android.os.Build.VERSION_CODES.TIRAMISU
import android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE
import android.os.Environment.DIRECTORY_DOWNLOADS
import android.os.Environment.DIRECTORY_PICTURES
import android.os.Environment.getExternalStoragePublicDirectory
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI
import android.provider.MediaStore.MediaColumns.DISPLAY_NAME
import android.provider.MediaStore.MediaColumns.MIME_TYPE
import android.provider.MediaStore.MediaColumns.RELATIVE_PATH
import android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS
import android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS
import android.provider.Settings.EXTRA_APP_PACKAGE
import android.webkit.MimeTypeMap.getSingleton
import android.widget.Toast
import android.widget.Toast.LENGTH_SHORT
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration.Companion.Underline
import androidx.compose.ui.text.withStyle
import androidx.core.app.ShareCompat.IntentBuilder
import androidx.core.content.FileProvider.getUriForFile
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import androidx.core.net.toUri
import androidx.core.view.WindowCompat.getInsetsController
import androidx.core.view.WindowInsetsCompat.Type.systemBars
import androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
import androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
import coil3.imageLoader
import com.dapascript.mever.core.common.R
import com.dapascript.mever.core.common.util.storage.DownloadLocation
import com.dapascript.mever.core.common.util.PlatformType.ALL
import com.dapascript.mever.core.common.util.PlatformType.APPLE_MUSIC
import com.dapascript.mever.core.common.util.PlatformType.CAPCUT
import com.dapascript.mever.core.common.util.PlatformType.DOUYIN
import com.dapascript.mever.core.common.util.PlatformType.FACEBOOK
import com.dapascript.mever.core.common.util.PlatformType.INSTAGRAM
import com.dapascript.mever.core.common.util.PlatformType.PINTEREST
import com.dapascript.mever.core.common.util.PlatformType.PIXIV
import com.dapascript.mever.core.common.util.PlatformType.SOUNDCLOUD
import com.dapascript.mever.core.common.util.PlatformType.SPOTIFY
import com.dapascript.mever.core.common.util.PlatformType.TERABOX
import com.dapascript.mever.core.common.util.PlatformType.THREADS
import com.dapascript.mever.core.common.util.PlatformType.TIKTOK
import com.dapascript.mever.core.common.util.PlatformType.VIDEY
import com.dapascript.mever.core.common.util.PlatformType.X
import com.dapascript.mever.core.common.util.PlatformType.YOUTUBE
import com.dapascript.mever.core.common.util.PlatformType.YOUTUBE_MUSIC
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.OutputStream
import java.net.URL
import java.text.DateFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar.getInstance
import java.util.Locale.ROOT
import java.util.Locale.getDefault

private const val META_DATA_DELIMITER = "|ORIGINAL_NAME="

suspend fun fetchPhotoFromUrl(url: String) = withContext(IO) {
    try {
        decodeStream(URL(url).openStream())
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

suspend fun getExtensionFromUrl(
    url: String,
    extensionFromResponse: String
) = withContext(IO) {
    val okhttpClient = OkHttpClient()
    val request = Request.Builder()
        .url(url)
        .get()
        .build()

    try {
        val client = okhttpClient.newCall(request).execute()
        val contentType = client.body?.contentType()?.toString() ?: ""
        if (extensionFromResponse.isEmpty()) when {
            contentType.contains("video") || contentType.contains("mp4") -> ".mp4"
            contentType.contains("audio") -> ".mp3"
            else -> ".jpg"
        } else if (extensionFromResponse == "All Images") ".jpg" else ".$extensionFromResponse"
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

suspend fun saveBitmapToStorage(
    context: Context,
    bitmap: Bitmap,
    fileName: String,
    isPng: Boolean = false
) = withContext(IO) {
    val extension = if (isPng) "png" else "jpeg"
    val mimeType = if (isPng) "image/png" else "image/jpeg"
    val format = if (isPng) PNG else JPEG

    val values = ContentValues().apply {
        put(
            DISPLAY_NAME,
            if (fileName.endsWith(".$extension")) fileName else "$fileName.$extension"
        )
        put(MIME_TYPE, mimeType)
        if (SDK_INT >= Q) put(RELATIVE_PATH, DIRECTORY_PICTURES)
    }

    val resolver = context.contentResolver
    val uri = resolver.insert(EXTERNAL_CONTENT_URI, values)

    try {
        uri?.let {
            val outputStream: OutputStream? = resolver.openOutputStream(it)
            outputStream?.use { stream ->
                bitmap.compress(format, 100, stream)
            }
            true
        } ?: false
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

suspend fun saveBitmapToFile(
    bitmap: Bitmap,
    file: File,
    isPng: Boolean = false
) = withContext(IO) {
    try {
        val format = if (isPng) PNG else JPEG
        file.outputStream().use {
            bitmap.compress(format, 100, it)
        }
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

fun calculateDownloadedMegabytes(progress: Int, totalBytes: Long): String {
    val downloadedBytes = progress / 100.0 * totalBytes
    return getTwoDecimals(value = downloadedBytes / (1024.0 * 1024.0))
}

fun getTwoDecimals(value: Double) = String.format(ROOT, "%.2f", value)

fun getContentType(path: String): String {
    if (path.isEmpty()) return "..."
    val extension = path.substringAfterLast(".", "").lowercase()
    return when (extension) {
        "mp4" -> "video/mp4"
        "png" -> "image/png"
        "mp3" -> "audio/mpeg"
        "jpg", "jpeg" -> "image/jpeg"
        else -> "image/jpeg"
    }
}

fun getContentTypeFromFile(file: File) =
    getSingleton().getMimeTypeFromExtension(file.extension.lowercase())

fun shareContent(context: Context, files: List<File>) {
    try {
        if (files.isEmpty()) return

        val uris = files.map { file ->
            getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        }
        val mimes = files.map { getContentTypeFromFile(it) ?: "*/*" }.toSet()
        val mime = if (mimes.size == 1) {
            mimes.first()
        } else {
            val top = mimes.map { it.substringBefore('/') }.toSet().filter { it.isNotBlank() }
            if (top.size == 1) "${top.first()}/*" else "*/*"
        }

        IntentBuilder(context)
            .setType(mime)
            .setSubject("MEVER Shared Content")
            .setChooserTitle("Share with")
            .apply {
                uris.forEach { addStream(it) }
            }
            .startChooser()

    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun shareContent(
    context: Context,
    contentPath: String,
    isCache: Boolean = false
) {
    try {
        val isContentUri = contentPath.startsWith("content://")
        val uri = when {
            isContentUri -> contentPath.toUri()

            isCache -> {
                val cacheFile = File(contentPath)
                val stream = cacheFile.inputStream()
                val tempFile = File.createTempFile(
                    "shared_content",
                    cacheFile.extension,
                    context.cacheDir
                ).apply {
                    outputStream().use { output -> stream.copyTo(output) }
                }
                getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    tempFile
                )
            }

            else -> getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                File(contentPath)
            )
        }
        val mimeType = if (isContentUri) context.contentResolver.getType(uri) ?: "*/*"
        else getContentTypeFromFile(File(contentPath))

        IntentBuilder(context)
            .setType(mimeType)
            .setSubject("MEVER Shared Content")
            .addStream(uri)
            .setChooserTitle("Share with")
            .startChooser()
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun navigateToMusic(context: Context, file: File) {
    try {
        val uri = getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(ACTION_VIEW).apply {
            setDataAndType(uri, getContentTypeFromFile(file))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun navigateToNotificationSettings(context: Context) {
    try {
        context.startActivity(
            Intent(ACTION_APP_NOTIFICATION_SETTINGS).putExtra(
                EXTRA_APP_PACKAGE,
                context.packageName
            )
        )
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun navigateToGmail(context: Context) {
    try {
        val intent = Intent(ACTION_SENDTO).apply {
            data = "mailto:".toUri()
            putExtra(EXTRA_EMAIL, arrayOf("daffaprabowo5@gmail.com"))
            putExtra(EXTRA_SUBJECT, "MEVER Feedback")
            putExtra(EXTRA_TEXT, "Hello, I would like to share my feedback about MEVER.")
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, R.string.gmail_not_found, LENGTH_SHORT).show()
    }
}

fun navigateToBrowser(context: Context, url: String) {
    val intent = Intent(ACTION_VIEW, url.toUri())
    context.startActivity(intent)
}

fun navigateToAppSettings(activity: Activity) {
    Intent(
        ACTION_APPLICATION_DETAILS_SETTINGS,
        fromParts("package", activity.packageName, null)
    ).also(activity::startActivity)
}

fun navigateToWaStore(activity: Activity, appPackageName: String = "com.whatsapp") {
    try {
        activity.startActivity(
            Intent(
                ACTION_VIEW,
                "market://details?id=$appPackageName".toUri()
            ).apply {
                addFlags(FLAG_ACTIVITY_NEW_TASK)
            }
        )
    } catch (_: ActivityNotFoundException) {
        activity.startActivity(
            Intent(
                ACTION_VIEW,
                "https://play.google.com/store/apps/details?id=$appPackageName".toUri()
            )
        )
    }
}

fun navigateToSystemGallery(context: Context) {
    val intent = Intent.makeMainSelectorActivity(
        Intent.ACTION_MAIN,
        Intent.CATEGORY_APP_GALLERY
    ).apply { addFlags(FLAG_ACTIVITY_NEW_TASK) }

    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        val fallbackIntent = Intent(ACTION_VIEW).apply {
            setDataAndType(EXTERNAL_CONTENT_URI, "image/*")
            addFlags(FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(fallbackIntent)
        } catch (_: Exception) {
            Toast.makeText(context, R.string.gallery_not_found, LENGTH_SHORT).show()
        }
    }
}

fun navigateToMusicFolder(context: Context) {
    val musicFolderUri = DocumentsContract.buildDocumentUri(
        "com.android.externalstorage.documents",
        "primary:Music"
    )
    val folderIntent = Intent(ACTION_VIEW).apply {
        setDataAndType(musicFolderUri, DocumentsContract.Document.MIME_TYPE_DIR)
        addFlags(FLAG_ACTIVITY_NEW_TASK)
    }

    try {
        context.startActivity(folderIntent)
    } catch (_: Exception) {
        val musicAppIntent = Intent.makeMainSelectorActivity(
            Intent.ACTION_MAIN,
            Intent.CATEGORY_APP_MUSIC
        ).apply { addFlags(FLAG_ACTIVITY_NEW_TASK) }

        try {
            context.startActivity(musicAppIntent)
        } catch (_: Exception) {
            val fallbackIntent = Intent(ACTION_VIEW).apply {
                setDataAndType(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, "audio/*")
                addFlags(FLAG_ACTIVITY_NEW_TASK)
            }

            try {
                context.startActivity(fallbackIntent)
            } catch (_: Exception) {
                Toast.makeText(context, R.string.music_folder_not_found, LENGTH_SHORT).show()
            }
        }
    }
}

fun navigateToMeverFolder(
    context: Context,
    location: DownloadLocation = DownloadLocation()
) {
    val meverFolderUri = DocumentsContract.buildDocumentUri(
        "com.android.externalstorage.documents",
        location.documentsUriId
    )
    val folderIntent = Intent(ACTION_VIEW).apply {
        setDataAndType(meverFolderUri, DocumentsContract.Document.MIME_TYPE_DIR)
        addFlags(FLAG_ACTIVITY_NEW_TASK)
    }

    try {
        context.startActivity(folderIntent)
    } catch (_: Exception) {
        val downloadsIntent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
            addFlags(FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(downloadsIntent)
        } catch (_: Exception) {
            navigateToSystemGallery(context)
        }
    }
}

fun syncToGallery(context: Context, fileName: String) {
    val folder = File(getExternalStoragePublicDirectory(DIRECTORY_DOWNLOADS), "MEVER")
    val file = File(folder, fileName)
    if (file.exists()) {
        MediaScannerConnection.scanFile(
            context,
            arrayOf(file.absolutePath),
            null,
            null
        )
    }
}

fun syncFileToGallery(context: Context, file: File) {
    if (file.exists()) {
        MediaScannerConnection.scanFile(
            context,
            arrayOf(file.absolutePath),
            null,
            null
        )
    }
}

fun convertToTimeFormat(milliseconds: Long): String {
    val seconds = milliseconds / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    return when {
        hours > 0 -> String.format(
            getDefault(),
            "%02d:%02d:%02d",
            hours,
            minutes % 60,
            seconds % 60
        )

        else -> String.format(getDefault(), "%02d:%02d", minutes, seconds % 60)
    }
}

fun getPlatformType(url: String, type: String = "video"): PlatformType {
    val listAppleMusicUrl = listOf("music.apple.com", "itunes.apple.com")
    val listCapCutUrl = listOf("capcut.com", "capcut.app.goo.gl", "capcut.page.link")
    val listDouyinUrl = listOf("douyin.com", "iesdouyin.com", "douyinv.com", "douyin.su")
    val listFbUrl = listOf("facebook.com", "fb.com", "m.facebook.com", "fb.watch")
    val listInstagramUrl = listOf("instagram.com", "instagr.am", "ig.com")
    val listPinterestUrl = listOf("pinterest.com", "pin.it", "pinterest.co.uk")
    val listPixivUrl = listOf("pixiv.net", "pximg.net", "pixiv.app.goo.gl")
    val listSoundCloudUrl = listOf("soundcloud.com", "snd.sc", "soundcloud.app.goo.gl")
    val listSpotifyUrl = listOf("spotify.com", "spoti.fi", "spotify.link")
    val listTeraboxUrl = listOf("terabox.com", "terabox.co", "terabox.net")
    val listThreadsUrl = listOf("threads.net", "threadsthis.com", "threadsthis.net", "threads.com")
    val listTiktokUrl = listOf("tiktok.com", "tiktokv.com", "tiktokcdn.com")
    val listTwitterUrl = listOf("x.com", "twitter.com", "t.co", "mobile.twitter.com")
    val listVideyUrl = listOf("videy.com", "videy.net", "videy.co")
    val listYouTubeUrl = listOf("youtube.com", "youtu.be", "m.youtube.com", "yt.com")

    return when {
        listAppleMusicUrl.any { url.contains(it) } -> APPLE_MUSIC
        listCapCutUrl.any { url.contains(it) } -> CAPCUT
        listDouyinUrl.any { url.contains(it) } -> DOUYIN
        listFbUrl.any { url.contains(it) } -> FACEBOOK
        listInstagramUrl.any { url.contains(it) } -> INSTAGRAM
        listPinterestUrl.any { url.contains(it) } -> PINTEREST
        listPixivUrl.any { url.contains(it) } -> PIXIV
        listSoundCloudUrl.any { url.contains(it) } -> SOUNDCLOUD
        listSpotifyUrl.any { url.contains(it) } -> SPOTIFY
        listTeraboxUrl.any { url.contains(it) } -> TERABOX
        listThreadsUrl.any { url.contains(it) } -> THREADS
        listTiktokUrl.any { url.contains(it) } -> TIKTOK
        listTwitterUrl.any { url.contains(it) } -> X
        listVideyUrl.any { url.contains(it) } -> VIDEY
        listYouTubeUrl.any { url.contains(it) } -> {
            if (type.contains("audio")) YOUTUBE_MUSIC else YOUTUBE
        }

        else -> ALL
    }
}

fun isVideo(source: String) = source.endsWith(".mp4")

fun isMusic(source: String) = source.endsWith(".mp3")

fun changeToCurrentDate(date: Long): String {
    val calendar = getInstance()
    val dateFormat = SimpleDateFormat("yyyy.MM.dd - HH_mm_ss", getDefault())
    calendar.timeInMillis = date
    return dateFormat.format(calendar.time)
}

fun hideSystemBar(activity: Activity, value: Boolean) = with(activity) {
    val insetsController = getInsetsController(window, window.decorView)
    if (value) {
        insetsController.hide(systemBars())
        insetsController.systemBarsBehavior = BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    } else {
        insetsController.show(systemBars())
        insetsController.systemBarsBehavior = BEHAVIOR_DEFAULT
    }
}

fun getAppVersion(context: Context) = try {
    val packageInfo = if (SDK_INT >= TIRAMISU) {
        context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.PackageInfoFlags.of(0)
        )
    } else {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(context.packageName, 0)
    }
    "v${packageInfo.versionName}"
} catch (e: Exception) {
    e.printStackTrace()
    "v1.0.0"
}

fun isAppInstalled(context: Context, packageName: String) = try {
    if (SDK_INT >= TIRAMISU) {
        context.packageManager.getPackageInfo(
            packageName,
            PackageManager.PackageInfoFlags.of(0)
        )
    } else {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(packageName, 0)
    }
    true
} catch (_: NameNotFoundException) {
    false
}

suspend fun cleanCache(context: Context, activity: Activity) = withContext(IO) {
    try {
        val cacheDir = context.cacheDir
        cacheDir.deleteRecursively()
        context.imageLoader.apply {
            diskCache?.clear()
            memoryCache?.clear()
        }
    } catch (e: Exception) {
        e.printStackTrace()
    } finally {
        recreateActivity(context, activity)
    }
}

fun sanitizeFilename(filename: String): String {
    val illegalCharsRegex = Regex("[\\\\/:*?\"<>|\\x00-\\x1F\\x7F]")
    val sanitized = filename.replace(illegalCharsRegex, "_")
    return sanitized.replace(Regex("_{2,}"), "_").trim('_', ' ')
}

fun encodeMetaData(thumbnail: String, originalFileName: String): String {
    return "$thumbnail$META_DATA_DELIMITER$originalFileName"
}

fun parseMetaData(metaData: String?): Pair<String?, String?> {
    if (metaData.isNullOrEmpty()) return Pair(null, null)
    if (!metaData.contains(META_DATA_DELIMITER)) {
        return Pair(metaData, null)
    }
    val parts = metaData.split(META_DATA_DELIMITER, limit = 2)
    val thumbnail = parts.getOrNull(0)?.ifEmpty { null }
    val originalFileName = parts.getOrNull(1)?.ifEmpty { null }
    return Pair(thumbnail, originalFileName)
}

fun displayFileName(fileName: String) = try {
    val nameWithoutExt = fileName.substringBeforeLast(".")
    val cleanName = nameWithoutExt.replace("null", "", ignoreCase = true)
        .replace(Regex("\\s\\(\\d+\\)"), "")
        .trim()
    val dateRegex = Regex("(\\d{4})\\.(\\d{2})\\.(\\d{2})")
    val dateMatch = dateRegex.find(cleanName)

    if (dateMatch != null) {
        val [year, month, day] = dateMatch.destructured
        val monthName = DateFormatSymbols
            .getInstance(getDefault())
            .shortMonths
            .getOrNull(month.toInt() - 1) ?: month
        val timeRegex = Regex("(\\d{2})[._\\s](\\d{2})[._\\s](\\d{2})")
        val timeMatch = timeRegex.find(cleanName, dateMatch.range.last)

        val timeString = if (timeMatch != null) {
            val [hour, minute, second] = timeMatch.destructured
            "$hour:$minute:$second"
        } else ""
        val prefix = cleanName.substringBefore(dateMatch.value)
            .replace("_", " ")
            .trim()
        val finalPrefix = if (prefix.isEmpty()) "MEVER" else prefix.uppercase()

        "$finalPrefix - ${day.toInt()} $monthName $year - $timeString"
    } else {
        cleanName.replace("_", " ")
            .trim()
            .split(" ")
            .joinToString(" ") { word -> word.uppercase() }
    }
} catch (_: Exception) {
    fileName
}

fun recreateActivity(context: Context, activity: Activity) {
    val intent = activity.intent.apply {
        addFlags(FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TASK)
    }
    context.startActivity(intent)
    activity.finish()
    if (SDK_INT >= UPSIDE_DOWN_CAKE) {
        activity.overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, fade_in, fade_out)
    } else {
        @Suppress("DEPRECATION")
        activity.overridePendingTransition(fade_in, fade_out)
    }
}

fun highlightText(
    text: String,
    target: String,
    color: Color,
    linkTag: String = "",
    link: String = "",
    isUnderlined: Boolean = false
) = buildAnnotatedString {
    val startIndex = text.indexOf(target, ignoreCase = true)
    if (startIndex != -1) {
        append(text.substring(0, startIndex))
        if (linkTag.isNotEmpty() && link.isNotEmpty()) {
            pushStringAnnotation(tag = linkTag, annotation = link)
        }
        withStyle(
            style = SpanStyle(
                color = color,
                textDecoration = if (isUnderlined) Underline else null
            )
        ) {
            append(text.substring(startIndex, startIndex + target.length))
        }
        if (linkTag.isNotEmpty() && link.isNotEmpty()) pop()
        append(text.substring(startIndex + target.length))
    } else {
        append(text)
    }
}

fun decodeResizedBitmap(
    contentResolver: ContentResolver,
    uri: Uri,
    reqWidth: Int,
    reqHeight: Int
) = try {
    val options = BitmapFactory.Options().apply {
        inJustDecodeBounds = true
    }
    contentResolver.openInputStream(uri)?.use {
        decodeStream(it, null, options)
    }

    val [height: Int, width: Int] = options.outHeight to options.outWidth
    var inSampleSize = 1
    if (height > reqHeight || width > reqWidth) {
        val halfHeight: Int = height / 2
        val halfWidth: Int = width / 2
        while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
            inSampleSize *= 2
        }
    }

    options.inSampleSize = inSampleSize
    options.inJustDecodeBounds = false
    contentResolver.openInputStream(uri)?.use {
        decodeStream(it, null, options)
    }
} catch (e: Exception) {
    e.printStackTrace()
    null
}

fun Bitmap.addBackground(backgroundColor: Int): Bitmap {
    val result = createBitmap(width, height, config ?: ARGB_8888)
    val canvas = Canvas(result)
    canvas.drawColor(backgroundColor)
    canvas.drawBitmap(this, 0f, 0f, Paint())
    return result
}

fun Bitmap.addBackground(backgroundBitmap: Bitmap): Bitmap {
    val result = createBitmap(width, height, config ?: ARGB_8888)
    val canvas = Canvas(result)
    val scaledBackground = backgroundBitmap.scale(width, height)
    canvas.drawBitmap(scaledBackground, 0f, 0f, Paint())
    canvas.drawBitmap(this, 0f, 0f, Paint())
    return result
}

inline fun runSafely(block: () -> Unit) {
    try {
        block()
    } catch (_: Throwable) {
    }
}