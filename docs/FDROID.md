# Подключение FFmpeg Studio к F-Droid

Подробная пошаговая инструкция. F-Droid **не берёт готовый APK как основу**: он сам клонирует исходники, собирает их в чистой среде и подписывает результат своим ключом. APK из раздела Releases нужен только для прямого скачивания пользователями.

## 1. Что уже готово в этом репозитории

| Требование F-Droid | Статус | Где |
|---|---|---|
| Публичный репозиторий с исходниками | ✅ | `https://github.com/DataMan-project/ffmpeg-studio` |
| Свободная лицензия | ✅ GPL-3.0-only | `LICENSE` |
| Уникальный Application ID | ✅ `com.ffmpeg.studio` | `app/build.gradle.kts` |
| Нет проприетарных сервисов / Google framework | ✅ | проект использует только FFmpegKit GPL и AndroidX |
| Сборка без локального ключа | ✅ | `assembleRelease` → `app-release-unsigned.apk` |
| Gradle wrapper | ✅ | `gradlew`, `gradle/wrapper/gradle-wrapper.jar` |
| Метаданные сборки | ✅ | `metadata/com.ffmpeg.studio.yml` |
| Описания и скриншоты-тексты | ✅ | `fastlane/metadata/android/{en-US,ru-RU}` |
| Changelog | ✅ | `CHANGELOG.md` |

Ссылки:
- Политика включения: https://f-droid.org/en/docs/Inclusion_Policy/
- Quick Start Guide: https://f-droid.org/en/docs/Submitting_to_F-Droid_Quick_Start_Guide
- Справочник по metadata: https://f-droid.org/en/docs/Build_Metadata_Reference/
- Репозиторий метаданных: https://gitlab.com/fdroid/fdroiddata
- Заявка без MR (медленнее): https://f-droid.org/en/contribute → «Requests for Packaging»

## 2. Подготовка локально

### 2.1. Проверка метаданных

Файл `metadata/com.ffmpeg.studio.yml` должен выглядеть так:

```yaml
Categories:
  - Multimedia
  - Video

License: GPL-3.0-only

SourceCode: https://github.com/DataMan-project/ffmpeg-studio
IssueTracker: https://github.com/DataMan-project/ffmpeg-studio/issues

RepoType: git
Repo: https://github.com/DataMan-project/ffmpeg-studio

Builds:
  - versionName: 1.0
    versionCode: 1
    commit: <SHA коммита в этом репозитории>
    prebuild:
      - sed -i '/aapt2FromMavenOverride/d' gradle.properties
      - echo 'sdk.dir=/opt/android-sdk' > local.properties
    gradle:
      - app
    output: app/build/outputs/apk/release/app-release-unsigned.apk

AutoUpdateMode: Version
UpdateCheckMode: Tags
CurrentVersion: 1.0
CurrentVersionCode: 1
```

- `commit` — хеш коммита в **нашем** GitHub-репозитории, на котором есть рабочие исходники. Не хеш из fdroiddata.
- `output` — именно путь к неподписанному release APK.
- `prebuild` убирает локальную строку `aapt2FromMavenOverride` (она нужна только в песочнице) и задаёт `sdk.dir` для чистой сборки.

### 2.2. Проверка сборки

```bash
cd /path/to/ffmpeg-studio
./gradlew assembleRelease
ls -l app/build/outputs/apk/release/app-release-unsigned.apk
```

Если сборка падает из-за памяти — в `gradle.properties` уже есть
`org.gradle.jvmargs=-Xmx1536m -XX:MaxMetaspaceSize=512m`.

### 2.3. Проверка через fdroidserver (рекомендуется)

```bash
sudo apt install fdroidserver      # Debian/Ubuntu
mkdir ~/fdroiddata
cd ~/fdroiddata
git clone https://gitlab.com/fdroid/fdroiddata.git .
cp /path/to/ffmpeg-studio/metadata/com.ffmpeg.studio.yml metadata/
cp -r /path/to/ffmpeg-studio/fastlane/metadata/android/. fastlane/metadata/android/
fdroid readmeta
fdroid checkupdates
fdroid build com.ffmpeg.studio
```

`fdroid build` должен создать APK в `unsigned/` без ошибок.

## 3. Отправка в fdroiddata

1. Зарегистрируйтесь на **GitLab** (https://gitlab.com).
2. Откройте https://gitlab.com/fdroid/fdroiddata → **Fork**.
3. Клонируйте свой fork:
   ```bash
   git clone git@gitlab.com:<ваш-логин>/fdroiddata.git
   cd fdroiddata
   git checkout -b com.ffmpeg.studio
   ```
4. Положите файлы:
   ```bash
   cp /path/to/ffmpeg-studio/metadata/com.ffmpeg.studio.yml metadata/com.ffmpeg.studio.yml
   cp -r /path/to/ffmpeg-studio/fastlane/metadata/android/. fastlane/metadata/android/
   ```
5. Проверьте:
   ```bash
   fdroid readmeta
   ```
6. Закоммитьте:
   ```bash
   git add metadata/com.ffmpeg.studio.yml fastlane/metadata/android
   git commit -m "New App: com.ffmpeg.studio"
   git push -u origin com.ffmpeg.studio
   ```
7. На GitLab откройте ветку → **Merge request** в `fdroid/fdroiddata:master`.
   В описании укажите: название, ссылку на репозиторий, лицензию, что это офлайн-кодер на FFmpegKit GPL.

Альтернатива без MR: открыть тикет «Requests for Packaging» на
https://f-droid.org/en/contribute — рассматривается дольше.

## 4. Что происходит после MR

1. Автоматические проверки: синтаксис metadata, лицензия, зависимости.
2. Модератор проверяет приложение вручную (соответствие политике, отсутствие рекламы/трекеров/Google).
3. Сборный сервер F-Droid клонирует репозиторий по `Repo`, checkout `commit`, выполняет `prebuild`/`gradle`.
4. Готовый APK подписывается ключом F-Droid и публикуется в репозитории.
5. После Merge Changes можно проверить в истории: https://gitlab.com/fdroid/fdroiddata/-/commits/master

## 5. Обновления

В metadata включены:

```yaml
AutoUpdateMode: Version
UpdateCheckMode: Tags
CurrentVersion: 1.0
CurrentVersionCode: 1
```

Порядок релиза новой версии:

1. Увеличьте `versionCode` и `versionName` в `app/build.gradle.kts`.
2. Сделайте коммит и тег `git tag v1.1 && git push --tags`.
3. F-Droid обнаружит новый тег; при необходимости обновите `CurrentVersion` / `CurrentVersionCode` в `metadata/com.ffmpeg.studio.yml` через новый MR.
4. Старый `Builds` блок не удаляйте — добавьте новый под ним.

## 6. Частые проблемы

| Проблема | Решение |
|---|---|
| `Git Repository is empty` при работе с Git Data API | Сначала создайте первый коммит любым файлом |
| `Git Repository is empty` в F-Droid | Проверьте `Repo` и `commit`: репозиторий должен быть публичным, коммит — существовать |
| `output not found` | Убедитесь, что `output` указывает на `app-release-unsigned.apk`, а не debug |
| `aapt2` не запускается | Убедитесь, что строка `android.aapt2FromMavenOverride` удалена в `prebuild` |
| `GC overhead / daemon stopped` | Не уменьшайте `org.gradle.jvmargs` в `gradle.properties` |
| `License mismatch` | В `LICENSE` должен быть GPL-3.0, в metadata `License: GPL-3.0-only` |
| Нет описания в клиенте F-Droid | Добавьте `fastlane/metadata/android/<locale>/full_description.txt` |
| Сборка использует интернет | F-Droid разрешает загрузку зависимостей на этапе сборки; само приложение работает офлайн |

## 7. Важно

- Название пакета `com.ffmpeg.studio` уже используется в этом проекте — менять его после публикации нельзя.
- Подпись release в `build.gradle.kts` включается **только** при наличии keystore. Без ключа получается unsigned APK — это нормально и ожидаемо.
- GitHub-релиз с debug/unsigned APK — для пользователей, не для F-Droid.
- Токен GitHub, использованный для загрузки, лучше отозвать после завершения работ.
