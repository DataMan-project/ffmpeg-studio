# FFmpeg Studio

[English](#english) · [Русский](#русский)

<a id="english"></a>
## English

Offline video and audio encoder for Android. One file at a time: pick a source, optionally choose an output folder, adjust the options or take a preset, then tap 

<img width="1080" height="2460" alt="1000285366" src="https://github.com/user-attachments/assets/7ec2b28e-30db-4eaf-aa9a-c81e0a294104" />

<img width="1080" height="2460" alt="1000285379" src="https://github.com/user-attachments/assets/7de3252e-8312-4a07-9a00-79a151575843" />
<img width="1080" height="2460" alt="1000285377" src="https://github.com/user-attachments/assets/9db4b73c-d17e-4e65-81b8-5c0e068c2e62" />
<img width="1080" height="2460" alt="1000285375" src="https://github.com/user-attachments/assets/a1adfe5a-1967-4fd6-8b89-da557ac0970f" />
<img width="1080" height="2460" alt="1000285373" src="https://github.com/user-attachments/assets/329301dd-c010-403f-8153-0baec8bfbbc6" />
<img width="1080" height="2460" alt="1000285371" src="https://github.com/user-attachments/assets/e132ee71-b7e4-47aa-ac62-f030ee341be8" />
<img width="1080" height="2460" alt="1000285369" src="https://github.com/user-attachments/assets/cf38c177-fea1-4207-8b5e-c380f3a7ebcb" />

**START ENCODING**.

### Features

- FFmpegKit **full-gpl** (libx264 / libx265 / libvpx-vp9, `eq`, `drawtext`, `palettegen` / `paletteuse`).
- Presets for social apps, archiving, audio and GIF, plus user presets.
- CRF or bitrate, Stream Copy, hardware MediaCodec, resolution, FPS, pixel format.
- Text watermark via `drawtext`: the font is chosen automatically from the characters used (Noto Sans CJK for Cyrillic / CJK / Arabic, Roboto / Noto Serif for Latin text).
- Color correction, denoise, sharpen, grayscale, vignette, reverse, speed, rotation and trimming.
- Command analyser: hints are applied with buttons in the UI — the FFmpeg command line is never edited by hand.
- FFmpeg console, live log and statistics, history of the last 50 jobs.
- Output `<source>_output.<ext>` next to the source via MediaStore, or into a folder you select via SAF.
- Interface: RU / EN / DE / FR / ES / ZH. No ads, no tracking, no Google services.

### Repository and build

https://github.com/DataMan-project/ffmpeg-studio

```bash
git clone https://github.com/DataMan-project/ffmpeg-studio.git
cd ffmpeg-studio
./gradlew assembleDebug   # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease # APK: app/build/outputs/apk/release/app-release-unsigned.apk
```

Requires JDK 21 and Android SDK 36. Release signing is enabled only when a keystore is present (`KEYSTORE_PATH` or `my-upload-key.jks` in the project root). Without a key the build stays unsigned.

`local.properties`, `debug.keystore` and key files are excluded from the repository.

### License

**GPL-3.0-only** — see [LICENSE](LICENSE). The `dev.ffmpegkit-maintained:ffmpeg-kit-full-gpl:6.0.4` dependency is GPL as well.

### Support

Optional donations: https://dataman-pjt.xo.je/donate.php  
IBAN `UA193052990000026208644070365`, email `dataman.pjt@atomicmail.io` (subject `DataMan donate`). The app stays free and offline.

### Project page and downloads

- Page: https://dataman-pjt.xo.je/ffmpeg-studio.php
- GitHub release (debug): https://github.com/DataMan-project/ffmpeg-studio/releases/download/v1.0/ffmpeg-studio-1.0-debug.apk
- MEGA mirror of the same debug build: https://mega.nz/file/MqAwRbZT#oau68g8tkkJdG6Mt4IkzE5C6gRPoaQfcJHpvCoVoMLw
- VirusTotal scan of the debug build (SHA-256 `62f88730bb7350aec1e2101ff5e576909ba1a38039f4c50caa75c8862ba1baeb`): https://www.virustotal.com/gui/file/62f88730bb7350aec1e2101ff5e576909ba1a38039f4c50caa75c8862ba1baeb?nocache=1
- Unsigned release build: https://github.com/DataMan-project/ffmpeg-studio/releases/download/v1.0/ffmpeg-studio-1.0-unsigned.apk

---

<a id="русский"></a>
## Русский

Офлайн-кодер видео и аудио для Android. Один файл за раз: выбрать исходник, при необходимости выбрать папку вывода, настроить параметры или взять пресет и нажать «ЗАПУСТИТЬ КОДИРОВАНИЕ».

### Возможности

- FFmpegKit **full-gpl** (libx264 / libx265 / libvpx-vp9, `eq`, `drawtext`, `palettegen` / `paletteuse`).
- Пресеты для соцсетей, архива, аудио и GIF + сохранение своих пресетов.
- CRF или битрейт, Stream Copy, аппаратный MediaCodec, разрешение, FPS, пиксельный формат.
- Текстовый водяной знак `drawtext`: шрифт подбирается автоматически по символам (Noto Sans CJK для кириллицы, CJK и арабского; Roboto / Noto Serif для латыни).
- Цветокоррекция, шумоподавление, резкость, ч/б, виньетка, реверс, скорость, поворот, обрезка.
- Анализатор команды: подсказки выполняются кнопками в интерфейсе — командную строку вручную редактировать нельзя.
- Консоль FFmpeg, журнал и статистика, история последних 50 заданий.
- Вывод `<исходник>_output.<расширение>` рядом с исходником через MediaStore или в выбранную папку SAF.
- Интерфейс: RU / EN / DE / FR / ES / ZH. Нет рекламы, отслеживания и Google-сервисов.

### Репозиторий и сборка

https://github.com/DataMan-project/ffmpeg-studio

```bash
git clone https://github.com/DataMan-project/ffmpeg-studio.git
cd ffmpeg-studio
./gradlew assembleDebug   # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease # APK: app/build/outputs/apk/release/app-release-unsigned.apk
```

Требуется JDK 21 и Android SDK 36. Подпись release включается только при наличии keystore (`KEYSTORE_PATH` или `my-upload-key.jks` в корне проекта). Без ключа сборка остаётся неподписанной.

`local.properties`, `debug.keystore` и файлы ключей в репозиторий не включаются.

### Лицензия

**GPL-3.0-only** — см. [LICENSE](LICENSE). Зависимость `dev.ffmpegkit-maintained:ffmpeg-kit-full-gpl:6.0.4` также распространяется по GPL.

### Поддержка

Добровольная поддержка: https://dataman-pjt.xo.je/donate.php  
IBAN `UA193052990000026208644070365`, email `dataman.pjt@atomicmail.io` (тема `DataMan donate`). Приложение остаётся бесплатным и офлайн.

### Сайт проекта и скачивание

- Страница: https://dataman-pjt.xo.je/ffmpeg-studio.php
- GitHub release (debug): https://github.com/DataMan-project/ffmpeg-studio/releases/download/v1.0/ffmpeg-studio-1.0-debug.apk
- MEGA-зеркало того же debug-сборки: https://mega.nz/file/MqAwRbZT#oau68g8tkkJdG6Mt4IkzE5C6gRPoaQfcJHpvCoVoMLw
- Проверка debug-сборки VirusTotal (SHA-256 `62f88730bb7350aec1e2101ff5e576909ba1a38039f4c50caa75c8862ba1baeb`): https://www.virustotal.com/gui/file/62f88730bb7350aec1e2101ff5e576909ba1a38039f4c50caa75c8862ba1baeb?nocache=1
- Неподписанная release-сборка: https://github.com/DataMan-project/ffmpeg-studio/releases/download/v1.0/ffmpeg-studio-1.0-unsigned.apk
