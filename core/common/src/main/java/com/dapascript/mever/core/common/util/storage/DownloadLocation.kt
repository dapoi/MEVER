package com.dapascript.mever.core.common.util.storage

enum class DownloadBaseDirectory(
    val displayName: String,
    val documentRoot: String
) {
    DOWNLOADS(
        displayName = "Downloads",
        documentRoot = "primary:Download"
    ),
    DOCUMENTS(
        displayName = "Documents",
        documentRoot = "primary:Documents"
    );

    companion object {
        fun fromName(name: String?): DownloadBaseDirectory =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: DOWNLOADS
    }
}

data class DownloadLocation(
    val baseDirectory: DownloadBaseDirectory = DownloadBaseDirectory.DOWNLOADS,
    val subFolder: String = DEFAULT_SUBFOLDER
) {
    val sanitizedSubFolder: String
        get() = sanitizeSubFolderName(subFolder)

    val displayPath: String
        get() = "${baseDirectory.displayName}/$sanitizedSubFolder"

    val documentsUriId: String
        get() = "${baseDirectory.documentRoot}/$sanitizedSubFolder"

    val isDefault: Boolean
        get() = baseDirectory == DownloadBaseDirectory.DOWNLOADS &&
            sanitizedSubFolder == DEFAULT_SUBFOLDER

    companion object {
        const val DEFAULT_SUBFOLDER = "MEVER"
        private const val MAX_SUBFOLDER_LENGTH = 32
        private val INVALID_CHARS_REGEX = Regex("[\\\\/:*?\"<>|]")

        fun sanitizeSubFolderName(raw: String): String {
            val cleaned = raw
                .replace(INVALID_CHARS_REGEX, "")
                .replace("..", "")
                .trim()
                .trimStart('.')
                .take(MAX_SUBFOLDER_LENGTH)
                .trim()
            return cleaned.ifBlank { DEFAULT_SUBFOLDER }
        }
    }
}
