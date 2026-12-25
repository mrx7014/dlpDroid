# PulseDL

A production-quality, open-source Android GUI for **yt-dlp**, built entirely with **Kotlin**, **Jetpack Compose**, and **Material 3 Expressive**.

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Android CI](https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?logo=githubactions&logoColor=white)](.github/workflows/android-build.yml)
[![Min SDK](https://img.shields.io/badge/minSdk-24-3DDC84?logo=android&logoColor=white)](app/build.gradle.kts)
[![Target SDK](https://img.shields.io/badge/targetSdk-37-3DDC84?logo=android&logoColor=white)](app/build.gradle.kts)

---

## Features

1. **Flexible Input & Discovery**
   - Paste any supported URL, automatic **smart clipboard link detection**, **Android Share-Sheet** (`ACTION_SEND`) integration, and **in-app YouTube search** (`ytsearch`) with one-tap inspect or instant background download.
2. **Real Media Preview & Format Explorer**
   - Thumbnail, title, channel, duration/live badge, and an interactive list of **all real formats** showing resolution (up to **8K 4320p**), frame rate (`fps`), video/audio codec (`AV1`, `VP9`, `H.264`, `H.265`, `Opus`, `AAC`), **HDR badges** (`HDR10`, `HLG`, `Dolby Vision`), container, and exact or bitrate-estimated file size.
3. **Video Downloads**
   - Any quality up to 8K, container selection (`MP4`, `MKV`, `WebM`), preferred video codec (`Auto`, `H.264`, `VP9`, `AV1`), and automatic video + audio stream merging via bundled FFmpeg.
4. **Audio-Only Extraction**
   - Extract to `MP3`, `M4A`, `Opus`, `FLAC`, or `WAV` with configurable bitrate (`Best`, `320k`–`64k`), embedded cover art thumbnail, and rich metadata tags.
5. **Precision Trimming & Chapters**
   - Material 3 stateful `RangeSlider` synced with exact `HH:MM:SS` start/end inputs (`--download-sections`), multiple trim sections, optional `--force-keyframes-at-cuts` for frame-accurate boundaries, `--split-chapters`, and tap-to-add chapter picker.
6. **Playlists & Channels**
   - Bulk selection (`All`, `None`, `Invert`), index range parser (e.g. `1-5, 8, 12-15`), **per-item quality override** (`Default`, `Best`, `4K`, `1080p`, `720p`, `480p`, `MP3`), and `--download-archive` duplicate skipping.
7. **Subtitles**
   - Manual and auto-generated captions, searchable multi-language selector, automatic SRT conversion (`--convert-subs srt`), and embed-in-video vs. save-separately modes.
8. **SponsorBlock**
   - Mark segments as chapters or remove them completely across all 8 SponsorBlock categories (`sponsor`, `selfpromo`, `interaction`, `intro`, `outro`, `preview`, `filler`, `music_offtopic`).
9. **Power-User Extras & Authentication**
   - Embed chapters/metadata/thumbnail, live stream downloads (`--live-from-start`), **`cookies.txt` import** and **in-app WebView login** with automatic Netscape cookie export, HTTP/SOCKS5 proxy, rate limiting (`--limit-rate`), **`aria2c` acceleration**, concurrent fragments (`-N`), retries, and custom output filename templates (`-o`).
10. **Custom yt-dlp Commands**
    - Raw yt-dlp arguments editor with quick-insert flag chips, Room-persisted saved templates (with built-in presets), stop/cancel control, automatic output file export, and a real-time monospace live log console.
11. **Background Download Manager (Queue)**
    - Parallel queue (`1`–`4` concurrent downloads) backed by WorkManager + `dataSync` foreground service so downloads survive app backgrounding, with real-time progress/speed/ETA, pause (stopping the process cleanly) and resume of partial `.part` files (`--continue`), retry, cancel, notification actions, and a live per-task yt-dlp log viewer.
12. **Searchable Library & History**
    - Room-backed history with instant search, Video/Audio filtering, multi-select batch actions, one-tap Open, Share, Re-download (restoring saved download options), and Delete with optional file removal from device storage.
13. **Settings, Material 3 Expressive & 12 Languages (Full RTL)**
    - Custom save folder via **Storage Access Framework (SAF)** or **MediaStore** (`Movies/PulseDL`, `Music/PulseDL`, `Downloads/PulseDL`), System/Light/Dark themes, Android 12+ **Dynamic Color**, **AMOLED pure black** mode, in-app **yt-dlp binary updater** (`Stable` / `Nightly`), and 12 built-in languages with full RTL layout support:
      - English (`en`), العربية (`ar`, RTL), Français (`fr`), 简体中文 (`zh-CN`), Español (`es`), ไทย (`th`), Bahasa Indonesia (`id`), हिन्दी (`hi`), Deutsch (`de`), Português (`pt`), Русский (`ru`), Türkçe (`tr`).

---

## Tech Stack & Architecture

PulseDL follows **MVVM + Unidirectional Data Flow (UDF)** with strict off-main-thread execution (`Dispatchers.IO` for yt-dlp, FFmpeg, aria2c, Room, and SAF/MediaStore I/O):

- **UI & Design**: Single-activity Jetpack Compose (`compose-bom:2026.12.00`), **Material 3 Expressive (`androidx.compose.material3:1.5.0`)** — `MaterialExpressiveTheme`, `MotionScheme.expressive()`, connected `ToggleButton` groups with shape morphing, `SplitButtonLayout`, `LinearWavyProgressIndicator`, `LoadingIndicator` / `ContainedLoadingIndicator`, stateful `Slider` & `RangeSlider`, and `HorizontalFloatingToolbar`
- **Media Engine**: [`youtubedl-android`](https://github.com/yausername/youtubedl-android) `0.18.1` (`library`, `ffmpeg`, `aria2c`) bundling **yt-dlp**, **CPython**, **QuickJS (`libqjs.so`)**, **FFmpeg 7.1.1**, and **aria2c**
- **Concurrency & DI**: Kotlin Coroutines & Flow, Hilt (`2.61` + KSP `2.3.16`)
- **Storage & Background Work**: Room (`2.8.5`), DataStore Preferences (`1.3.0`), WorkManager (`2.12.0`) with `FOREGROUND_SERVICE_DATA_SYNC`, Coil 3 (`3.7.0`)
- **Packaging**: `jniLibs.useLegacyPackaging = true` (extracts native binaries cleanly), per-ABI APK splits (`arm64-v8a`, `armeabi-v7a`)

```text
app/src/main/java/com/pulsedl/app/
├── core/
│   ├── database/     # Room entities, DAOs (DownloadTask, History, CommandTemplate)
│   ├── datastore/    # DataStore Preferences settings repository
│   ├── di/           # Hilt bindings (Database, WorkManager, Json)
│   ├── model/        # Domain models (MediaInfo, DownloadConfig, AppSettings, YtDlpError)
│   ├── storage/      # SAF & MediaStore exporter, cookies.txt & download-archive managers
│   ├── ui/           # MaterialExpressiveTheme, AMOLED palette, expressive components
│   ├── util/         # Formatters, FormatSelectionHelper, PlaylistRangeParser, NetscapeCookieFormatter
│   ├── worker/       # DownloadQueueCoordinator, DownloadWorker (FGS), notifications & actions
│   └── ytdlp/        # YtDlpEngine, YtDlpCommandBuilder, YtDlpOutputParser, YtDlpErrorMapper, LiveLogBus
├── feature/
│   ├── home/         # Input, Preview, FormatExplorer, Trimming, Subtitles, Playlist, SponsorBlock, Extras, YouTube Search
│   ├── queue/        # Download Manager screen, filter tabs, DownloadTaskCard, live log sheet
│   ├── commands/     # Custom raw yt-dlp arguments editor, saved templates, live console
│   ├── history/      # Searchable library, multi-select, re-download, file delete
│   └── settings/     # SAF folder, cookies import, WebView login, network/aria2c, themes, 12 languages, yt-dlp updater
└── navigation/       # Type-safe Compose Navigation routes
```

---

## Building from Source

### Prerequisites

- **JDK 21** (JDK 17+ required by AGP 9.5)
- **Android SDK Platform `37.1`** and **Build Tools `37.0.0`**

### Gradle Commands

```bash
# Run all unit tests
./gradlew testDebugUnitTest

# Build split Debug APKs (arm64-v8a & armeabi-v7a)
./gradlew assembleDebug

# Build split Release APKs with R8 shrinking (arm64-v8a & armeabi-v7a)
./gradlew assembleRelease

# Run Android Lint checks
./gradlew lintDebug
```

Generated split APKs are placed in:
- `app/build/outputs/apk/debug/app-arm64-v8a-debug.apk`
- `app/build/outputs/apk/debug/app-armeabi-v7a-debug.apk`
- `app/build/outputs/apk/release/app-arm64-v8a-release-unsigned.apk`
- `app/build/outputs/apk/release/app-armeabi-v7a-release-unsigned.apk`

---

## CI / GitHub Actions

The included workflow at [`.github/workflows/android-build.yml`](.github/workflows/android-build.yml) automatically runs unit tests, builds both `arm64-v8a` and `armeabi-v7a` Debug and Release APKs on every push/PR, and uploads them as workflow artifacts.

---

## License & Third-Party Notices

PulseDL is free software licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see [LICENSE](LICENSE) for full terms.

This application bundles and depends on the following open-source projects:

- [youtubedl-android](https://github.com/yausername/youtubedl-android) (GPL-3.0)
- [yt-dlp](https://github.com/yt-dlp/yt-dlp) (Unlicense)
- [FFmpeg](https://ffmpeg.org/) (GPL-3.0 / LGPL-2.1+)
- [aria2](https://aria2.github.io/) (GPL-2.0+)
- [QuickJS](https://bellard.org/quickjs/) (MIT)
