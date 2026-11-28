# Submitting FFmpeg Studio to F-Droid

[English](#english) · [Русский](#русский)

<a id="english"></a>
## English

Step-by-step guide. F-Droid **does not take a ready-made APK as its source**: it clones the sources, builds them in a clean environment and signs the result with its own key. The APK in GitHub Releases is only for direct user downloads.

### 1. What is already in this repository

| F-Droid requirement | Status | Where |
|---|---|---|
| Public source repository | ✅ | `https://github.com/DataMan-project/ffmpeg-studio` |
| Free license | ✅ GPL-3.0-only | `LICENSE` |
| Unique application ID | ✅ `com.ffmpeg.studio` | `app/build.gradle.kts` |
| No proprietary services / Google framework | ✅ | only FFmpegKit GPL and AndroidX are used |
| Build without a local key | ✅ | `assembleRelease` → `app-release-unsigned.apk` |
| Gradle wrapper | ✅ | `gradlew`, `gradle/wrapper/gradle-wrapper.jar` |
| Build metadata | ✅ | `metadata/com.ffmpeg.studio.yml` |
| Descriptions for store clients | ✅ | `fastlane/metadata/android/{en-US,ru-RU}` |
| Changelog | ✅ | `CHANGELOG.md` |

Links:
- Inclusion policy: https://f-droid.org/en/docs/Inclusion_Policy/
- Quick Start Guide: https://f-droid.org/en/docs/Submitting_to_F-Droid_Quick_Start_Guide
- Build metadata reference: https://f-droid.org/en/docs/Build_Metadata_Reference/
- Metadata repository: https://gitlab.com/fdroid/fdroiddata
- Slower alternative without an MR: https://f-droid.org/en/contribute → “Requests for Packaging”

### 2. Local preparation

#### 2.1. Check the metadata

`metadata/com.ffmpeg.studio.yml` should look like this:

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
    commit: <SHA of a commit in this repository>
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

- `commit` is a commit hash in **our** GitHub repository that contains the working sources — not a hash from fdroiddata.
- `output` must point to the unsigned release APK.
- `prebuild` removes the sandbox-only `aapt2FromMavenOverride` line and sets `sdk.dir` for a clean build.

#### 2.2. Verify the build

```bash
cd /path/to/ffmpeg-studio
./gradlew assembleRelease
ls -l app/build/outputs/apk/release/app-release-unsigned.apk
```

If the build runs out of memory, `gradle.properties` already contains
`org.gradle.jvmargs=-Xmx1536m -XX:MaxMetaspaceSize=512m`.

#### 2.3. Verify with fdroidserver (recommended)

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

`fdroid build` should produce an APK in `unsigned/` without errors.

### 3. Submit to fdroiddata

1. Create a **GitLab** account (https://gitlab.com).
2. Open https://gitlab.com/fdroid/fdroiddata → **Fork**.
3. Clone your fork:
   ```bash
   git clone git@gitlab.com:<your-login>/fdroiddata.git
   cd fdroiddata
   git checkout -b com.ffmpeg.studio
   ```
4. Copy the files:
   ```bash
   cp /path/to/ffmpeg-studio/metadata/com.ffmpeg.studio.yml metadata/com.ffmpeg.studio.yml
   cp -r /path/to/ffmpeg-studio/fastlane/metadata/android/. fastlane/metadata/android/
   ```
5. Validate:
   ```bash
   fdroid readmeta
   ```
6. Commit:
   ```bash
   git add metadata/com.ffmpeg.studio.yml fastlane/metadata/android
   git commit -m "New App: com.ffmpeg.studio"
   git push -u origin com.ffmpeg.studio
   ```
7. On GitLab open the branch → **Merge request** to `fdroid/fdroiddata:master`.
   In the description include: app name, repository URL, license, and a note that it is an offline FFmpegKit GPL encoder.

Alternative without an MR: open a “Requests for Packaging” ticket at
https://f-droid.org/en/contribute — it takes longer.

### 4. What happens after the MR

1. Automated checks: metadata syntax, license, dependencies.
2. A moderator reviews the app manually (policy compliance, no ads/trackers/Google).
3. The F-Droid build server clones the repository from `Repo`, checks out `commit`, and runs `prebuild`/`gradle`.
4. The resulting APK is signed with the F-Droid key and published in the repository.
5. After Merge Changes, check the history: https://gitlab.com/fdroid/fdroiddata/-/commits/master

### 5. Updates

The metadata contains:

```yaml
AutoUpdateMode: Version
UpdateCheckMode: Tags
CurrentVersion: 1.0
CurrentVersionCode: 1
```

To release a new version:

1. Increase `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Commit and tag it: `git tag v1.1 && git push --tags`.
3. F-Droid detects the new tag; if needed, update `CurrentVersion` / `CurrentVersionCode` in `metadata/com.ffmpeg.studio.yml` with a new MR.
4. Do not delete the old `Builds` block — add a new one below it.

### 6. Common problems

| Problem | Solution |
|---|---|
| `Git Repository is empty` from the Git Data API | Create a first commit with any file |
| `Git Repository is empty` in F-Droid | Check `Repo` and `commit`: the repository must be public and the commit must exist |
| `output not found` | Make sure `output` points to `app-release-unsigned.apk`, not debug |
| `aapt2` will not start | Make sure `android.aapt2FromMavenOverride` is removed in `prebuild` |
| `GC overhead / daemon stopped` | Do not lower `org.gradle.jvmargs` in `gradle.properties` |
| `License mismatch` | `LICENSE` must be GPL-3.0 and metadata `License: GPL-3.0-only` |
| No description in the F-Droid client | Add `fastlane/metadata/android/<locale>/full_description.txt` |
| Build uses the internet | F-Droid allows dependency downloads during build; the app itself works offline |

### 7. Important

- The package name `com.ffmpeg.studio` is already in use by this project — it cannot be changed after publication.
- Release signing in `build.gradle.kts` is enabled **only** when a keystore is present. Without a key the result is an unsigned APK — this is normal and expected.
- The GitHub release with debug/unsigned APKs is for users, not for F-Droid.
- Revoke the GitHub token that was used for uploading once the work is finished.

---

<a id="русский"></a>
## Русская версия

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
