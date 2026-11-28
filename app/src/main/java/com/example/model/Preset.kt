package com.example.model

data class Preset(
    val id: String,
    val name: String,
    val description: String,
    val category: PresetCategory,
    val iconName: String,
    val settings: EncodeSettings,
    val isCustom: Boolean = false
)

enum class PresetCategory(val displayName: String) {
    SOCIAL("📱 Соцсети и мессенджеры"),
    REMUX("⚡ Быстрый ремукс (Без потерь)"),
    QUALITY("🎬 Кино и архивация"),
    AUDIO("🎵 Извлечение аудио"),
    GIF("🖼️ Анимированные GIF"),
    EFFECTS("✨ Спецэффекты и звук"),
    CUSTOM("💾 Мои пресеты")
}

object BuiltInPresets {
    val presets: List<Preset> = listOf(
        // Social
        Preset(
            id = "telegram_hd",
            name = "Telegram HD Видео",
            description = "Оптимально для Telegram: Full HD 1080p, CRF 22, чистый звук AAC 128k, faststart",
            category = PresetCategory.SOCIAL,
            iconName = "Send",
            settings = EncodeSettings(
                container = OutputFormat.MP4,
                videoCodec = VideoCodec.H264,
                videoRateControl = VideoRateControl.CRF,
                crfValue = 22,
                videoPreset = VideoPreset.FAST,
                videoResolution = VideoResolution.FHD_1080P,
                audioCodec = AudioCodec.AAC,
                audioBitrateKbps = 128,
                fastStartWeb = true
            )
        ),
        Preset(
            id = "whatsapp_compress",
            name = "WhatsApp Сжатие (<16MB)",
            description = "Быстрая отправка в WhatsApp: 720p, CRF 27, AAC 96k, супер-легкий вес",
            category = PresetCategory.SOCIAL,
            iconName = "Chat",
            settings = EncodeSettings(
                container = OutputFormat.MP4,
                videoCodec = VideoCodec.H264,
                videoRateControl = VideoRateControl.CRF,
                crfValue = 27,
                videoPreset = VideoPreset.VERYFAST,
                videoResolution = VideoResolution.HD_720P,
                audioCodec = AudioCodec.AAC,
                audioBitrateKbps = 96,
                fastStartWeb = true
            )
        ),
        Preset(
            id = "discord_share",
            name = "Discord Быстрый обмен (<25MB)",
            description = "Компактный размер для лимитов Discord без потери разборчивости",
            category = PresetCategory.SOCIAL,
            iconName = "Groups",
            settings = EncodeSettings(
                container = OutputFormat.MP4,
                videoCodec = VideoCodec.H264,
                videoRateControl = VideoRateControl.CRF,
                crfValue = 28,
                videoPreset = VideoPreset.FAST,
                videoResolution = VideoResolution.HD_720P,
                audioCodec = AudioCodec.AAC,
                audioBitrateKbps = 96,
                fastStartWeb = true
            )
        ),
        Preset(
            id = "youtube_4k",
            name = "YouTube 4K Ultra 60fps",
            description = "Максимальный битрейт для YouTube: HEVC, 4K UHD, 60 fps, студийный звук AAC 320k",
            category = PresetCategory.SOCIAL,
            iconName = "PlayCircle",
            settings = EncodeSettings(
                container = OutputFormat.MP4,
                videoCodec = VideoCodec.H265,
                videoRateControl = VideoRateControl.CRF,
                crfValue = 18,
                videoPreset = VideoPreset.SLOW,
                videoResolution = VideoResolution.UHD_4K,
                frameRate = FrameRate.FPS_60,
                audioCodec = AudioCodec.AAC,
                audioBitrateKbps = 320,
                fastStartWeb = true
            )
        ),
        Preset(
            id = "reels_tiktok",
            name = "Reels / TikTok (9:16)",
            description = "Вертикальный формат 1080x1920, 30fps, насыщенный звук",
            category = PresetCategory.SOCIAL,
            iconName = "Smartphone",
            settings = EncodeSettings(
                container = OutputFormat.MP4,
                videoCodec = VideoCodec.H264,
                videoRateControl = VideoRateControl.CRF,
                crfValue = 21,
                videoPreset = VideoPreset.MEDIUM,
                videoResolution = VideoResolution.REELS_SHORTS,
                scaleMode = ScaleMode.CROP,
                frameRate = FrameRate.FPS_30,
                audioCodec = AudioCodec.AAC,
                audioBitrateKbps = 192,
                fastStartWeb = true
            )
        ),

        // Remux
        Preset(
            id = "stream_copy_mp4",
            name = "Мгновенный ремукс в MP4",
            description = "Stream Copy без перекодирования. За 1 секунду меняет контейнер в MP4 без потери качества!",
            category = PresetCategory.REMUX,
            iconName = "Bolt",
            settings = EncodeSettings(
                container = OutputFormat.MP4,
                videoCodec = VideoCodec.COPY,
                audioCodec = AudioCodec.COPY,
                fastStartWeb = true
            )
        ),
        Preset(
            id = "stream_copy_mkv",
            name = "Мгновенный ремукс в MKV",
            description = "Stream Copy в контейнер Matroska без перекодирования",
            category = PresetCategory.REMUX,
            iconName = "Inventory2",
            settings = EncodeSettings(
                container = OutputFormat.MKV,
                videoCodec = VideoCodec.COPY,
                audioCodec = AudioCodec.COPY
            )
        ),

        // Quality
        Preset(
            id = "hevc_deep_compress",
            name = "H.265 / HEVC Экономия места",
            description = "Сохраняет отличное качество при уменьшении размера файла до 60%",
            category = PresetCategory.QUALITY,
            iconName = "Compress",
            settings = EncodeSettings(
                container = OutputFormat.MP4,
                videoCodec = VideoCodec.H265,
                videoRateControl = VideoRateControl.CRF,
                crfValue = 28,
                videoPreset = VideoPreset.SLOW,
                audioCodec = AudioCodec.AAC,
                audioBitrateKbps = 128,
                enableLoudnorm = true
            )
        ),
        Preset(
            id = "visually_lossless_x264",
            name = "Визуально без потерь (CRF 17)",
            description = "Архивное качество с высочайшей детализацией и точной цветопередачей",
            category = PresetCategory.QUALITY,
            iconName = "HighQuality",
            settings = EncodeSettings(
                container = OutputFormat.MP4,
                videoCodec = VideoCodec.H264,
                videoRateControl = VideoRateControl.CRF,
                crfValue = 17,
                videoPreset = VideoPreset.SLOWER,
                audioCodec = AudioCodec.AAC,
                audioBitrateKbps = 256
            )
        ),
        Preset(
            id = "anime_10bit",
            name = "Аниме и мультипликация 10-бит",
            description = "10-битный цвет yuv420p10le без ступенчатых градиентов (banding)",
            category = PresetCategory.QUALITY,
            iconName = "Animation",
            settings = EncodeSettings(
                container = OutputFormat.MKV,
                videoCodec = VideoCodec.H264,
                pixelFormat = PixelFormat.YUV420P10LE,
                videoRateControl = VideoRateControl.CRF,
                crfValue = 19,
                videoPreset = VideoPreset.SLOW,
                audioCodec = AudioCodec.FLAC
            )
        ),

        // Audio
        Preset(
            id = "extract_mp3_320",
            name = "Извлечь MP3 320 kbps",
            description = "Чистый стерео звук наивысшего битрейта LAME MP3 320k",
            category = PresetCategory.AUDIO,
            iconName = "MusicNote",
            settings = EncodeSettings(
                container = OutputFormat.MP3,
                audioCodec = AudioCodec.MP3,
                audioBitrateKbps = 320,
                audioChannels = AudioChannels.STEREO,
                audioSampleRate = AudioSampleRate.SR_48000
            )
        ),
        Preset(
            id = "extract_lossless_flac",
            name = "Извлечь Lossless FLAC",
            description = "Идеальная точность аудио без компрессии с потерями",
            category = PresetCategory.AUDIO,
            iconName = "GraphicEq",
            settings = EncodeSettings(
                container = OutputFormat.FLAC,
                audioCodec = AudioCodec.FLAC,
                audioSampleRate = AudioSampleRate.SR_48000
            )
        ),
        Preset(
            id = "extract_opus_podcast",
            name = "Подкаст / Голос OPUS",
            description = "Суперэффективный голосовой кодек Opus с нормализацией громкости EBU R128",
            category = PresetCategory.AUDIO,
            iconName = "Mic",
            settings = EncodeSettings(
                container = OutputFormat.OGG,
                audioCodec = AudioCodec.OPUS,
                audioBitrateKbps = 64,
                audioChannels = AudioChannels.MONO,
                enableLoudnorm = true
            )
        ),

        // GIF
        Preset(
            id = "super_gif_hd",
            name = "HD GIF (PaletteGen)",
            description = "Кристально четкий GIF с генерацией оптимальной 256-цветовой палитры",
            category = PresetCategory.GIF,
            iconName = "Gif",
            settings = EncodeSettings(
                container = OutputFormat.GIF,
                videoCodec = VideoCodec.GIF,
                videoResolution = VideoResolution.HD_720P,
                frameRate = FrameRate.FPS_30,
                optimizeGifPalette = true
            )
        ),

        // Effects
        Preset(
            id = "slow_motion",
            name = "Замедление 0.5x Slow-Mo",
            description = "Плавное замедление видео в 2 раза с синхронным аудио atempo",
            category = PresetCategory.EFFECTS,
            iconName = "SlowMotionVideo",
            settings = EncodeSettings(
                container = OutputFormat.MP4,
                videoCodec = VideoCodec.H264,
                crfValue = 21,
                speedMultiplier = 0.5f,
                audioCodec = AudioCodec.AAC,
                audioBitrateKbps = 192
            )
        ),
        Preset(
            id = "hyper_speed",
            name = "Ускорение 2.0x (Таймлапс)",
            description = "Ускорение видео в 2 раза для динамичного просмотра",
            category = PresetCategory.EFFECTS,
            iconName = "FastForward",
            settings = EncodeSettings(
                container = OutputFormat.MP4,
                videoCodec = VideoCodec.H264,
                crfValue = 22,
                speedMultiplier = 2.0f,
                audioCodec = AudioCodec.AAC,
                audioBitrateKbps = 160
            )
        ),
        Preset(
            id = "loudnorm_fix",
            name = "Нормализация громкости (EBU R128)",
            description = "Выравнивание тихого/громкого звука под вещательный стандарт",
            category = PresetCategory.EFFECTS,
            iconName = "VolumeUp",
            settings = EncodeSettings(
                container = OutputFormat.MP4,
                videoCodec = VideoCodec.COPY,
                audioCodec = AudioCodec.AAC,
                audioBitrateKbps = 192,
                enableLoudnorm = true
            )
        )
    )
}
