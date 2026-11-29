package com.example.viewmodel

import com.example.ui.tr
import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.arthenica.ffmpegkit.ReturnCode
import com.arthenica.ffmpegkit.Session
import com.example.model.BuiltInPresets
import com.example.model.EncodeSettings
import com.example.model.JobItem
import com.example.model.JobStatus
import com.example.model.LogLevel
import com.example.model.MediaMetadata
import com.example.model.Preset
import com.example.model.PresetCategory
import com.example.model.TerminalLog
import com.example.model.VideoRateControl
import com.example.service.FFmpegManager
import com.example.service.MediaUtils
import com.example.ui.Localization
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import org.json.JSONObject

data class CommandAnalysis(val message: String, val hasProblem: Boolean)

enum class AppTab(val title: String, val icon: String) {
    ENCODER("Кодер", "Tune"),
    PRESETS("Пресеты", "AutoAwesome"),
    TERMINAL("Консоль", "Terminal"),
    QUEUE("История", "VideoLibrary")
}

class FFmpegViewModel(application: Application) : AndroidViewModel(application) {

    private val _activeTab = MutableStateFlow(AppTab.ENCODER)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _currentMedia = MutableStateFlow<MediaMetadata?>(null)
    val currentMedia: StateFlow<MediaMetadata?> = _currentMedia.asStateFlow()

    private val _encodeSettings = MutableStateFlow(EncodeSettings())
    val encodeSettings: StateFlow<EncodeSettings> = _encodeSettings.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _isEncoding = MutableStateFlow(false)
    val isEncoding: StateFlow<Boolean> = _isEncoding.asStateFlow()

    private val _currentJob = MutableStateFlow<JobItem?>(null)
    val currentJob: StateFlow<JobItem?> = _currentJob.asStateFlow()

    private val _jobHistory = MutableStateFlow<List<JobItem>>(emptyList())
    val jobHistory: StateFlow<List<JobItem>> = _jobHistory.asStateFlow()

    private val _terminalLogs = MutableStateFlow<List<TerminalLog>>(emptyList())
    val terminalLogs: StateFlow<List<TerminalLog>> = _terminalLogs.asStateFlow()

    private val _presets = MutableStateFlow<List<Preset>>(BuiltInPresets.presets)
    val presets: StateFlow<List<Preset>> = _presets.asStateFlow()

    private val _selectedPresetCategory = MutableStateFlow<PresetCategory?>(null)
    val selectedPresetCategory: StateFlow<PresetCategory?> = _selectedPresetCategory.asStateFlow()

    private val _terminalInput = MutableStateFlow("")
    val terminalInput: StateFlow<String> = _terminalInput.asStateFlow()

    private val _commandAnalysis = MutableStateFlow(
        CommandAnalysis(tr("Ошибок и противоречий не найдено"), false)
    )
    val commandAnalysis: StateFlow<CommandAnalysis> = _commandAnalysis.asStateFlow()

    private val _inspectedJob = MutableStateFlow<JobItem?>(null)
    val inspectedJob: StateFlow<JobItem?> = _inspectedJob.asStateFlow()

    private val _uiLanguage = MutableStateFlow("ru")
    val uiLanguage: StateFlow<String> = _uiLanguage.asStateFlow()

    private val _outputFolderUri = MutableStateFlow<String?>(null)
    val outputFolderUri: StateFlow<String?> = _outputFolderUri.asStateFlow()

    private var activeSession: Session? = null

    private val historyPrefs by lazy {
        getApplication<Application>().getSharedPreferences("ffmpeg_studio_history", Context.MODE_PRIVATE)
    }

    init {
        val savedLanguage = getApplication<Application>()
            .getSharedPreferences("ffmpeg_studio_settings", Context.MODE_PRIVATE)
            .getString("language", "ru") ?: "ru"
        if (savedLanguage in Localization.languages) {
            _uiLanguage.value = savedLanguage
            Localization.currentLanguage = savedLanguage
        }
        _outputFolderUri.value = getApplication<Application>()
            .getSharedPreferences("ffmpeg_studio_settings", Context.MODE_PRIVATE)
            .getString("output_folder_uri", null)
        _jobHistory.value = loadHistory()
        // Log welcome message in terminal
        addLog(tr("FFmpeg Studio v1.0 [Автономный медиа-кодер]"), LogLevel.INFO)
        addLog(tr("Поддерживаются форматы: MP4, MKV, WebM, MOV, AVI, TS, GIF, MP3, WAV, FLAC, M4A"), LogLevel.INFO)
        addLog(tr("Готов к кодированию и обработке медиа-файлов."), LogLevel.DEBUG)
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun cycleUiLanguage() {
        val order = Localization.languages
        val idx = order.indexOf(uiLanguage.value).coerceAtLeast(0)
        val next = order[(idx + 1) % order.size]
        _uiLanguage.value = next
        Localization.currentLanguage = next
        getApplication<Application>()
            .getSharedPreferences("ffmpeg_studio_settings", Context.MODE_PRIVATE)
            .edit().putString("language", next).apply()
        refreshAnalysis()
    }

    fun setUiLanguage(language: String) {
        if (language !in Localization.languages) return
        _uiLanguage.value = language
        Localization.currentLanguage = language
        getApplication<Application>()
            .getSharedPreferences("ffmpeg_studio_settings", Context.MODE_PRIVATE)
            .edit().putString("language", language).apply()
        refreshAnalysis()
    }

    /** SAF folder for results, persisted with a grant so it works after restarts. */
    fun setOutputFolder(uri: Uri) {
        try {
            getApplication<Application>().contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        } catch (_: Exception) {}
        _outputFolderUri.value = uri.toString()
        getApplication<Application>()
            .getSharedPreferences("ffmpeg_studio_settings", Context.MODE_PRIVATE)
            .edit().putString("output_folder_uri", uri.toString()).apply()
        addLog(
            tr("✓ Папка для вывода выбрана: ${MediaUtils.getTreeFolderName(getApplication(), uri)}"),
            LogLevel.INFO
        )
    }

    fun clearOutputFolder() {
        _outputFolderUri.value = null
        getApplication<Application>()
            .getSharedPreferences("ffmpeg_studio_settings", Context.MODE_PRIVATE)
            .edit().remove("output_folder_uri").apply()
        addLog(tr("Папка для вывода сброшена"), LogLevel.INFO)
    }

    fun updateSettings(transform: (EncodeSettings) -> EncodeSettings) {
        _encodeSettings.update(transform)
        refreshAnalysis()
    }

    fun setTerminalInput(input: String) {
        _terminalInput.value = input
    }

    fun selectPresetCategory(category: PresetCategory?) {
        _selectedPresetCategory.value = category
    }

    fun inspectJob(job: JobItem?) {
        _inspectedJob.value = job
    }

    fun selectMedia(uri: Uri) {
        viewModelScope.launch {
            _isAnalyzing.value = true
            addLog(tr("Анализ медиа-файла: $uri"), LogLevel.INFO)
            try {
                val metadata = MediaUtils.getMediaMetadata(getApplication(), uri)
                _currentMedia.value = metadata
                // Update trim duration max
                val durationSec = metadata.durationMs / 1000.0
                _encodeSettings.update {
                    it.copy(
                        trimStartSeconds = 0.0,
                        trimEndSeconds = if (durationSec > 0) durationSec else 0.0
                    )
                }
                addLog(tr("Медиа загружено: ${metadata.fileName} [${MediaUtils.formatDuration(metadata.durationMs)}, ${metadata.width}x${metadata.height}, ${MediaUtils.formatFileSize(metadata.fileSizeBytes)}]"), LogLevel.INFO)
            } catch (e: Exception) {
                addLog(tr("Ошибка загрузки медиа: ${e.message}"), LogLevel.ERROR)
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    fun generateSampleMedia() {
        viewModelScope.launch {
            _isAnalyzing.value = true
            val outDir = MediaUtils.getOutputDir(getApplication())
            val sampleFile = File(outDir, "sample_countdown_720p.mp4")
            addLog(tr("Генерация синтетического тестового видео..."), LogLevel.INFO)

            FFmpegManager.generateSyntheticTestVideo(
                outputPath = sampleFile.absolutePath,
                translate = { text -> tr(text) },
                onLog = { addLog(it.text, it.level) },
                onComplete = { success, err ->
                    _isAnalyzing.value = false
                    if (success) {
                        selectMedia(Uri.fromFile(sampleFile))
                    } else {
                        addLog(tr("Не удалось создать тестовое видео: $err"), LogLevel.ERROR)
                    }
                }
            )
        }
    }

    fun applyPreset(preset: Preset) {
        _encodeSettings.value = preset.settings
        addLog(tr("Применен пресет: '${preset.name}'"), LogLevel.INFO)
        _activeTab.value = AppTab.ENCODER
    }

    fun saveCustomPreset(name: String, description: String) {
        if (name.isBlank()) return
        val newPreset = Preset(
            id = "custom_${System.currentTimeMillis()}",
            name = name.trim(),
            description = if (description.isNotBlank()) description.trim() else tr("Пользовательский пресет"),
            category = PresetCategory.CUSTOM,
            iconName = "Bookmark",
            settings = _encodeSettings.value,
            isCustom = true
        )
        _presets.update { listOf(newPreset) + it }
        addLog(tr("Сохранен пользовательский пресет: '$name'"), LogLevel.INFO)
    }

    fun deleteCustomPreset(presetId: String) {
        _presets.update { it.filterNot { p -> p.id == presetId && p.isCustom } }
    }

    fun startEncoding() {
        val media = _currentMedia.value
        if (media == null) {
            Toast.makeText(getApplication(), tr("Выберите файл для кодирования или создайте тест"), Toast.LENGTH_SHORT).show()
            return
        }

        val settings = _encodeSettings.value
        val outDir = MediaUtils.getOutputDir(getApplication())
        // Termux-style: <source>_output.<ext>, published into the source file's folder.
        val baseName = media.fileName.substringBeforeLast(".").ifBlank { "media" }
        val outFileName = "${baseName}_output.${settings.container.extension}"
        val outputFile = File(outDir, outFileName)

        val command = FFmpegManager.buildFFmpegCommand(
            inputPath = media.filePath,
            outputPath = outputFile.absolutePath,
            settings = settings
        )

        // FFmpegKit reports processed OUTPUT time. With setpts/atempo the output is
        // longer (or shorter) than the source, so compare against the estimated
        // output duration instead of the source duration.
        val speedFactor = if (settings.speedMultiplier > 0f) settings.speedMultiplier else 1f
        val sourceDurationMs = if (settings.enableTrim && settings.trimEndSeconds > settings.trimStartSeconds) {
            ((settings.trimEndSeconds - settings.trimStartSeconds) * 1000).toLong()
        } else {
            media.durationMs
        }
        val estimatedDurationMs = (sourceDurationMs / speedFactor).toLong().coerceAtLeast(1L)

        val jobId = UUID.randomUUID().toString()
        val job = JobItem(
            id = jobId,
            inputUri = media.uri,
            inputName = media.fileName,
            inputPath = media.filePath,
            outputPath = outputFile.absolutePath,
            outputName = outFileName,
            command = command,
            status = JobStatus.RUNNING,
            originalSizeBytes = media.fileSizeBytes,
            totalDurationMs = estimatedDurationMs
        )

        _currentJob.value = job
        _isEncoding.value = true
        _activeTab.value = AppTab.TERMINAL

        addLog(tr("=== НАЧАЛО КОДИРОВАНИЯ ==="), LogLevel.INFO)
        if (settings.videoRateControl == VideoRateControl.CRF) {
            addLog(tr("CRF-режим: приложение автоматически выбрало кодек с поддержкой '-crf' (libx264 / libx265 / libvpx) вместо аппаратного MediaCodec."), LogLevel.INFO)
        }
        addLog(tr("Команда: ffmpeg $command"), LogLevel.DEBUG)
        addLog(tr("Ожидаемая длительность вывода: ${MediaUtils.formatDuration(estimatedDurationMs)} (скорость ${String.format(Locale.US, "%.3f", speedFactor)}×)"), LogLevel.INFO)

        val session = FFmpegManager.executeAsync(
            command = command,
            onLog = { log -> addLog(log.text, log.level) },
            onStatistics = { stats ->
                val timeMs = stats.time.toLong()
                val progress = (timeMs.toFloat() / estimatedDurationMs.toFloat()).coerceIn(0f, 1f)

                _currentJob.update { current ->
                    current?.copy(
                        progressPercent = progress,
                        currentFps = stats.videoFps,
                        currentBitrate = stats.bitrate,
                        currentTimeMs = timeMs,
                        speed = stats.speed
                    )
                }
            },
            onComplete = { sessionResult ->
                val returnCode = sessionResult.returnCode
                val isSuccess = ReturnCode.isSuccess(returnCode)
                val isCancel = ReturnCode.isCancel(returnCode)

                val finalOutputSize = if (outputFile.exists()) outputFile.length() else 0L

                val updatedJob = _currentJob.value?.copy(
                    status = when {
                        isSuccess -> JobStatus.COMPLETED
                        isCancel -> JobStatus.CANCELLED
                        else -> JobStatus.FAILED
                    },
                    progressPercent = if (isSuccess) 1f else _currentJob.value?.progressPercent ?: 0f,
                    outputSizeBytes = finalOutputSize,
                    errorMessage = if (!isSuccess && !isCancel) tr("Код ошибки: $returnCode") else null,
                    sessionId = sessionResult.sessionId
                )

                if (updatedJob != null) {
                    _currentJob.value = updatedJob
                    _jobHistory.update { listOf(updatedJob) + it }
                    persistHistory()
                }

                _isEncoding.value = false
                activeSession = null

                if (isSuccess) {
                    addLog(tr("✓ Кодирование завершено успешно! Сохранено: $outFileName (${MediaUtils.formatFileSize(finalOutputSize)})"), LogLevel.INFO)
                    // Make the result visible in Gallery / Files instead of hiding it
                    // inside Android/data where most file managers cannot reach it.
                    viewModelScope.launch(Dispatchers.IO) {
                        val chosenFolder = _outputFolderUri.value?.let { raw ->
                            runCatching { Uri.parse(raw) }.getOrNull()
                        }
                        val publicUri = if (chosenFolder != null) {
                            MediaUtils.writeToFolder(
                                context = getApplication(),
                                treeUri = chosenFolder,
                                file = outputFile,
                                displayName = outFileName,
                                mimeType = MediaUtils.mimeTypeFor(settings.container)
                            )
                        } else {
                            MediaUtils.publishToMediaStore(
                                context = getApplication(),
                                file = outputFile,
                                container = settings.container,
                                relativePath = media.sourceRelativePath,
                                displayName = outFileName
                            )
                        }
                        addLog(
                            if (publicUri != null && chosenFolder != null) {
                                val folder = MediaUtils.getTreeFolderName(getApplication(), chosenFolder)
                                tr("✓ Файл сохранён в папку: $folder/$outFileName")
                            } else if (publicUri != null) {
                                val where = media.sourceRelativePath ?: "${if (settings.container.isAudioOnly) "Music" else "Movies"}/FFmpegStudio"
                                tr("✓ Файл сохранён рядом с исходником: $where/$outFileName")
                            } else {
                                tr("✓ Файл остался в Android/data/com.ffmpeg.studio/files/Movies/FFmpegStudio/$outFileName (скрыт от галереи)")
                            },
                            LogLevel.INFO
                        )
                    }
                } else if (isCancel) {
                    addLog(tr("⏹ Процесс кодирования отменен пользователем."), LogLevel.WARNING)
                } else {
                    addLog(tr("✗ Ошибка кодирования. Код возврата: $returnCode"), LogLevel.ERROR)
                }
            }
        )

        activeSession = session
        _currentJob.update { it?.copy(sessionId = session.sessionId) }
    }

    fun executeRawTerminalCommand(rawCommand: String) {
        if (rawCommand.isBlank()) return
        var cleanCommand = rawCommand.trim()
        if (cleanCommand.startsWith("ffmpeg ")) {
            cleanCommand = cleanCommand.substring("ffmpeg ".length).trim()
        }

        val jobId = UUID.randomUUID().toString()
        val job = JobItem(
            id = jobId,
            inputUri = Uri.EMPTY,
            inputName = tr("Консольная команда"),
            inputPath = "",
            outputPath = "",
            outputName = "Console Output",
            command = cleanCommand,
            status = JobStatus.RUNNING
        )

        _currentJob.value = job
        _isEncoding.value = true

        addLog(tr("=== ВЫПОЛНЕНИЕ КОМАНДЫ ИЗ КОНСОЛИ ==="), LogLevel.INFO)
        addLog("ffmpeg $cleanCommand", LogLevel.DEBUG)

        val session = FFmpegManager.executeAsync(
            command = cleanCommand,
            onLog = { log -> addLog(log.text, log.level) },
            onStatistics = { stats ->
                _currentJob.update { current ->
                    current?.copy(
                        currentFps = stats.videoFps,
                        currentBitrate = stats.bitrate,
                        currentTimeMs = stats.time.toLong(),
                        speed = stats.speed
                    )
                }
            },
            onComplete = { sessionResult ->
                val returnCode = sessionResult.returnCode
                val isSuccess = ReturnCode.isSuccess(returnCode)
                val isCancel = ReturnCode.isCancel(returnCode)

                _currentJob.update { current ->
                    current?.copy(
                        status = when {
                            isSuccess -> JobStatus.COMPLETED
                            isCancel -> JobStatus.CANCELLED
                            else -> JobStatus.FAILED
                        },
                        sessionId = sessionResult.sessionId
                    )
                }

                _isEncoding.value = false
                activeSession = null

                if (isSuccess) {
                    addLog(tr("✓ Команда выполнена успешно!"), LogLevel.INFO)
                } else if (isCancel) {
                    addLog(tr("⏹ Команда отменена."), LogLevel.WARNING)
                } else {
                    addLog(tr("✗ Завершено с ошибкой (код $returnCode)."), LogLevel.ERROR)
                }
            }
        )

        activeSession = session
    }

    fun cancelActiveJob() {
        activeSession?.let {
            addLog(tr("Отправка сигнала остановки процесса (Session: ${it.sessionId})..."), LogLevel.WARNING)
            FFmpegManager.cancel(it.sessionId)
        } ?: run {
            FFmpegManager.cancelAll()
        }
        _isEncoding.value = false
    }

    fun clearLogs() {
        _terminalLogs.value = emptyList()
    }

    fun refreshAnalysis() {
        val hint = analyzeCurrentCommand()
        _commandAnalysis.value = if (hint == null) {
            CommandAnalysis(tr("Ошибок и противоречий не найдено"), false)
        } else {
            CommandAnalysis(hint, true)
        }
    }

    fun analyzeCurrentCommand(): String? {
        val cmd = _currentJob.value?.command.orEmpty()
        val settings = _encodeSettings.value
        // Only inspect the current encoding run so an old error does not stick forever.
        val allLogs = _terminalLogs.value
        val runStart = allLogs.indexOfLast { it.text.contains(tr("НАЧАЛО КОДИРОВАНИЯ")) }.coerceAtLeast(0)
        val recentLog = allLogs.drop(runStart).takeLast(120).joinToString("\n") { it.text }
        val problems = mutableListOf<String>()

        // 1. Runtime errors from FFmpeg log — the most valuable hints.
        val missingFilter = Regex("No such filter: '([^']+)'").find(recentLog)?.groupValues?.get(1)
        if (missingFilter != null) {
            if (settings.hardwareAcceleration || cmd.contains("mediacodec")) {
                problems.add(tr("Ошибка из лога: фильтр '$missingFilter' недоступен при аппаратном ускорении MediaCodec. Решение: в настройках кодирования выключите «Аппаратное ускорение» и выберите кодек H.264 (libx264) — фильтр применится; либо сбросьте «Контраст»/«Насыщенность»/«Яркость» к значениям по умолчанию, чтобы убрать 'eq' из команды."))
            } else {
                problems.add(tr("Ошибка из лога: фильтр '$missingFilter' отсутствует в этом сборке FFmpeg. Решение: отключите соответствующий эффект в настройках кодирования (цветокоррекция, шумоподавление, резкость, виньетка)."))
            }
        }
        if (Regex("Cannot find a valid font|Error initializing filters.*font").containsMatchIn(recentLog)) {
            problems.add(tr("Ошибка из лога: фильтр 'drawtext' не нашёл шрифт. Решение: в разделе фильтров выберите «Шрифт водяного знака» (например, Noto Sans CJK) или очистите поле «Текстовый водяной знак (drawtext)», чтобы убрать 'drawtext' из команды."))
        }
        if (Regex("Unrecognized option '-?crf'").containsMatchIn(recentLog)) {
            problems.add(tr("Ошибка из лога: этот сборщик FFmpeg не понимает '-crf'. Решение: в настройках переключите режим на «Битрейт (ABR / CBR)» — команда пересоберётся без '-crf'."))
        }
        val otherOption = Regex("Unrecognized option '([^']+)'").find(recentLog)?.groupValues?.get(1)
        if (otherOption != null && otherOption != "crf" && otherOption != "-crf") {
            problems.add(tr("Ошибка из лога: неизвестная опция '$otherOption'. Решение: удалите её из поля «Дополнительные флаги» в настройках кодирования."))
        }
        if (problems.isEmpty() && Regex("Conversion failed|Error while processing|Error reinitializing filters").containsMatchIn(recentLog)) {
            problems.add(tr("Ошибка из лога: FFmpeg завершил кодирование с ошибкой. Проверьте строку выше в журнале — обычно причина в неподдерживаемом фильтре или кодеке; попробуйте отключить аппаратное ускорение и эффекты."))
        }

        // 2. Contradictions in the generated command / current settings.
        val hasCrf = Regex("-crf\\s+\\d+").containsMatchIn(cmd)
        val hasBv = Regex("-b:v\\s+\\d+k").containsMatchIn(cmd)
        val hasMaxrate = Regex("-maxrate\\s+\\d+k").containsMatchIn(cmd)
        val hasBufsize = Regex("-bufsize\\s+\\d+k").containsMatchIn(cmd)

        if (hasCrf && (hasBv || hasMaxrate || hasBufsize)) {
            problems.add(tr("Конфликт: '-crf' и '-b:v/-maxrate/-bufsize' вместе. Чтобы убрать '-crf': переключите режим кодирования на «Битрейт (ABR / CBR)» — команда пересоберётся без '-crf'."))
        }
        if (hasCrf) {
            val crfVal = Regex("-crf\\s+(\\d+)").find(cmd)?.groupValues?.get(1)?.toIntOrNull()
            if (crfVal != null && crfVal !in 0..51) {
                problems.add(tr("Значение CRF ($crfVal) вне допустимого диапазона 0..51."))
            }
            if (crfVal == 0) {
                problems.add(tr("CRF=0 означает lossless; для фиксированного битрейта переключите режим на «Битрейт (ABR / CBR)»."))
            }
        }
        val vCodec = Regex("-c:v\\s+(\\S+)").find(cmd)?.groupValues?.get(1)
        if (hasCrf && vCodec != null && (vCodec.contains("gif") || vCodec.contains("mpeg4") || vCodec.contains("mediacodec"))) {
            problems.add(tr("Кодек '$vCodec' не поддерживает '-crf'. Решение: переключите режим на «Битрейт (ABR / CBR)» — команда пересоберётся с '-b:v'."))
        }

        return problems.firstOrNull()
    }

    // History used to live only in memory, so it disappeared after every app restart.
    private fun loadHistory(): List<JobItem> = try {
        historyPrefs.getStringSet("jobs", emptySet())?.mapNotNull { json ->
            try {
                val o = JSONObject(json)
                JobItem(
                    id = o.getString("id"),
                    inputUri = Uri.parse(o.optString("inputUri", "")),
                    inputName = o.optString("inputName", ""),
                    inputPath = o.optString("inputPath", ""),
                    outputPath = o.optString("outputPath", ""),
                    outputName = o.optString("outputName", ""),
                    command = o.optString("command", ""),
                    status = runCatching { JobStatus.valueOf(o.optString("status", "COMPLETED")) }
                        .getOrDefault(JobStatus.COMPLETED),
                    progressPercent = o.optDouble("progressPercent", 1.0).toFloat(),
                    currentFps = o.optDouble("currentFps", 0.0).toFloat(),
                    currentBitrate = o.optDouble("currentBitrate", 0.0),
                    currentTimeMs = o.optLong("currentTimeMs", 0L),
                    totalDurationMs = o.optLong("totalDurationMs", 0L),
                    speed = o.optDouble("speed", 0.0),
                    originalSizeBytes = o.optLong("originalSizeBytes", 0L),
                    outputSizeBytes = o.optLong("outputSizeBytes", 0L),
                    errorMessage = o.optString("errorMessage", "").ifBlank { null },
                    timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                    sessionId = o.optLong("sessionId", -1L).let { if (it >= 0) it else null }
                )
            } catch (_: Exception) {
                null
            }
        }?.sortedByDescending { it.timestamp } ?: emptyList()
    } catch (_: Exception) {
        emptyList()
    }

    private fun persistHistory() {
        try {
            val saved = _jobHistory.value
                .filter { it.status != JobStatus.RUNNING && it.status != JobStatus.PENDING }
                .take(50)
                .map { job ->
                    JSONObject().apply {
                        put("id", job.id)
                        put("inputUri", job.inputUri.toString())
                        put("inputName", job.inputName)
                        put("inputPath", job.inputPath)
                        put("outputPath", job.outputPath)
                        put("outputName", job.outputName)
                        put("command", job.command)
                        put("status", job.status.name)
                        put("progressPercent", job.progressPercent.toDouble())
                        put("currentFps", job.currentFps.toDouble())
                        put("currentBitrate", job.currentBitrate)
                        put("currentTimeMs", job.currentTimeMs)
                        put("totalDurationMs", job.totalDurationMs)
                        put("speed", job.speed)
                        put("originalSizeBytes", job.originalSizeBytes)
                        put("outputSizeBytes", job.outputSizeBytes)
                        put("errorMessage", job.errorMessage ?: "")
                        put("timestamp", job.timestamp)
                        put("sessionId", job.sessionId ?: -1L)
                    }.toString()
                }.toSet()
            historyPrefs.edit().putStringSet("jobs", saved).apply()
        } catch (_: Exception) {}
    }

    fun deleteJob(job: JobItem) {
        try {
            val file = File(job.outputPath)
            if (file.exists()) file.delete()
        } catch (_: Exception) {}
        _jobHistory.update { it.filterNot { item -> item.id == job.id } }
        persistHistory()
    }

    fun addLog(text: String, level: LogLevel) {
        val log = TerminalLog(text = text, level = level)
        _terminalLogs.update { current ->
            if (current.size > 500) {
                current.drop(100) + log
            } else {
                current + log
            }
        }
        refreshAnalysis()
    }
}
