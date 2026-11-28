# FFmpeg Studio

Офлайн-кодер видео и аудио для Android. Один файл за раз: выбрать исходник, при необходимости выбрать папку вывода, настроить параметры или взять пресет и нажать «ЗАПУСТИТЬ КОДИРОВАНИЕ».

## Возможности

- FFmpegKit **full-gpl** (libx264 / libx265 / libvpx-vp9, `eq`, `drawtext`, `palettegen` / `paletteuse`).
- Пресеты для соцсетей, архива, аудио и GIF + сохранение своих пресетов.
- CRF или битрейт, Stream Copy, аппаратный MediaCodec, разрешение, FPS, пиксельный формат.
- Водяной знак `drawtext`: шрифт подбирается автоматически по символам (Noto Sans CJK для кириллицы, CJK и арабского; Roboto / Noto Serif для латыни).
- Цветокоррекция, шумоподавление, резкость, ч/б, виньетка, реверс, скорость, поворот, обрезка.
- Анализатор команды: подсказки выполняются кнопками в интерфейсе — командную строку вручную редактировать нельзя.
- Консоль FFmpeg, журнал и статистика, история последних 50 заданий.
- Вывод `<исходник>_output.<расширение>` рядом с исходником через MediaStore или в выбранную папку SAF.
- Интерфейс: RU / EN / DE / FR / ES / ZH. Нет рекламы, отслеживания и Google-сервисов.

## Репозиторий и сборка

https://github.com/DataMan-project/ffmpeg-studio

```bash
git clone https://github.com/DataMan-project/ffmpeg-studio.git
cd ffmpeg-studio
./gradlew assembleDebug   # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease # APK: app/build/outputs/apk/release/app-release-unsigned.apk
```

Подпись release включается только при наличии keystore (`KEYSTORE_PATH` или
`my-upload-key.jks` в корне проекта). Без ключа сборка остаётся неподписанной —
так её собирает и подписывает своим ключом F-Droid.

Требуется Android SDK 36 и JDK 21. В локальном sandbox-окружении в `gradle.properties` может присутствовать строка

```
android.aapt2FromMavenOverride=/root/bin/aapt2
```

Она нужна только для этого окружения. **Перед сборкой на GitHub / F-Droid её нужно удалить** — метаданные F-Droid делают это автоматически на этапе `prebuild`.

`local.properties`, `debug.keystore` и файлы ключей в репозиторий не включаются.

## Лицензия

**GPL-3.0-only** — см. [LICENSE](LICENSE). Зависимость `dev.ffmpegkit-maintained:ffmpeg-kit-full-gpl:6.0.4` также распространяется по GPL.

Метаданные для F-Droid: [`metadata/com.ffmpeg.studio.yml`](metadata/com.ffmpeg.studio.yml).  
**Подробная инструкция по подключению к F-Droid:** [`docs/FDROID.md`](docs/FDROID.md).

## Поддержка

Добровольная поддержка: https://dataman-pjt.xo.je/donate.php  
IBAN `UA193052990000026208644070365`, email `dataman.pjt@atomicmail.io` (тема `DataMan donate`). Приложение остаётся бесплатным и офлайн.

## Сайт проекта и скачивание

- Страница: https://dataman-pjt.xo.je/ffmpeg-studio.php
- GitHub release (debug): https://github.com/DataMan-project/ffmpeg-studio/releases/download/v1.0/ffmpeg-studio-1.0-debug.apk
- MEGA-зеркало того же debug-сборки: https://mega.nz/file/pzJXgCbC#Cocu9C7n2Up8N6vVMyQADnFoxiXM4OE8uE7KeCniuX8
- Неподписанная release-сборка: https://github.com/DataMan-project/ffmpeg-studio/releases/download/v1.0/ffmpeg-studio-1.0-unsigned.apk
