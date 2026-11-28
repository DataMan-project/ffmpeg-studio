package com.example.service

import com.example.ui.tr
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.model.MediaMetadata
import com.example.model.OutputFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.DecimalFormat
import java.util.Locale

object MediaUtils {

    /** Best-effort public folder of the picked file, used to write the result next to it. */
    private fun resolveSourceFolder(context: Context, uri: Uri): String? {
        try {
            if (uri.scheme == "file") {
                return uri.path?.let { File(it).parent }
            }
            val projection = arrayOf(
                MediaStore.MediaColumns.RELATIVE_PATH,
                MediaStore.MediaColumns.DATA
            )
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val rel = cursor.getColumnIndex(MediaStore.MediaColumns.RELATIVE_PATH)
                    if (rel >= 0) {
                        cursor.getString(rel)?.takeIf { it.isNotBlank() }?.let { return it.trimEnd('/') }
                    }
                    val data = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)
                    if (data >= 0) {
                        cursor.getString(data)?.let { path ->
                            val marker = "/storage/emulated/0/"
                            if (path.startsWith(marker)) {
                                val relPath = path.removePrefix(marker).substringBeforeLast("/", "")
                                if (relPath.isNotBlank()) return relPath
                            }
                        }
                    }
                }
            }
            if (uri.authority?.contains("externalstorage") == true) {
                val docId = DocumentsContract.getDocumentId(uri)
                val raw = docId.substringAfterLast(':', docId)
                val parent = Uri.decode(raw).substringBeforeLast("/", "")
                if (parent.isNotBlank()) return parent
            }
        } catch (_: Exception) {}
        return null
    }

    suspend fun getMediaMetadata(context: Context, uri: Uri): MediaMetadata = withContext(Dispatchers.IO) {
        var fileName = "media_input"
        var fileSize = 0L

        // Query content resolver for display name and size
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIndex != -1) fileName = cursor.getString(nameIndex) ?: fileName
                    if (sizeIndex != -1) fileSize = cursor.getLong(sizeIndex)
                }
            }
        } catch (_: Exception) {}

        // Copy uri to cache if needed to get real local file path for FFmpeg
        val localFile = copyUriToCache(context, uri, fileName)
        if (fileSize == 0L) {
            fileSize = localFile.length()
        }

        var durationMs = 0L
        var width = 0
        var height = 0
        var videoCodec = ""
        var audioCodec = ""
        var bitrate = 0L
        var fps = 0f
        var sampleRate = 0
        var channels = 0
        var isAudioOnly = false

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            durationMs = durationStr?.toLongOrNull() ?: 0L

            val widthStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
            val heightStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
            width = widthStr?.toIntOrNull() ?: 0
            height = heightStr?.toIntOrNull() ?: 0

            val bitrateStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)
            bitrate = (bitrateStr?.toLongOrNull() ?: 0L) / 1000L

            val hasVideo = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO)
            val hasAudio = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO)
            isAudioOnly = hasVideo == null && hasAudio != null

            videoCodec = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE) ?: ""
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val fpsStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_CAPTURE_FRAMERATE)
                fps = fpsStr?.toFloatOrNull() ?: 0f
            }
            if (fps <= 0f && !isAudioOnly && width > 0) {
                fps = 30f // reasonable fallback
            }
        } catch (_: Exception) {
            // fallback
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {}
        }

        MediaMetadata(
            uri = uri,
            filePath = localFile.absolutePath,
            fileName = fileName,
            fileSizeBytes = fileSize,
            durationMs = durationMs,
            width = width,
            height = height,
            videoCodec = videoCodec,
            audioCodec = audioCodec,
            bitrateKbps = bitrate,
            fps = fps,
            sampleRate = sampleRate,
            channels = channels,
            isAudioOnly = isAudioOnly,
            sourceRelativePath = resolveSourceFolder(context, uri)
        )
    }

    suspend fun copyUriToCache(context: Context, uri: Uri, originalName: String): File = withContext(Dispatchers.IO) {
        val cleanName = originalName.replace("[^a-zA-Z0-9._-]".toRegex(), "_")
        val cacheDir = File(context.cacheDir, "ffmpeg_inputs").apply { mkdirs() }
        val targetFile = File(cacheDir, cleanName)

        if (targetFile.exists() && targetFile.length() > 0) {
            return@withContext targetFile
        }

        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(targetFile).use { output ->
                input.copyTo(output)
            }
        }
        targetFile
    }

    fun getOutputDir(context: Context): File {
        val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_MOVIES), "FFmpegStudio")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    /** Human-readable name of a folder picked with ACTION_OPEN_DOCUMENT_TREE (SAF). */
    fun getTreeFolderName(context: Context, treeUri: Uri): String {
        try {
            context.contentResolver.query(
                treeUri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null, null, null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx)?.takeIf { it.isNotBlank() }?.let { return it }
                }
            }
            val docId = DocumentsContract.getTreeDocumentId(treeUri)
            return docId.substringAfterLast(':', docId).ifBlank { treeUri.lastPathSegment ?: docId }
        } catch (_: Exception) {}
        return treeUri.lastPathSegment ?: "FFmpegStudio"
    }

    /**
     * Write the finished file directly into a folder picked by the user via SAF.
     * Works on Android 10+ where arbitrary File writes to public folders are blocked.
     */
    fun writeToFolder(
        context: Context,
        treeUri: Uri,
        file: File,
        displayName: String,
        mimeType: String
    ): String? {
        return try {
            val docId = DocumentsContract.getTreeDocumentId(treeUri)
            val rootUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)

            // Replace a previous result with the same name instead of creating "file (1)".
            val toDelete = mutableListOf<Uri>()
            context.contentResolver.query(
                childrenUri,
                arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME
                ),
                null, null, null
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                while (cursor.moveToNext()) {
                    if (idIdx >= 0 && nameIdx >= 0 && cursor.getString(nameIdx) == displayName) {
                        toDelete.add(
                            DocumentsContract.buildDocumentUriUsingTree(
                                treeUri,
                                cursor.getString(idIdx)
                            )
                        )
                    }
                }
            }
            toDelete.forEach { runCatching { DocumentsContract.deleteDocument(context.contentResolver, it) } }

            val target = DocumentsContract.createDocument(
                context.contentResolver, rootUri, mimeType, displayName
            ) ?: return null
            context.contentResolver.openOutputStream(target)?.use { out ->
                file.inputStream().use { input -> input.copyTo(out) }
            } ?: return null
            target.toString()
        } catch (_: Exception) {
            null
        }
    }

    /**
     * FFmpeg writes into the app-private folder (Android/data/...), which is invisible
     * in Gallery and most file managers. Copy finished files into public Movies/Audio
     * via MediaStore so the user can actually see and open them.
     */
    fun publishToMediaStore(
        context: Context,
        file: File,
        container: OutputFormat,
        relativePath: String? = null,
        displayName: String? = null
    ): String? {
        if (!file.exists()) return null
        fun insertAt(path: String?): String? {
            return try {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, displayName ?: file.name)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeTypeFor(container))
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val defaultFolder = if (container.isAudioOnly) Environment.DIRECTORY_MUSIC else Environment.DIRECTORY_MOVIES
                        put(MediaStore.MediaColumns.RELATIVE_PATH, path?.trimEnd('/') ?: "$defaultFolder/FFmpegStudio")
                        put(MediaStore.MediaColumns.IS_PENDING, 1)
                    }
                }
                val collection = if (container.isAudioOnly) {
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                } else {
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                }
                val uri = context.contentResolver.insert(collection, values) ?: return null
                try {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        file.inputStream().use { input -> input.copyTo(out) }
                    } ?: return null
                } catch (_: Exception) {
                    context.contentResolver.delete(uri, null, null)
                    return null
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val done = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
                    context.contentResolver.update(uri, done, null, null)
                }
                uri.toString()
            } catch (_: Exception) {
                null
            }
        }

        // Prefer the original file's own folder (Termux-style "_output" next to input).
        // If the folder is not writable via MediaStore, fall back to Movies/Music/FFmpegStudio.
        return insertAt(relativePath) ?: if (relativePath != null) insertAt(null) else null
    }

    fun mimeTypeFor(container: OutputFormat): String = when (container) {
        OutputFormat.MP3 -> "audio/mpeg"
        OutputFormat.M4A -> "audio/mp4"
        OutputFormat.OGG -> "audio/ogg"
        OutputFormat.FLAC -> "audio/flac"
        OutputFormat.WAV -> "audio/wav"
        OutputFormat.GIF -> "image/gif"
        OutputFormat.WEBM -> "video/webm"
        OutputFormat.MKV -> "video/x-matroska"
        OutputFormat.AVI -> "video/x-msvideo"
        OutputFormat.TS -> "video/mp2t"
        OutputFormat.MOV -> "video/quicktime"
        else -> "video/mp4"
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
        val df = DecimalFormat("#,##0.#")
        val size = bytes / Math.pow(1024.0, digitGroups.toDouble())
        return "${df.format(size)} ${units[digitGroups.coerceIn(0, units.size - 1)]}"
    }

    fun formatDuration(ms: Long): String {
        if (ms <= 0) return "00:00"
        val totalSec = ms / 1000
        val hours = totalSec / 3600
        val minutes = (totalSec % 3600) / 60
        val seconds = totalSec % 60
        return if (hours > 0) {
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    fun formatSecondsToTimestamp(seconds: Double): String {
        val totalSec = seconds.toLong()
        val hours = totalSec / 3600
        val minutes = (totalSec % 3600) / 60
        val sec = totalSec % 60
        val fraction = ((seconds - totalSec) * 100).toInt()
        return String.format(Locale.US, "%02d:%02d:%02d.%02d", hours, minutes, sec, fraction)
    }

    fun shareFile(context: Context, filePath: String, mimeType: String? = null) {
        try {
            val file = File(filePath)
            if (!file.exists()) {
                Toast.makeText(context, tr("Файл не найден"), Toast.LENGTH_SHORT).show()
                return
            }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val type = mimeType ?: when (file.extension.lowercase()) {
                "mp3" -> "audio/mpeg"
                "m4a" -> "audio/mp4"
                "ogg" -> "audio/ogg"
                "flac" -> "audio/flac"
                "wav" -> "audio/wav"
                "gif" -> "image/gif"
                else -> "video/*"
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                this.type = type
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, tr("Поделиться файлом")))
        } catch (e: Exception) {
            Toast.makeText(context, tr("Ошибка при отправке: ${e.message}"), Toast.LENGTH_LONG).show()
        }
    }

    suspend fun exportToGallery(context: Context, filePath: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val file = File(filePath)
            if (!file.exists()) return@withContext false

            val isAudio = file.extension.lowercase() in listOf("mp3", "m4a", "flac", "ogg", "wav")
            val contentUri = if (isAudio) MediaStore.Audio.Media.EXTERNAL_CONTENT_URI else MediaStore.Video.Media.EXTERNAL_CONTENT_URI

            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, file.name)
                put(MediaStore.MediaColumns.MIME_TYPE, if (isAudio) "audio/${file.extension}" else "video/${file.extension}")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "${if (isAudio) Environment.DIRECTORY_MUSIC else Environment.DIRECTORY_MOVIES}/FFmpegStudio")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }

            val insertedUri = context.contentResolver.insert(contentUri, values) ?: return@withContext false

            context.contentResolver.openOutputStream(insertedUri)?.use { out ->
                file.inputStream().use { input ->
                    input.copyTo(out)
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                context.contentResolver.update(insertedUri, values, null, null)
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}
