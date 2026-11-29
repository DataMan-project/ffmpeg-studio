# FFmpeg Studio

[English](#english) · [Русский](#русский)

<a id="english"></a>
## English

Offline video and audio encoder for Android. One file at a time: pick a source, optionally choose an output folder, adjust the options or take a preset, then tap **START ENCODING**.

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

### Screenshots

<p>
  <a href="docs/screenshots/01.jpg"><img src="docs/screenshots/01.jpg" width="180" alt="FFmpeg Studio — screen 1" /></a>
  <a href="docs/screenshots/02.jpg"><img src="docs/screenshots/02.jpg" width="180" alt="FFmpeg Studio — screen 2" /></a>
  <a href="docs/screenshots/03.jpg"><img src="docs/screenshots/03.jpg" width="180" alt="FFmpeg Studio — screen 3" /></a>
  <a href="docs/screenshots/04.jpg"><img src="docs/screenshots/04.jpg" width="180" alt="FFmpeg Studio — screen 4" /></a>
  <a href="docs/screenshots/05.jpg"><img src="docs/screenshots/05.jpg" width="180" alt="FFmpeg Studio — screen 5" /></a>
  <a href="docs/screenshots/06.jpg"><img src="docs/screenshots/06.jpg" width="180" alt="FFmpeg Studio — screen 6" /></a>
  <a href="docs/screenshots/07.jpg"><img src="docs/screenshots/07.jpg" width="180" alt="FFmpeg Studio — screen 7" /></a>
</p>

### Repository and build

https://github.com/DataMan-project/ffmpeg-studio

```bash
git clone https://github.com/DataMan-project/ffmpeg-studio.git
cd ffmpeg-studio
./gradlew assembleDebug   # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease # APK: app/build/outputs/apk/release/app-release-unsigned.apk
```

Requires JDK 21 and Android SDK 36. Release signing is enabled only when a keystore is present (`KEYSTORE_PATH` or `my-upload-key.jks` in the project root). Without a key the build stays unsigned — that is exactly how F-Droid builds and signs it with its own key.

In a local sandbox `gradle.properties` may contain:

```
android.aapt2FromMavenOverride=/root/bin/aapt2
```

That line is **not published** and must be removed for GitHub / F-Droid builds. The F-Droid metadata removes it automatically in `prebuild`. `local.properties`, `debug.keystore` and key files are excluded from the repository.

### License

**GPL-3.0-only** — see [LICENSE](LICENSE). The `dev.ffmpegkit-maintained:ffmpeg-kit-full-gpl:6.0.4` dependency is GPL as well.

F-Droid metadata: [`metadata/com.ffmpeg.studio.yml`](metadata/com.ffmpeg.studio.yml).  
**Detailed F-Droid submission guide:** [`docs/FDROID.md`](docs/FDROID.md).

### Support

Optional donations: https://dataman-pjt.xo.je/donate.php  
IBAN `UA193052990000026208644070365`, email `dataman.pjt@atomicmail.io` (subject `DataMan donate`). The app stays free and offline.

### Project page and downloads

- Page: https://dataman-pjt.xo.je/ffmpeg-studio.php
- GitHub release (debug): https://github.com/DataMan-project/ffmpeg-studio/releases/download/v1.0/ffmpeg-studio-1.0-debug.apk
- MEGA mirror of the same debug build: https://mega.nz/file/pzJXgCbC#Cocu9C7n2Up8N6vVMyQADnFoxiXM4OE8uE7KeCniuX8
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

### Скриншоты

<p>
  <a href="docs/screenshots/01.jpg"><img src="docs/screenshots/01.jpg" width="180" alt="FFmpeg Studio — экран 1" /></a>
  <a href="docs/screenshots/02.jpg"><img src="docs/screenshots/02.jpg" width="180" alt="FFmpeg Studio — экран 2" /></a>
  <a href="docs/screenshots/03.jpg"><img src="docs/screenshots/03.jpg" width="180" alt="FFmpeg Studio — экран 3" /></a>
  <a href="docs/screenshots/04.jpg"><img src="docs/screenshots/04.jpg" width="180" alt="FFmpeg Studio — экран 4" /></a>
  <a href="docs/screenshots/05.jpg"><img src="docs/screenshots/05.jpg" width="180" alt="FFmpeg Studio — экран 5" /></a>
  <a href="docs/screenshots/06.jpg"><img src="docs/screenshots/06.jpg" width="180" alt="FFmpeg Studio — экран 6" /></a>
  <a href="docs/screenshots/07.jpg"><img src="docs/screenshots/07.jpg" width="180" alt="FFmpeg Studio — экран 7" /></a>
</p>

### Репозиторий и сборка

https://github.com/DataMan-project/ffmpeg-studio

```bash
git clone https://github.com/DataMan-project/ffmpeg-studio.git
cd ffmpeg-studio
./gradlew assembleDebug   # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease # APK: app/build/outputs/apk/release/app-release-unsigned.apk
```

Требуется JDK 21 и Android SDK 36. Подпись release включается только при наличии keystore (`KEYSTORE_PATH` или `my-upload-key.jks` в корне проекта). Без ключа сборка остаётся неподписанной — так её собирает и подписывает своим ключом F-Droid.

В локальном sandbox-окружении в `gradle.properties` может присутствовать строка

```
android.aapt2FromMavenOverride=/root/bin/aapt2
```

Она нужна только для этого окружения. **Перед сборкой на GitHub / F-Droid её нужно удалить** — метаданные F-Droid делают это автоматически на этапе `prebuild`.

`local.properties`, `debug.keystore` и файлы ключей в репозиторий не включаются.

### Лицензия

**GPL-3.0-only** — см. [LICENSE](LICENSE). Зависимость `dev.ffmpegkit-maintained:ffmpeg-kit-full-gpl:6.0.4` также распространяется по GPL.

Метаданные для F-Droid: [`metadata/com.ffmpeg.studio.yml`](metadata/com.ffmpeg.studio.yml).  
**Подробная инструкция по подключению к F-Droid:** [`docs/FDROID.md`](docs/FDROID.md).

### Поддержка

Добровольная поддержка: https://dataman-pjt.xo.je/donate.php  
IBAN `UA193052990000026208644070365`, email `dataman.pjt@atomicmail.io` (тема `DataMan donate`). Приложение остаётся бесплатным и офлайн.

### Сайт проекта и скачивание

- Страница: https://dataman-pjt.xo.je/ffmpeg-studio.php
- GitHub release (debug): https://github.com/DataMan-project/ffmpeg-studio/releases/download/v1.0/ffmpeg-studio-1.0-debug.apk
- MEGA-зеркало того же debug-сборки: https://mega.nz/file/pzJXgCbC#Cocu9C7n2Up8N6vVMyQADnFoxiXM4OE8uE7KeCniuX8
- Неподписанная release-сборка: https://github.com/DataMan-project/ffmpeg-studio/releases/download/v1.0/ffmpeg-studio-1.0-unsigned.apk
