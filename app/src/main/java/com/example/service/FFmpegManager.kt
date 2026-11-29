package com.example.service

import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFprobeKit
import com.arthenica.ffmpegkit.LogCallback
import com.arthenica.ffmpegkit.ReturnCode
import com.arthenica.ffmpegkit.Session
import com.arthenica.ffmpegkit.Statistics
import com.arthenica.ffmpegkit.StatisticsCallback
import com.example.model.AudioCodec
import com.example.model.AudioChannels
import com.example.model.AudioSampleRate
import com.example.model.EncodeSettings
import com.example.model.FrameRate
import com.example.model.LogLevel
import com.example.model.OutputFormat
import com.example.model.PixelFormat
import com.example.model.ScaleMode
import com.example.model.TerminalLog
import com.example.model.VideoCodec
import com.example.model.VideoRateControl
import com.example.model.VideoResolution
import com.example.model.VideoRotation
import com.example.model.WatermarkFont
import com.example.model.WatermarkPosition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

object FFmpegManager {

    // drawtext cannot resolve "Sans" on Android (no fontconfig for the app process).
    // Use the font selected by the user, with a system fallback if it is unavailable.
    private fun resolveFontFile(font: WatermarkFont): String? {
        val candidates = mutableListOf<String>()
        font.fileName?.let { candidates.add("/system/fonts/$it") }
        candidates.addAll(
            listOf(
                "/system/fonts/Roboto-Regular.ttf",
                "/system/fonts/DroidSans.ttf",
                "/system/fonts/NotoSansCJK-Regular.ttc",
                "/system/fonts/MiSansVF.ttf"
            )
        )
        return candidates.firstOrNull { File(it).exists() }
    }

    /**
     * drawtext uses FreeType without per-glyph fallback, so a Latin-only font renders
     * Cyrillic/CJK as empty boxes. Pick a font that actually contains the watermark glyphs.
     */
    private fun resolveWatermarkFont(font: WatermarkFont, text: String): String? {
        val needsCjk = text.any { c ->
            c.code in 0x3000..0x303F || c.code in 0x3400..0x4DBF ||
                c.code in 0x4E00..0x9FFF || c.code in 0xF900..0xFAFF ||
                c.code in 0xFF00..0xFFEF || c.code in 0x1F300..0x1FAFF
        }
        val needsCyrillic = text.any { it.code in 0x0400..0x052F }
        val needsArabic = text.any { c ->
            c.code in 0x0600..0x06FF || c.code in 0x0750..0x077F || c.code in 0x08A0..0x08FF
        }
        val latinOnly = font == WatermarkFont.DANCING_SCRIPT || font == WatermarkFont.COMING_SOON
        val selected = when {
            needsCjk || needsArabic || (needsCyrillic && latinOnly) -> WatermarkFont.NOTO_SANS_CJK
            font == WatermarkFont.AUTO -> WatermarkFont.ROBOTO
            else -> font
        }
        return resolveFontFile(selected)
    }

    private fun compatibleAudioCodec(requested: AudioCodec, container: OutputFormat): AudioCodec {
        if (requested == AudioCodec.NONE) return AudioCodec.NONE
        return when (container) {
            OutputFormat.MP3 -> AudioCodec.MP3
            OutputFormat.WAV -> AudioCodec.WAV
            OutputFormat.FLAC -> AudioCodec.FLAC
            OutputFormat.M4A -> AudioCodec.AAC
            OutputFormat.WEBM, OutputFormat.OGG -> AudioCodec.OPUS
            OutputFormat.AVI -> if (requested == AudioCodec.AAC || requested == AudioCodec.OPUS || requested == AudioCodec.FLAC) {
                AudioCodec.MP3
            } else {
                requested
            }
            else -> requested
        }
    }

    private fun hasVideoFilters(settings: EncodeSettings): Boolean =
        settings.videoResolution != VideoResolution.ORIGINAL ||
        settings.rotation != VideoRotation.NONE ||
        settings.flipHorizontal || settings.flipVertical ||
        settings.speedMultiplier != 1.0f ||
        settings.contrast != 1.0f || settings.brightness != 0.0f || settings.saturation != 1.0f ||
        settings.enableDenoise || settings.enableSharpen || settings.enableGrayscale ||
        settings.enableVignette || settings.enableReverse || settings.watermarkText.isNotBlank()

    fun buildFFmpegCommand(
        inputPath: String,
        outputPath: String,
        settings: EncodeSettings
    ): String {
        val cmd = StringBuilder()
        // In CRF mode we encode with libx264/libx265/libvpx; use software decoding too,
        // otherwise MediaCodec's surface path breaks video filters (eq, drawtext, etc.).
        val wantCrf = settings.videoRateControl == VideoRateControl.CRF

        // Fast seek (-ss before -i) by default; frame-exact output seek (-ss after -i) on demand
        if (settings.enableTrim && settings.trimStartSeconds > 0 && !settings.accurateSeek) {
            cmd.append("-ss ").append(String.format(Locale.US, "%.3f", settings.trimStartSeconds)).append(" ")
        }

        // Hardware acceleration input flag
        if (settings.hardwareAcceleration && !wantCrf && !hasVideoFilters(settings)) {
            cmd.append("-hwaccel mediacodec ")
        }

        // Input file
        cmd.append("-i \"").append(inputPath).append("\" ")

        // Accurate (slow, frame-exact) seek goes after -i
        if (settings.enableTrim && settings.trimStartSeconds > 0 && settings.accurateSeek) {
            cmd.append("-ss ").append(String.format(Locale.US, "%.3f", settings.trimStartSeconds)).append(" ")
        }

        // Trim duration or end time
        if (settings.enableTrim && settings.trimEndSeconds > settings.trimStartSeconds) {
            val duration = settings.trimEndSeconds - settings.trimStartSeconds
            cmd.append("-t ").append(String.format(Locale.US, "%.3f", duration)).append(" ")
        }

        val isAudioOnlyFormat = settings.container.isAudioOnly

        if (isAudioOnlyFormat) {
            // No video for audio-only containers
            cmd.append("-vn ")

            // Audio codec (forced to one the container can hold; copy cannot apply filters)
            val rawAudioCodec = compatibleAudioCodec(settings.audioCodec, settings.container)
            val needsAudioFilters = settings.audioVolumePercent != 100 || settings.enableLoudnorm ||
                settings.enableReverse || settings.speedMultiplier != 1.0f
            val audioCodec = if (rawAudioCodec == AudioCodec.COPY && needsAudioFilters) AudioCodec.AAC else rawAudioCodec
            when (audioCodec) {
                AudioCodec.COPY -> cmd.append("-c:a copy ")
                AudioCodec.AAC -> cmd.append("-c:a aac -b:a ").append(settings.audioBitrateKbps).append("k ")
                AudioCodec.MP3 -> cmd.append("-c:a libmp3lame -b:a ").append(settings.audioBitrateKbps).append("k ")
                AudioCodec.OPUS -> cmd.append("-c:a libopus -b:a ").append(settings.audioBitrateKbps).append("k ")
                AudioCodec.FLAC -> cmd.append("-c:a flac ")
                AudioCodec.AC3 -> cmd.append("-c:a ac3 -b:a ").append(settings.audioBitrateKbps).append("k ")
                AudioCodec.WAV -> cmd.append("-c:a pcm_s16le ")
                AudioCodec.NONE -> cmd.append("-an ")
            }

            // Channels
            if (settings.audioChannels != AudioChannels.KEEP) {
                cmd.append("-ac ").append(settings.audioChannels.channelCount).append(" ")
            }

            // Sample rate
            if (settings.audioSampleRate != AudioSampleRate.KEEP) {
                cmd.append("-ar ").append(settings.audioSampleRate.sampleRateHz).append(" ")
            }

            // Audio filters
            val afList = mutableListOf<String>()
            if (settings.audioVolumePercent != 100) {
                val volRatio = settings.audioVolumePercent / 100.0
                afList.add("volume=${String.format(Locale.US, "%.2f", volRatio)}")
            }
            if (settings.enableLoudnorm) {
                afList.add("loudnorm=I=-24:TP=-2:LRA=7")
            }
            if (settings.enableReverse) {
                afList.add("areverse")
            }
            if (afList.isNotEmpty()) {
                cmd.append("-af \"").append(afList.joinToString(",")).append("\" ")
            }

        } else if (settings.container == OutputFormat.GIF && settings.optimizeGifPalette) {
            // High Quality GIF palettegen & paletteuse filtergraph
            val vf = StringBuilder()
            val targetFps = when (settings.frameRate) {
                FrameRate.KEEP -> 25
                FrameRate.CUSTOM -> settings.customFps.toInt().coerceIn(1, 60)
                else -> settings.frameRate.fpsValue.toInt()
            }
            vf.append("fps=").append(targetFps)

            val (targetW, targetH) = getTargetDimensions(settings)
            if (targetW > 0 && targetH > 0) {
                vf.append(",scale=").append(targetW).append(":").append(targetH).append(":flags=lanczos")
            }
            vf.append(",split[s0][s1];[s0]palettegen[p];[s1][p]paletteuse=dither=bayer:bayer_scale=3")
            cmd.append("-vf \"").append(vf.toString()).append("\" -an ")

        } else {
            // Standard Video & Audio Encoding

            // Video Filters (-vf)
            val vfList = mutableListOf<String>()

            // Resolution & Scaling
            val (targetW, targetH) = getTargetDimensions(settings)
            if (targetW > 0 && targetH > 0) {
                when (settings.scaleMode) {
                    ScaleMode.FIT -> {
                        // Scale to fit within target dimensions, then pad with black
                        vfList.add("scale=$targetW:$targetH:force_original_aspect_ratio=decrease,pad=$targetW:$targetH:(ow-iw)/2:(oh-ih)/2")
                    }
                    ScaleMode.CROP -> {
                        // Scale to cover target dimensions, then crop
                        vfList.add("scale=$targetW:$targetH:force_original_aspect_ratio=increase,crop=$targetW:$targetH")
                    }
                    ScaleMode.STRETCH -> {
                        vfList.add("scale=$targetW:$targetH")
                    }
                }
            }

            // Rotation
            when (settings.rotation) {
                VideoRotation.CW_90 -> vfList.add("transpose=1")
                VideoRotation.CW_180 -> vfList.add("transpose=1,transpose=1")
                VideoRotation.CW_270 -> vfList.add("transpose=2")
                VideoRotation.NONE -> {}
            }

            // Flips
            if (settings.flipHorizontal) vfList.add("hflip")
            if (settings.flipVertical) vfList.add("vflip")

            // Speed multiplier
            if (settings.speedMultiplier != 1.0f && settings.speedMultiplier > 0f) {
                val ptsFactor = 1.0f / settings.speedMultiplier
                vfList.add("setpts=${String.format(Locale.US, "%.4f", ptsFactor)}*PTS")
            }

            // Color grading
            if (settings.contrast != 1.0f || settings.brightness != 0.0f || settings.saturation != 1.0f) {
                vfList.add("eq=contrast=${settings.contrast}:brightness=${settings.brightness}:saturation=${settings.saturation}")
            }

            // Denoise
            if (settings.enableDenoise) {
                vfList.add("hqdn3d=3:2:4:3")
            }

            // Sharpen
            if (settings.enableSharpen) {
                vfList.add("unsharp=5:5:1.0:5:5:0.0")
            }

            // Grayscale
            if (settings.enableGrayscale) {
                vfList.add("format=gray")
            }

            // Vignette
            if (settings.enableVignette) {
                vfList.add("vignette=PI/4")
            }

            // Reverse
            if (settings.enableReverse) {
                vfList.add("reverse")
            }

            // Text watermark
            if (settings.watermarkText.isNotBlank()) {
                val cleanText = settings.watermarkText.replace("'", "").replace(":", "")
                val pos = settings.watermarkPosition
                val font = resolveWatermarkFont(settings.watermarkFont, cleanText)?.let { "fontfile=${it.replace(":", "\\:")}:" } ?: ""
                vfList.add("drawtext=${font}text='$cleanText':x=${pos.xExpr}:y=${pos.yExpr}:fontsize=24:fontcolor=white@0.85:box=1:boxcolor=black@0.45:boxborderw=6")
            }

            // Video Codec & Options
            val isVideoCopy = settings.videoCodec == VideoCodec.COPY || settings.videoRateControl == VideoRateControl.COPY
            if (isVideoCopy && vfList.isEmpty()) {
                cmd.append("-c:v copy ")
            } else {
                // CRF mode must always use an encoder that actually supports -crf.
                // The bundled FFmpeg (full-gpl) includes libx264 / libx265 / libvpx,
                // so we silently upgrade the codec instead of replacing CRF with bitrate.
                val requestedCodec = when (settings.videoCodec) {
                    VideoCodec.COPY -> "libx264"
                    VideoCodec.H264 -> if (wantCrf) "libx264" else if (settings.hardwareAcceleration) "h264_mediacodec" else "libx264"
                    VideoCodec.H264_MEDIACODEC -> if (wantCrf) "libx264" else "h264_mediacodec"
                    VideoCodec.H265 -> if (wantCrf) "libx265" else if (settings.hardwareAcceleration) "hevc_mediacodec" else "libx265"
                    VideoCodec.HEVC_MEDIACODEC -> if (wantCrf) "libx265" else "hevc_mediacodec"
                    VideoCodec.VP9 -> "libvpx-vp9"
                    VideoCodec.MPEG4 -> if (wantCrf) "libx264" else "mpeg4"
                    VideoCodec.GIF -> "gif"
                }
                // Keep the codec compatible with the selected container.
                val vCodec = when (settings.container) {
                    OutputFormat.WEBM -> if (requestedCodec.startsWith("libvpx")) requestedCodec else "libvpx-vp9"
                    OutputFormat.GIF -> "gif"
                    OutputFormat.MKV -> requestedCodec
                    OutputFormat.MP4, OutputFormat.MOV, OutputFormat.TS -> {
                        if (requestedCodec == "libvpx-vp9" || requestedCodec == "gif") "libx264" else requestedCodec
                    }
                    // AVI cannot reliably carry HEVC/VP9/GIF streams
                    OutputFormat.AVI -> if (
                        requestedCodec == "libvpx-vp9" || requestedCodec == "gif" || requestedCodec == "libx265"
                    ) "libx264" else requestedCodec
                    else -> requestedCodec
                }
                cmd.append("-c:v ").append(vCodec).append(" ")

                // GIF encoder accepts neither -crf nor bitrate/preset/pix_fmt options
                val isGifEncoder = vCodec == "gif"
                // Rate Control
                when (if (isGifEncoder) VideoRateControl.COPY else settings.videoRateControl) {
                    VideoRateControl.CRF -> {
                        cmd.append("-crf ").append(settings.crfValue).append(" ")
                    }
                    VideoRateControl.BITRATE -> {
                        // Fixed bitrate (CBR): -b:v + -maxrate/-bufsize forces CBR; -b:v alone is VBR/ABR
                        cmd.append("-b:v ").append(settings.videoBitrateKbps).append("k ")
                        cmd.append("-maxrate ").append(settings.videoBitrateKbps).append("k ")
                        cmd.append("-bufsize ").append(settings.videoBitrateKbps).append("k ")
                    }
                    VideoRateControl.COPY -> {}
                }

                // Preset (x264/x265)
                if (!isGifEncoder && (vCodec.contains("libx264") || vCodec.contains("libx265"))) {
                    cmd.append("-preset ").append(settings.videoPreset.ffmpegValue).append(" ")
                }

                // Pixel format (10-bit only for x265/VP9; MediaCodec needs 8-bit; GIF manages its own)
                val pixelFormat = when {
                    isGifEncoder -> PixelFormat.KEEP
                    settings.pixelFormat == PixelFormat.YUV420P10LE &&
                        vCodec != "libx265" && vCodec != "libvpx-vp9" -> PixelFormat.YUV420P
                    vCodec.contains("mediacodec") && settings.pixelFormat != PixelFormat.YUV420P -> PixelFormat.YUV420P
                    else -> settings.pixelFormat
                }
                if (pixelFormat != PixelFormat.KEEP && pixelFormat.ffmpegValue.isNotEmpty()) {
                    cmd.append("-pix_fmt ").append(pixelFormat.ffmpegValue).append(" ")
                }

                // Framerate
                if (settings.frameRate != FrameRate.KEEP) {
                    val fps = if (settings.frameRate == FrameRate.CUSTOM) settings.customFps else settings.frameRate.fpsValue
                    if (fps > 0) cmd.append("-r ").append(String.format(Locale.US, "%.2f", fps)).append(" ")
                }

                // Apply Video Filters if any
                if (vfList.isNotEmpty()) {
                    cmd.append("-vf \"").append(vfList.joinToString(",")).append("\" ")
                }
            }

            // Audio Configuration (GIF palette graph already disables audio with -an)
            val audioCodec = if (settings.container == OutputFormat.GIF && settings.optimizeGifPalette) {
                AudioCodec.NONE
            } else {
                val rawAudioCodec = compatibleAudioCodec(settings.audioCodec, settings.container)
                val needsAudioFilters = settings.audioVolumePercent != 100 || settings.enableLoudnorm ||
                    settings.enableReverse || settings.speedMultiplier != 1.0f
                if (rawAudioCodec == AudioCodec.COPY && needsAudioFilters) AudioCodec.AAC else rawAudioCodec
            }
            when (audioCodec) {
                AudioCodec.NONE -> cmd.append("-an ")
                AudioCodec.COPY -> cmd.append("-c:a copy ")
                else -> {
                    val aCodec = when (audioCodec) {
                        AudioCodec.AAC -> "aac"
                        AudioCodec.MP3 -> "libmp3lame"
                        AudioCodec.OPUS -> "libopus"
                        AudioCodec.FLAC -> "flac"
                        AudioCodec.AC3 -> "ac3"
                        AudioCodec.WAV -> "pcm_s16le"
                        else -> "aac"
                    }
                    cmd.append("-c:a ").append(aCodec).append(" ")
                    if (aCodec != "flac" && aCodec != "pcm_s16le") {
                        cmd.append("-b:a ").append(settings.audioBitrateKbps).append("k ")
                    }

                    if (settings.audioChannels != AudioChannels.KEEP) {
                        cmd.append("-ac ").append(settings.audioChannels.channelCount).append(" ")
                    }
                    if (settings.audioSampleRate != AudioSampleRate.KEEP) {
                        cmd.append("-ar ").append(settings.audioSampleRate.sampleRateHz).append(" ")
                    }

                    // Audio Filters
                    val afList = mutableListOf<String>()
                    if (settings.audioVolumePercent != 100) {
                        val volRatio = settings.audioVolumePercent / 100.0
                        afList.add("volume=${String.format(Locale.US, "%.2f", volRatio)}")
                    }
                    if (settings.speedMultiplier != 1.0f && settings.speedMultiplier > 0f) {
                        // atempo filter only supports 0.5 to 2.0; chain if outside
                        var currentSpeed = settings.speedMultiplier
                        while (currentSpeed >= 2.0f) {
                            afList.add("atempo=2.0")
                            currentSpeed /= 2.0f
                        }
                        while (currentSpeed <= 0.5f) {
                            afList.add("atempo=0.5")
                            currentSpeed /= 0.5f
                        }
                        if (currentSpeed != 1.0f) {
                            afList.add("atempo=${String.format(Locale.US, "%.3f", currentSpeed)}")
                        }
                    }
                    if (settings.enableLoudnorm) {
                        afList.add("loudnorm=I=-24:TP=-2:LRA=7")
                    }
                    if (settings.enableReverse) {
                        afList.add("areverse")
                    }
                    if (afList.isNotEmpty()) {
                        cmd.append("-af \"").append(afList.joinToString(",")).append("\" ")
                    }
                }
            }
        }

        // Faststart for MP4 / MOV streaming
        if (settings.fastStartWeb && (settings.container == OutputFormat.MP4 || settings.container == OutputFormat.MOV)) {
            cmd.append("-movflags +faststart ")
        }

        // Metadata
        if (settings.stripAllMetadata) {
            cmd.append("-map_metadata -1 ")
        } else {
            if (settings.metaTitle.isNotBlank()) {
                cmd.append("-metadata title=\"").append(settings.metaTitle.replace("\"", "")).append("\" ")
            }
            if (settings.metaArtist.isNotBlank()) {
                cmd.append("-metadata artist=\"").append(settings.metaArtist.replace("\"", "")).append("\" ")
            }
            if (settings.metaYear.isNotBlank()) {
                cmd.append("-metadata date=\"").append(settings.metaYear.replace("\"", "")).append("\" ")
            }
        }

        // Custom extra flags
        if (settings.customExtraFlags.isNotBlank()) {
            cmd.append(settings.customExtraFlags.trim()).append(" ")
        }

        // Overwrite output file
        cmd.append("-y \"").append(outputPath).append("\"")

        return cmd.toString().trim()
    }

    private fun getTargetDimensions(settings: EncodeSettings): Pair<Int, Int> {
        return when (settings.videoResolution) {
            VideoResolution.ORIGINAL -> Pair(0, 0)
            VideoResolution.UHD_4K -> Pair(3840, 2160)
            VideoResolution.QHD_2K -> Pair(2560, 1440)
            VideoResolution.FHD_1080P -> Pair(1920, 1080)
            VideoResolution.HD_720P -> Pair(1280, 720)
            VideoResolution.SD_480P -> Pair(854, 480)
            VideoResolution.REELS_SHORTS -> Pair(1080, 1920)
            VideoResolution.CUSTOM -> Pair(settings.customWidth.coerceAtLeast(16), settings.customHeight.coerceAtLeast(16))
        }
    }

    fun executeAsync(
        command: String,
        onLog: (TerminalLog) -> Unit,
        onStatistics: (Statistics) -> Unit,
        onComplete: (Session) -> Unit
    ): Session {
        val logCallback = LogCallback { log ->
            val level = when (log.level.name) {
                "AV_LOG_ERROR", "AV_LOG_FATAL", "AV_LOG_PANIC" -> LogLevel.ERROR
                "AV_LOG_WARNING" -> LogLevel.WARNING
                "AV_LOG_DEBUG", "AV_LOG_TRACE" -> LogLevel.DEBUG
                else -> LogLevel.INFO
            }
            onLog(TerminalLog(text = log.message, level = level))
        }

        val statisticsCallback = StatisticsCallback { stats ->
            onStatistics(stats)
        }

        return FFmpegKit.executeAsync(
            command,
            { session -> onComplete(session) },
            logCallback,
            statisticsCallback
        )
    }

    fun cancel(sessionId: Long) {
        try {
            FFmpegKit.cancel(sessionId)
        } catch (_: Exception) {}
    }

    fun cancelAll() {
        try {
            FFmpegKit.cancel()
        } catch (_: Exception) {}
    }

    suspend fun generateSyntheticTestVideo(
        outputPath: String,
        translate: (String) -> String,
        onLog: (TerminalLog) -> Unit,
        onComplete: (Boolean, String?) -> Unit
    ) = withContext(Dispatchers.IO) {
        val file = File(outputPath)
        file.parentFile?.mkdirs()

        // Generate 5-second countdown / test source with sine wave audio
        val command = "-f lavfi -i testsrc=duration=5:size=1280x720:rate=30 -f lavfi -i sine=frequency=1000:duration=5 -c:v libx264 -pix_fmt yuv420p -c:a aac -b:a 128k -y \"$outputPath\""

        onLog(TerminalLog(text = translate("=== Генерация синтетического тестового видео ==="), level = LogLevel.INFO))
        onLog(TerminalLog(text = translate("Команда: ffmpeg $command"), level = LogLevel.DEBUG))

        executeAsync(
            command = command,
            onLog = onLog,
            onStatistics = {},
            onComplete = { session ->
                val success = ReturnCode.isSuccess(session.returnCode)
                if (success) {
                    onLog(TerminalLog(text = translate("✓ Тестовое видео успешно сгенерировано: ${file.name}"), level = LogLevel.INFO))
                    onComplete(true, null)
                } else {
                    val err = translate("Ошибка генерации (Код: ${session.returnCode})")
                    onLog(TerminalLog(text = "✗ $err", level = LogLevel.ERROR))
                    onComplete(false, err)
                }
            }
        )
    }
}
