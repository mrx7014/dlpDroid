<div align="center">

<a href="https://github.com/mrx7014/PulseDL">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/banner-dark.jpg" />
    <source media="(prefers-color-scheme: light)" srcset="docs/assets/banner-light.jpg" />
    <img src="docs/assets/banner-light.jpg" alt="PulseDL — Material 3 Expressive Android GUI for yt-dlp" width="100%" />
  </picture>
</a>

<br />
<br />

<p>
  <strong>A modern, production-grade Android GUI for <code>yt-dlp</code></strong><br />
  Crafted 100% with Kotlin, Jetpack Compose, and <strong>Material 3 Expressive</strong> — powered by embedded QuickJS, FFmpeg, and aria2c.
</p>

<!-- Row 1: Primary Material 3 Expressive Tonal Pill Badges -->
<p>
  <a href="https://github.com/mrx7014/PulseDL/actions/workflows/android-build.yml">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/ci-actions-dark.svg" />
      <img src="docs/assets/badges/ci-actions-light.svg" alt="GitHub Actions: Split APKs CI" />
    </picture>
  </a>&nbsp;
  <a href="LICENSE">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/license-gpl3-dark.svg" />
      <img src="docs/assets/badges/license-gpl3-light.svg" alt="License: GPL-3.0" />
    </picture>
  </a>&nbsp;
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/android-minsdk-dark.svg" />
    <img src="docs/assets/badges/android-minsdk-light.svg" alt="Android 7.0+ (API 24)" />
  </picture>&nbsp;
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/android-targetsdk-dark.svg" />
    <img src="docs/assets/badges/android-targetsdk-light.svg" alt="Target SDK 37" />
  </picture>
</p>

<!-- Row 2: Tech Stack & Engine Material 3 Expressive Pill Badges -->
<p>
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/kotlin-dark.svg" />
    <img src="docs/assets/badges/kotlin-light.svg" alt="Kotlin 2.4" />
  </picture>&nbsp;
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/m3-expressive-dark.svg" />
    <img src="docs/assets/badges/m3-expressive-light.svg" alt="Material 3 Expressive 1.5" />
  </picture>&nbsp;
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/ytdlp-engine-dark.svg" />
    <img src="docs/assets/badges/ytdlp-engine-light.svg" alt="yt-dlp 0.18.1 + QuickJS" />
  </picture>
</p>

<!-- Row 3: Bundled Runtimes, Languages & ABIs -->
<p>
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/runtime-dark.svg" />
    <img src="docs/assets/badges/runtime-light.svg" alt="Bundled: FFmpeg + aria2c" />
  </picture>&nbsp;
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/languages-dark.svg" />
    <img src="docs/assets/badges/languages-light.svg" alt="Languages: 12 + Full RTL" />
  </picture>&nbsp;
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/abi-splits-dark.svg" />
    <img src="docs/assets/badges/abi-splits-light.svg" alt="ABIs: arm64-v8a · armeabi-v7a" />
  </picture>
</p>

<br />

<!-- Expressive Floating-Toolbar Style Quick Navigation Pills -->
<p>
  <a href="#features">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/nav-features-dark.svg" />
      <img src="docs/assets/badges/nav-features-light.svg" alt="Features" />
    </picture>
  </a>&nbsp;
  <a href="#material-3-expressive">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/nav-m3e-dark.svg" />
      <img src="docs/assets/badges/nav-m3e-light.svg" alt="M3 Expressive" />
    </picture>
  </a>&nbsp;
  <a href="#embedded-engine">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/nav-engine-dark.svg" />
      <img src="docs/assets/badges/nav-engine-light.svg" alt="Engine" />
    </picture>
  </a>&nbsp;
  <a href="#languages--rtl">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/nav-languages-dark.svg" />
      <img src="docs/assets/badges/nav-languages-light.svg" alt="12 Languages" />
    </picture>
  </a>&nbsp;
  <a href="#architecture">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/nav-arch-dark.svg" />
      <img src="docs/assets/badges/nav-arch-light.svg" alt="Architecture" />
    </picture>
  </a>&nbsp;
  <a href="#building-from-source">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/nav-build-dark.svg" />
      <img src="docs/assets/badges/nav-build-light.svg" alt="Build & APKs" />
    </picture>
  </a>
</p>

<br />

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/wavy-divider-dark.svg" />
  <img src="docs/assets/wavy-divider-light.svg" alt="" width="560" />
</picture>

</div>

<a id="features"></a>

## ✨ Features

PulseDL exposes the full power of **`yt-dlp`** through a tactile, single-activity Compose interface — designed for both one-tap downloads and power-user workflows.

| Category | Capabilities |
| :--- | :--- |
| 🔗 **Input & Discovery** | Paste URL, automatic **smart clipboard link detection**, **Android Share-Sheet** (`ACTION_SEND`) intent receiver, and **in-app YouTube search** (`ytsearch`) with one-tap inspect or instant background download. |
| 🔍 **Real Format Explorer** | Rich preview (thumbnail, title, channel, duration/live badge) plus **every real stream** displaying resolution up to **8K (4320p)**, `fps`, codec (`AV1`, `VP9`, `H.264`, `H.265`, `Opus`, `AAC`), **HDR badges** (`HDR10`, `HLG`, `Dolby Vision`), container, and exact or bitrate-estimated file size. |
| 🎬 **Video Downloads** | Quality presets up to 8K, container choice (`MP4`, `MKV`, `WebM`), preferred video codec (`Auto`, `H.264`, `VP9`, `AV1`), manual video + audio track pairing, and automatic FFmpeg muxing. |
| 🎵 **Audio Extraction** | Extract to `MP3`, `M4A`, `Opus`, `FLAC`, or `WAV` with bitrate selection (`Best`, `320k`–`64k`), embedded cover art thumbnail, and rich ID3/metadata tags. |
| ✂️ **Trimming & Chapters** | Stateful Material 3 `RangeSlider` synchronized with exact `HH:MM:SS` start/end fields (`--download-sections`), multiple trim sections, optional `--force-keyframes-at-cuts`, `--split-chapters`, and tap-to-add interactive chapter list. |
| 📑 **Playlists & Channels** | Select All / None / Invert, index range parser (e.g. `1-5, 8, 12-15`), **per-item quality override** (`Default`, `Best`, `4K`, `1080p`, `720p`, `480p`, `MP3`), and `--download-archive` duplicate protection. |
| 💬 **Subtitles** | Manual and auto-generated captions, searchable multi-language selector, automatic conversion to `SRT` (`--convert-subs srt`), and **Embed inside video** vs **Save separately** modes. |
| 🛡️ **SponsorBlock** | Mark as chapters (`--sponsorblock-mark`) or cut out (`--sponsorblock-remove`) across all 8 categories: `sponsor`, `selfpromo`, `interaction`, `intro`, `outro`, `preview`, `filler`, `music_offtopic`. |
| 🍪 **Auth & Power Extras** | Import `cookies.txt` or sign in via the built-in **In-App WebView Login** (auto-exports Netscape cookies), live streams (`--live-from-start`), HTTP/SOCKS5 proxy, rate limit (`--limit-rate`), **`aria2c` acceleration**, concurrent fragments (`-N`), retries, and custom filename templates (`-o`). |
| 💻 **Custom Commands** | Raw `yt-dlp` arguments editor with quick-insert flag chips, Room-persisted templates (plus 4 built-in presets), stop/cancel control, automatic output export, and a real-time monospace console. |
| 📥 **Background Queue** | Parallel queue (`1`–`4` concurrent jobs) powered by **WorkManager + `dataSync` Foreground Service** so downloads survive backgrounding, with live progress/speed/ETA, pause & `.part` resume (`--continue`), retry, notification actions, and a live per-task log sheet. |
| 📚 **Library & History** | Room-backed searchable library with Video/Audio filter, long-press multi-select, one-tap Open, Share, Re-download (restoring saved options), and Delete with optional file removal from device storage. |
| ⚙️ **Storage, Theme & Updater** | **SAF** folder picker or **MediaStore** (`Movies/PulseDL`, `Music/PulseDL`, `Downloads/PulseDL`), System/Light/Dark themes, **Dynamic Color**, **AMOLED pure black**, **12 languages + RTL**, and one-tap **yt-dlp** binary updates (`Stable` / `Nightly`). |

<div align="center">
  <br />
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/wavy-divider-dark.svg" />
    <img src="docs/assets/wavy-divider-light.svg" alt="" width="560" />
  </picture>
</div>

<a id="material-3-expressive"></a>

## 🎨 Material 3 Expressive

Built natively on **`androidx.compose.material3:1.5.0`** stable and **`compose-bom:2026.12.00`**:

| Expressive API | Where It Shines in PulseDL |
| :--- | :--- |
| `MaterialExpressiveTheme` + `MotionScheme.expressive()` | Spring-based spatial & effects motion curves across every screen, card, and transition |
| Connected `ToggleButton` & `FilledTonalToggleButton` Groups | Tactile shape-morphing segmented controls for Video/Audio mode, container, codec, SponsorBlock, subtitles, and theme |
| `SplitButtonLayout` | Primary Download split action with expandable quick menu (Quick Best Video, Quick MP3, Copy `yt-dlp` command) |
| `LinearWavyProgressIndicator` | Expressive animated wavy progress bars on active downloads, custom commands, and WebView page loading |
| `ContainedLoadingIndicator` & `LoadingIndicator` | Organic shape-morphing loaders during media analysis, YouTube search, and `yt-dlp` binary updates |
| Stateful `RangeSlider` & `Slider` | Frame-accurate trimming (`rememberRangeSliderState`) and queue/fragment/retry sliders (`rememberSliderState`) |
| `HorizontalFloatingToolbar` | Vibrant floating bottom navigation capsule with live active-download count badge |
| Dynamic Color & AMOLED Pure Black | Android 12+ Material You wallpaper palettes plus true `#000000` AMOLED dark theme |

<div align="center">
  <br />
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/wavy-divider-dark.svg" />
    <img src="docs/assets/wavy-divider-light.svg" alt="" width="560" />
  </picture>
</div>

<a id="embedded-engine"></a>

## ⚡ Embedded Native Engine

PulseDL bundles [`youtubedl-android`](https://github.com/yausername/youtubedl-android) **`0.18.1`** with `jniLibs.useLegacyPackaging = true` so every native binary extracts cleanly on Android 7.0+ (`minSdk 24`):

| Module | Packaged Binaries | Purpose |
| :--- | :--- | :--- |
| `library` | `libpython.so` · `libqjs.so` (**QuickJS**) · `yt-dlp` | Core extraction and modern YouTube JS runtime / n-challenge solver |
| `ffmpeg` | `libffmpeg.so` · `libffprobe.so` (**FFmpeg 7.1.1**) | Merging video + audio, transcoding audio, keyframe-accurate cuts, embedding thumbnails/metadata/chapters |
| `aria2c` | `libaria2c.so` (**aria2 1.37**) | Optional 16-connection external download accelerator |

> All `yt-dlp`, FFmpeg, aria2c, Room, and SAF/MediaStore operations run off the main thread on `Dispatchers.IO`, with `YtDlpErrorMapper` translating raw stderr into clear, localized user feedback.

<div align="center">
  <br />
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/wavy-divider-dark.svg" />
    <img src="docs/assets/wavy-divider-light.svg" alt="" width="560" />
  </picture>
</div>

<a id="languages--rtl"></a>

## 🌍 Languages & RTL

Instant in-app per-app language switching via `AppCompatDelegate.setApplicationLocales` and Android's auto-generated `localeConfig` across **12 languages** (279 strings each, 100% key parity):

| Language | Native Name | Tag | Direction | | Language | Native Name | Tag | Direction |
| :--- | :--- | :---: | :---: | :---: | :--- | :--- | :---: | :---: |
| English | English | `en` | LTR | | Indonesian | Bahasa Indonesia | `id` | LTR |
| Arabic | العربية | `ar` | **RTL** | | Hindi | हिन्दी | `hi` | LTR |
| French | Français | `fr` | LTR | | German | Deutsch | `de` | LTR |
| Chinese (Simplified) | 简体中文 | `zh-CN` | LTR | | Portuguese | Português | `pt` | LTR |
| Spanish | Español | `es` | LTR | | Russian | Русский | `ru` | LTR |
| Thai | ไทย | `th` | LTR | | Turkish | Türkçe | `tr` | LTR |

<div align="center">
  <br />
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/wavy-divider-dark.svg" />
    <img src="docs/assets/wavy-divider-light.svg" alt="" width="560" />
  </picture>
</div>

<a id="architecture"></a>

## 🏗️ Architecture

PulseDL implements **MVVM + Unidirectional Data Flow (UDF)** with Hilt DI, Kotlin Coroutines & Flow, Room, DataStore Preferences, and WorkManager:

```mermaid
flowchart LR
    UI["Jetpack Compose UI\n(Material 3 Expressive)"] --> VM["Hilt ViewModels\n(UDF StateFlow / Events)"]
    VM --> COORD["DownloadQueueCoordinator\n(Parallel Slot Scheduler)"]
    COORD --> WM["WorkManager + DownloadWorker\n(FOREGROUND_SERVICE_DATA_SYNC)"]
    WM --> ENGINE["YtDlpEngine\n(QuickJS · FFmpeg · aria2c)"]
    ENGINE --> LOG["LiveLogBus\n(Real-time Stream)"]
    WM --> EXPORT["OutputFileExporter\n(SAF · MediaStore)"]
    WM --> DB["Room Database\n(Tasks · History · Templates)"]
    VM --> DS["DataStore Preferences\n(Settings · Defaults)"]
    LOG --> UI
    DB --> VM
    DS --> VM
```

<details>
<summary>📂 <strong>Explore Project Structure</strong></summary>

```text
app/src/main/java/com/pulsedl/app/
├── core/
│   ├── database/     # Room entities & DAOs (DownloadTask, History, CommandTemplate)
│   ├── datastore/    # DataStore Preferences repository
│   ├── di/           # Hilt modules (Database, WorkManager, Json)
│   ├── model/        # MediaInfo, MediaFormat, DownloadConfig, AppSettings, YtDlpError
│   ├── storage/      # OutputFileExporter (SAF/MediaStore), CookieManagerStore, DownloadArchiveManager
│   ├── ui/           # PulseDlTheme (MaterialExpressiveTheme + AMOLED), ExpressiveComponents
│   ├── util/         # Formatters, FormatSelectionHelper, PlaylistRangeParser, NetscapeCookieFormatter
│   ├── worker/       # DownloadQueueCoordinator, DownloadWorker (FGS), DownloadNotificationManager
│   └── ytdlp/        # YtDlpEngine, YtDlpCommandBuilder, YtDlpOutputParser, YtDlpErrorMapper, LiveLogBus
├── feature/
│   ├── home/         # HomeScreen, FormatExplorer, Trimming, Subtitles, Playlist, SponsorBlock, Extras, YouTubeSearch
│   ├── queue/        # QueueScreen, DownloadTaskCard, LiveLogBottomSheet
│   ├── commands/     # CustomCommandsScreen, Room Templates, Live Console
│   ├── history/      # HistoryScreen (Search, Multi-Select, Re-Download, Storage Delete)
│   └── settings/     # SettingsScreen, WebViewLoginScreen (Netscape cookies capture)
└── navigation/       # Type-safe Compose Navigation routes
```

</details>

<div align="center">
  <br />
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/wavy-divider-dark.svg" />
    <img src="docs/assets/wavy-divider-light.svg" alt="" width="560" />
  </picture>
</div>

<a id="building-from-source"></a>

## 🛠️ Building from Source

### Prerequisites

- **JDK 21** (JDK 17+ required by AGP `9.5.3`)
- **Android SDK Platform `37.1`** and **Build Tools `37.0.0`**

### Gradle Commands

```bash
# Clone the repository
git clone https://github.com/mrx7014/PulseDL.git
cd PulseDL

# Run unit tests (22 tests)
./gradlew testDebugUnitTest

# Build per-ABI Debug APKs (arm64-v8a & armeabi-v7a)
./gradlew assembleDebug

# Build R8-minified Release APKs (arm64-v8a & armeabi-v7a)
./gradlew assembleRelease

# Run Android Lint
./gradlew lintDebug
```

### ABI Split Outputs

| ABI | Target Devices | Debug APK | Release APK (R8 Minified) |
| :--- | :--- | :--- | :--- |
| **`arm64-v8a`** | Modern 64-bit Android devices *(recommended)* | `app/build/outputs/apk/debug/app-arm64-v8a-debug.apk` | `app/build/outputs/apk/release/app-arm64-v8a-release-unsigned.apk` |
| **`armeabi-v7a`** | Legacy 32-bit ARM Android devices | `app/build/outputs/apk/debug/app-armeabi-v7a-debug.apk` | `app/build/outputs/apk/release/app-armeabi-v7a-release-unsigned.apk` |

### Continuous Integration

Every push and pull request runs [`.github/workflows/android-build.yml`](.github/workflows/android-build.yml), executing all unit tests, assembling both Debug and R8-minified Release APKs for `arm64-v8a` and `armeabi-v7a`, and uploading them as downloadable GitHub Actions artifacts (`pulsedl-debug-apks` and `pulsedl-release-apks`).

<div align="center">
  <br />
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/wavy-divider-dark.svg" />
    <img src="docs/assets/wavy-divider-light.svg" alt="" width="560" />
  </picture>
</div>

## 🤝 Contributing

Contributions, translations, bug reports, and feature ideas are welcome!

1. Fork the repository and create a branch (`git checkout -b feat/your-feature`).
2. Keep all `yt-dlp`, FFmpeg, network, and storage operations strictly off the main thread.
3. Run `./gradlew testDebugUnitTest assembleDebug` before opening a Pull Request.

## ⚖️ License & Third-Party Notices

PulseDL is free and open-source software licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see [LICENSE](LICENSE) for full details.

- [**youtubedl-android**](https://github.com/yausername/youtubedl-android) — GPL-3.0
- [**yt-dlp**](https://github.com/yt-dlp/yt-dlp) — Unlicense
- [**FFmpeg**](https://ffmpeg.org/) — GPL-3.0 / LGPL-2.1+
- [**aria2**](https://aria2.github.io/) — GPL-2.0+
- [**QuickJS**](https://bellard.org/quickjs/) — MIT
- [**Coil**](https://coil-kt.github.io/coil/) & [**Jetpack Compose**](https://developer.android.com/compose) — Apache-2.0

<div align="center">
  <br />
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/wavy-divider-dark.svg" />
    <img src="docs/assets/wavy-divider-light.svg" alt="" width="360" />
  </picture>
  <br />
  <sub>Crafted with Kotlin, Jetpack Compose & Material 3 Expressive</sub>
</div>
