<div align="center">

<a href="https://github.com/mrx7014/PulseDL">
  <img src="docs/assets/banner.jpg" alt="PulseDL — Material 3 Expressive Android GUI for yt-dlp" width="100%" />
</a>

<br />

<h1>PulseDL</h1>

<p>
  <strong>A modern, production-grade Android GUI for <code>yt-dlp</code></strong><br />
  Built 100% with Kotlin, Jetpack Compose, and Material 3 Expressive — powered by embedded QuickJS, FFmpeg, and aria2c.
</p>

<!-- Status & Metadata Badges -->
<p>
  <a href="https://github.com/mrx7014/PulseDL/actions/workflows/android-build.yml">
    <img src="https://github.com/mrx7014/PulseDL/actions/workflows/android-build.yml/badge.svg" alt="CI Build" height="28" />
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-GPL--3.0-blue?style=for-the-badge&logo=gnu&logoColor=white" alt="GPL-3.0 License" />
  </a>
  <img src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Min SDK 24" />
  <img src="https://img.shields.io/badge/Target%20SDK-37-1B5E20?style=for-the-badge&logo=android&logoColor=white" alt="Target SDK 37" />
</p>

<!-- Tech Stack & Capabilities Badges -->
<p>
  <img src="https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203%20Expressive%201.5-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose Material 3 Expressive" />
  <img src="https://img.shields.io/badge/yt--dlp-youtubedl--android%200.18.1-FF0000?style=flat-square&logo=youtube&logoColor=white" alt="yt-dlp Engine" />
  <img src="https://img.shields.io/badge/Runtime-QuickJS%20%2B%20FFmpeg%20%2B%20aria2c-008080?style=flat-square&logo=ffmpeg&logoColor=white" alt="QuickJS FFmpeg aria2c" />
  <img src="https://img.shields.io/badge/ABI%20Splits-arm64--v8a%20%7C%20armeabi--v7a-37474F?style=flat-square" alt="ABI Splits" />
  <img src="https://img.shields.io/badge/Languages-12%20%2B%20Full%20RTL-6750A4?style=flat-square" alt="12 Languages + RTL" />
</p>

<!-- Quick Navigation -->
<p>
  <a href="#features">✨ Features</a> &nbsp;•&nbsp;
  <a href="#material-3-expressive">🎨 Material 3 Expressive</a> &nbsp;•&nbsp;
  <a href="#embedded-engine">⚡ Engine</a> &nbsp;•&nbsp;
  <a href="#languages--rtl">🌍 Languages</a> &nbsp;•&nbsp;
  <a href="#architecture">🏗️ Architecture</a> &nbsp;•&nbsp;
  <a href="#building-from-source">🛠️ Build</a> &nbsp;•&nbsp;
  <a href="#license--third-party-notices">⚖️ License</a>
</p>

</div>

---

## ✨ Features

PulseDL wraps the full power of **yt-dlp** inside a responsive, single-activity Compose interface without hiding advanced controls.

| Category | What's Included |
| :--- | :--- |
| 🔗 **Input & Discovery** | Paste URL, automatic **smart clipboard link detection**, **Android Share-Sheet** (`ACTION_SEND`) receiver, and **in-app YouTube search** (`ytsearch`) with one-tap inspect or instant download. |
| 🔍 **Real Format Explorer** | Rich preview (thumbnail, title, channel, duration/live badge) plus **every real stream** showing resolution up to **8K (4320p)**, `fps`, codec (`AV1`, `VP9`, `H.264`, `H.265`, `Opus`, `AAC`), **HDR badges** (`HDR10`, `HLG`, `Dolby Vision`), container, and exact or bitrate-estimated file size. |
| 🎬 **Video Downloads** | Quality selector up to 8K, container choice (`MP4`, `MKV`, `WebM`), preferred video codec (`Auto`, `H.264`, `VP9`, `AV1`), manual video + audio pairing, and automatic FFmpeg muxing. |
| 🎵 **Audio Extraction** | Extract to `MP3`, `M4A`, `Opus`, `FLAC`, or `WAV` with bitrate selection (`Best`, `320k`–`64k`), embedded cover art thumbnails, and ID3/metadata tags. |
| ✂️ **Trimming & Chapters** | Stateful Material 3 `RangeSlider` synchronized with exact `HH:MM:SS` fields (`--download-sections`), multiple trim segments, optional `--force-keyframes-at-cuts`, `--split-chapters`, and tap-to-add interactive chapter list. |
| 📑 **Playlists & Channels** | Select All / None / Invert, yt-dlp index range parser (e.g. `1-5, 8, 12-15`), **per-item quality override** (`Default`, `Best`, `4K`, `1080p`, `720p`, `480p`, `MP3`), and `--download-archive` duplicate protection. |
| 💬 **Subtitles** | Manual and auto-generated captions, searchable multi-language picker, automatic conversion to `SRT` (`--convert-subs srt`), and **Embed inside video** vs **Save separately** modes. |
| 🛡️ **SponsorBlock** | Mark as chapters (`--sponsorblock-mark`) or cut out (`--sponsorblock-remove`) across all 8 categories: `sponsor`, `selfpromo`, `interaction`, `intro`, `outro`, `preview`, `filler`, `music_offtopic`. |
| 🍪 **Auth & Power Options** | Import `cookies.txt` or use the built-in **In-App WebView Login** (auto-exports Netscape cookies), live stream downloads (`--live-from-start`), HTTP/SOCKS5 proxy, rate limit (`--limit-rate`), **`aria2c` acceleration**, concurrent fragments (`-N`), retries, and custom filename templates (`-o`). |
| 💻 **Custom Commands** | Full raw `yt-dlp` arguments editor with quick-insert flag chips, Room-persisted saved templates (with built-in presets), stop/cancel button, automatic output file export, and a real-time monospace console. |
| 📥 **Background Queue** | Parallel queue (`1`–`4` concurrent jobs) powered by **WorkManager + `dataSync` Foreground Service** so downloads survive backgrounding, with live progress/speed/ETA, pause & `.part` resume (`--continue`), retry, notification actions, and a live per-task log sheet. |
| 📚 **Library & History** | Room-backed searchable history with Video/Audio filter, long-press multi-select, one-tap Open, Share, Re-download (restoring saved options), and Delete with optional removal from device storage. |
| ⚙️ **Storage, Theme & Updater** | **SAF** folder picker or **MediaStore** (`Movies/PulseDL`, `Music/PulseDL`, `Downloads/PulseDL`), System/Light/Dark themes, **Dynamic Color**, **AMOLED pure black**, **12 languages + RTL**, and one-tap **yt-dlp** binary updates (`Stable` / `Nightly`). |

---

## 🎨 Material 3 Expressive

Built with `androidx.compose.material3:1.5.0` stable and `compose-bom:2026.12.00`:

| Component / Token | Usage in PulseDL |
| :--- | :--- |
| `MaterialExpressiveTheme` & `MotionScheme.expressive()` | Spring-driven spatial & effects transitions across every screen and animated card |
| Connected `ToggleButton` Groups | Shape-morphing segmented selectors for Video/Audio mode, container, codec, SponsorBlock, subtitles, and theme |
| `SplitButtonLayout` | Primary Download button with expandable quick-action menu (Quick Best Video, Quick MP3, Copy `yt-dlp` Command) |
| `LinearWavyProgressIndicator` | Animated wavy progress bars on active downloads, custom command execution, and WebView page loads |
| `ContainedLoadingIndicator` & `LoadingIndicator` | Expressive morphing loaders during media inspection, YouTube search, and `yt-dlp` binary updates |
| Stateful `RangeSlider` & `Slider` | Frame-accurate trimming (`rememberRangeSliderState`) and parallel/fragment/retry controls (`rememberSliderState`) |
| `HorizontalFloatingToolbar` | Vibrant floating bottom navigation pill with live active-download badge |
| Dynamic Color & AMOLED Black | Android 12+ Material You wallpaper palettes plus true `#000000` dark surface mode |

---

## ⚡ Embedded Engine

PulseDL bundles [`youtubedl-android`](https://github.com/yausername/youtubedl-android) **`0.18.1`** with `jniLibs.useLegacyPackaging = true` so every native binary extracts cleanly on Android 7.0+ (`minSdk 24`):

| Native Module | Binary / Runtime | Role |
| :--- | :--- | :--- |
| `library` | `libpython.so` + `libqjs.so` (**QuickJS**) + `yt-dlp` | Core media extraction & modern YouTube JS signature/n-challenge execution |
| `ffmpeg` | `libffmpeg.so` + `libffprobe.so` (**FFmpeg 7.1.1**) | Stream muxing, audio transcoding, frame-accurate trimming, metadata/cover embedding |
| `aria2c` | `libaria2c.so` (**aria2 1.37**) | Optional 16-connection accelerated external downloader |

All engine invocations, FFmpeg jobs, Room writes, and SAF/MediaStore exports execute strictly off the main thread on `Dispatchers.IO`, with structured error mapping (`YtDlpErrorMapper`) translating raw `yt-dlp` stderr into clear, localized guidance.

---

## 🌍 Languages & RTL

Instant in-app per-app language switching via `AppCompatDelegate.setApplicationLocales` and Android's auto-generated `localeConfig` across **12 languages** (279 strings, 100% key parity):

| Language | Native Name | Locale Tag | Layout |
| :--- | :--- | :---: | :---: |
| English | English | `en` | LTR |
| Arabic | العربية | `ar` | **RTL** |
| French | Français | `fr` | LTR |
| Chinese (Simplified) | 简体中文 | `zh-CN` | LTR |
| Spanish | Español | `es` | LTR |
| Thai | ไทย | `th` | LTR |
| Indonesian | Bahasa Indonesia | `id` (`values-in`) | LTR |
| Hindi | हिन्दी | `hi` | LTR |
| German | Deutsch | `de` | LTR |
| Portuguese | Português | `pt` | LTR |
| Russian | Русский | `ru` | LTR |
| Turkish | Türkçe | `tr` | LTR |

---

## 🏗️ Architecture

PulseDL uses **MVVM + Unidirectional Data Flow (UDF)** with Hilt DI, Kotlin Coroutines/Flow, Room, DataStore Preferences, and WorkManager:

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

---

## 🛠️ Building from Source

### Prerequisites

- **JDK 21** (JDK 17+ required by AGP `9.5.3`)
- **Android SDK Platform `37.1`** and **Build Tools `37.0.0`**

### Commands

```bash
# Clone the repository
git clone https://github.com/mrx7014/PulseDL.git
cd PulseDL

# Run unit test suite (22 tests)
./gradlew testDebugUnitTest

# Build per-ABI Debug APKs (arm64-v8a & armeabi-v7a)
./gradlew assembleDebug

# Build R8-minified Release APKs (arm64-v8a & armeabi-v7a)
./gradlew assembleRelease

# Run Android Lint checks
./gradlew lintDebug
```

### ABI Split Outputs

| ABI | Architecture | Debug Output | Release Output (R8 Minified) |
| :--- | :--- | :--- | :--- |
| **`arm64-v8a`** | Modern 64-bit Android devices (recommended) | `app/build/outputs/apk/debug/app-arm64-v8a-debug.apk` | `app/build/outputs/apk/release/app-arm64-v8a-release-unsigned.apk` |
| **`armeabi-v7a`** | Legacy 32-bit ARM Android devices | `app/build/outputs/apk/debug/app-armeabi-v7a-debug.apk` | `app/build/outputs/apk/release/app-armeabi-v7a-release-unsigned.apk` |

### GitHub Actions CI

Every push and pull request triggers [`.github/workflows/android-build.yml`](.github/workflows/android-build.yml), which executes unit tests, builds both `arm64-v8a` and `armeabi-v7a` Debug & Release APKs, and uploads them as downloadable artifacts (`pulsedl-debug-apks` and `pulsedl-release-apks`).

---

## 🤝 Contributing

Contributions, bug reports, translations, and feature suggestions are welcome!

1. Fork the repository and create a feature branch (`git checkout -b feat/your-feature`).
2. Keep all network, `yt-dlp`, FFmpeg, and storage I/O strictly off the main thread.
3. Run `./gradlew testDebugUnitTest assembleDebug` before opening a Pull Request.

---

## ⚖️ License & Third-Party Notices

PulseDL is free and open-source software licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see [LICENSE](LICENSE) for full terms.

### Powered By Open Source

- [**youtubedl-android**](https://github.com/yausername/youtubedl-android) — GPL-3.0
- [**yt-dlp**](https://github.com/yt-dlp/yt-dlp) — Unlicense
- [**FFmpeg**](https://ffmpeg.org/) — GPL-3.0 / LGPL-2.1+
- [**aria2**](https://aria2.github.io/) — GPL-2.0+
- [**QuickJS**](https://bellard.org/quickjs/) — MIT
- [**Coil**](https://coil-kt.github.io/coil/) & [**Jetpack Compose**](https://developer.android.com/compose) — Apache-2.0

<div align="center">
  <br />
  <sub>Made with ❤️ using Kotlin, Jetpack Compose & Material 3 Expressive &nbsp;•&nbsp; <a href="#pulsedl">Back to top ↑</a></sub>
</div>
