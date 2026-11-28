package com.example.model

data class EncodeSettings(
    // Container & Output Format
    val container: OutputFormat = OutputFormat.MP4,

    // Video Options
    val videoCodec: VideoCodec = VideoCodec.H264,
    val videoRateControl: VideoRateControl = VideoRateControl.CRF,
    val crfValue: Int = 23,
    val videoBitrateKbps: Int = 3500,
    val videoPreset: VideoPreset = VideoPreset.MEDIUM,
    val videoResolution: VideoResolution = VideoResolution.ORIGINAL,
    val customWidth: Int = 1280,
    val customHeight: Int = 720,
    val scaleMode: ScaleMode = ScaleMode.FIT,
    val frameRate: FrameRate = FrameRate.KEEP,
    val customFps: Float = 30f,
    val pixelFormat: PixelFormat = PixelFormat.YUV420P,
    val hardwareAcceleration: Boolean = false,

    // Audio Options
    val audioCodec: AudioCodec = AudioCodec.AAC,
    val audioBitrateKbps: Int = 192,
    val audioChannels: AudioChannels = AudioChannels.KEEP,
    val audioSampleRate: AudioSampleRate = AudioSampleRate.KEEP,
    val audioVolumePercent: Int = 100,
    val enableLoudnorm: Boolean = false, // EBU R128 loudness normalization

    // Filters & Visual FX
    val speedMultiplier: Float = 1.0f, // 0.25x to 4.0x
    val rotation: VideoRotation = VideoRotation.NONE,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
    val brightness: Float = 0.0f, // -1.0 to 1.0 (eq=brightness=...)
    val contrast: Float = 1.0f,   // 0.0 to 2.0 (eq=contrast=...)
    val saturation: Float = 1.0f, // 0.0 to 3.0 (eq=saturation=...)
    val enableDenoise: Boolean = false, // hqdn3d
    val enableSharpen: Boolean = false, // unsharp
    val enableGrayscale: Boolean = false,
    val enableVignette: Boolean = false,
    val enableReverse: Boolean = false,
    val watermarkText: String = "",
    val watermarkFont: WatermarkFont = WatermarkFont.AUTO,
    val watermarkPosition: WatermarkPosition = WatermarkPosition.BOTTOM_RIGHT,
    val optimizeGifPalette: Boolean = true, // palettegen + paletteuse for GIFs

    // Trimming / Time Range
    val enableTrim: Boolean = false,
    val trimStartSeconds: Double = 0.0,
    val trimEndSeconds: Double = 0.0,
    val accurateSeek: Boolean = true, // -ss before -i vs after -i

    // Metadata
    val metaTitle: String = "",
    val metaArtist: String = "",
    val metaYear: String = "",
    val stripAllMetadata: Boolean = false,

    // Raw extra flags
    val customExtraFlags: String = "",
    val fastStartWeb: Boolean = true // -movflags +faststart for MP4
)

enum class OutputFormat(val extension: String, val displayName: String, val isAudioOnly: Boolean) {
    MP4("mp4", "MP4 (Video H.264/HEVC)", false),
    MKV("mkv", "MKV (Matroska Container)", false),
    WEBM("webm", "WebM (VP9 / Opus)", false),
    MOV("mov", "MOV (QuickTime / ProRes)", false),
    AVI("avi", "AVI (Legacy Container)", false),
    TS("ts", "TS (MPEG Transport Stream)", false),
    GIF("gif", "GIF (Анимированный GIF)", false),
    MP3("mp3", "MP3 (MPEG Audio Layer 3)", true),
    M4A("m4a", "M4A (Apple AAC Audio)", true),
    OGG("ogg", "OGG (Vorbis / Opus Audio)", true),
    FLAC("flac", "FLAC (Lossless Audio)", true),
    WAV("wav", "WAV (Uncompressed PCM)", true)
}

enum class VideoCodec(val ffmpegCodec: String, val displayName: String) {
    COPY("copy", "Копировать поток (Stream Copy - мгновенно)"),
    H264("libx264", "H.264 / AVC (Универсальный)"),
    H264_MEDIACODEC("h264_mediacodec", "H.264 (Аппаратный MediaCodec)"),
    H265("libx265", "H.265 / HEVC (Высокое сжатие)"),
    HEVC_MEDIACODEC("hevc_mediacodec", "H.265 (Аппаратный MediaCodec)"),
    VP9("libvpx-vp9", "VP9 (WebM)"),
    MPEG4("mpeg4", "MPEG-4"),
    GIF("gif", "GIF кодер")
}

enum class VideoRateControl(val displayName: String) {
    CRF("CRF (Постоянное качество)"),
    BITRATE("Битрейт (ABR / CBR)"),
    COPY("Оригинальный поток")
}

enum class VideoPreset(val ffmpegValue: String, val displayName: String) {
    ULTRAFAST("ultrafast", "Ultrafast (Самый быстрый)"),
    SUPERFAST("superfast", "Superfast (Очень быстрый)"),
    VERYFAST("veryfast", "Veryfast"),
    FASTER("faster", "Faster"),
    FAST("fast", "Fast"),
    MEDIUM("medium", "Medium (Сбалансированный)"),
    SLOW("slow", "Slow (Высокое качество)"),
    SLOWER("slower", "Slower (Очень высокое качество)"),
    VERYSLOW("veryslow", "Veryslow (Максимальное сжатие)")
}

enum class VideoResolution(val width: Int, val height: Int, val displayName: String) {
    ORIGINAL(0, 0, "Оригинальное разрешение"),
    UHD_4K(3840, 2160, "4K UHD (3840x2160)"),
    QHD_2K(2560, 1440, "2K QHD (2560x1440)"),
    FHD_1080P(1920, 1080, "Full HD (1920x1080)"),
    HD_720P(1280, 720, "HD (1280x720)"),
    SD_480P(854, 480, "SD (854x480)"),
    REELS_SHORTS(1080, 1920, "Вертикальное 9:16 (1080x1920)"),
    CUSTOM(-1, -1, "Пользовательское (Ш x В)")
}

enum class ScaleMode(val displayName: String) {
    FIT("Вписать с сохранением пропорций (Fit)"),
    CROP("Обрезать под пропорции (Crop)"),
    STRETCH("Растянуть (Stretch)")
}

enum class FrameRate(val fpsValue: Float, val displayName: String) {
    KEEP(0f, "Оригинальный FPS"),
    FPS_24(24f, "24 fps (Кино)"),
    FPS_25(25f, "25 fps (PAL)"),
    FPS_30(30f, "30 fps (Стандарт)"),
    FPS_50(50f, "50 fps"),
    FPS_60(60f, "60 fps (Плавное)"),
    FPS_120(120f, "120 fps (Сверхплавное)"),
    CUSTOM(-1f, "Свой FPS")
}

enum class PixelFormat(val ffmpegValue: String, val displayName: String) {
    KEEP("", "Оригинальный"),
    YUV420P("yuv420p", "yuv420p (8-bit стандарт совместимости)"),
    YUV422P("yuv422p", "yuv422p (Профессиональный цвет)"),
    YUV444P("yuv444p", "yuv444p (Полный спектр)"),
    YUV420P10LE("yuv420p10le", "yuv420p10le (10-bit HDR / Anime)")
}

enum class AudioCodec(val ffmpegCodec: String, val displayName: String) {
    COPY("copy", "Копировать поток (Stream Copy)"),
    AAC("aac", "AAC (Универсальный)"),
    MP3("libmp3lame", "MP3 (LAME)"),
    OPUS("libopus", "OPUS (Современный эффективный)"),
    FLAC("flac", "FLAC (Без потерь)"),
    AC3("ac3", "AC3 (Dolby Digital)"),
    WAV("pcm_s16le", "WAV (PCM 16-bit)"),
    NONE("an", "Отключить звук (Без аудио)")
}

enum class AudioChannels(val channelCount: Int, val displayName: String) {
    KEEP(0, "Оригинальные каналы"),
    STEREO(2, "Стерео (2.0)"),
    MONO(1, "Моно (1.0)"),
    SURROUND_51(6, "Объемный звук 5.1")
}

enum class AudioSampleRate(val sampleRateHz: Int, val displayName: String) {
    KEEP(0, "Оригинальная частота"),
    SR_44100(44100, "44.1 kHz (CD качество)"),
    SR_48000(48000, "48.0 kHz (Видео/Кино стандарт)"),
    SR_96000(96000, "96.0 kHz (Hi-Res Audio)")
}

enum class VideoRotation(val displayName: String) {
    NONE("Без поворота"),
    CW_90("Повернуть на 90° по часовой"),
    CW_180("Повернуть на 180°"),
    CW_270("Повернуть на 270° (90° против часовой)")
}

enum class WatermarkPosition(val displayName: String, val xExpr: String, val yExpr: String) {
    TOP_LEFT("Сверху слева", "20", "20"),
    TOP_RIGHT("Сверху справа", "w-tw-20", "20"),
    BOTTOM_LEFT("Снизу слева", "20", "h-th-20"),
    BOTTOM_RIGHT("Снизу справа", "w-tw-20", "h-th-20"),
    CENTER("По центру", "(w-tw)/2", "(h-th)/2")
}

enum class WatermarkFont(val displayName: String, val fileName: String?) {
    AUTO("Авто (системный Roboto)", null),
    ROBOTO("Roboto", "Roboto-Regular.ttf"),
    DROID_SANS_BOLD("Droid Sans Bold", "DroidSans-Bold.ttf"),
    NOTO_SERIF("Noto Serif", "NotoSerif-Regular.ttf"),
    NOTO_SANS_CJK("Noto Sans CJK (кириллица + CJK)", "NotoSansCJK-Regular.ttc"),
    MISANS("MiSans (системный HyperOS)", "MiSansVF.ttf"),
    COMING_SOON("Coming Soon", "ComingSoon.ttf"),
    DANCING_SCRIPT("Dancing Script", "DancingScript-Regular.ttf")
}
