package com.example.model

import android.net.Uri

data class MediaMetadata(
    val uri: Uri,
    val filePath: String,
    val fileName: String,
    val fileSizeBytes: Long = 0L,
    val durationMs: Long = 0L,
    val width: Int = 0,
    val height: Int = 0,
    val videoCodec: String = "",
    val audioCodec: String = "",
    val bitrateKbps: Long = 0L,
    val fps: Float = 0f,
    val sampleRate: Int = 0,
    val channels: Int = 0,
    val isAudioOnly: Boolean = false,
    /** Folder of the original file in public storage, e.g. "Movies/FFmpegStudio". */
    val sourceRelativePath: String? = null
)

enum class JobStatus {
    PENDING,
    RUNNING,
    COMPLETED,
    FAILED,
    CANCELLED
}

data class JobItem(
    val id: String,
    val inputUri: Uri,
    val inputName: String,
    val inputPath: String,
    val outputPath: String,
    val outputName: String,
    val command: String,
    val status: JobStatus = JobStatus.PENDING,
    val progressPercent: Float = 0f,
    val currentFps: Float = 0f,
    val currentBitrate: Double = 0.0,
    val currentTimeMs: Long = 0L,
    val totalDurationMs: Long = 0L,
    val speed: Double = 0.0,
    val originalSizeBytes: Long = 0L,
    val outputSizeBytes: Long = 0L,
    val errorMessage: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val sessionId: Long? = null
)

data class TerminalLog(
    val id: Long = System.nanoTime(),
    val text: String,
    val level: LogLevel = LogLevel.INFO,
    val timestamp: Long = System.currentTimeMillis()
)

enum class LogLevel {
    DEBUG,
    INFO,
    WARNING,
    ERROR
}
