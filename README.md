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
  <strong>A modern, open-source Android GUI for <code>yt-dlp</code></strong><br />
  Built 100% with Kotlin, Jetpack Compose, and Material 3 Expressive — with bundled QuickJS, FFmpeg, and aria2c.
</p>

<!-- Single balanced row of Material 3 Expressive tonal pill badges -->
<p>
  <a href="https://github.com/mrx7014/PulseDL/actions/workflows/android-build.yml">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/download-dark.svg" />
      <img src="docs/assets/badges/download-light.svg" alt="Download APK" />
    </picture>
  </a>&nbsp;
  <a href="https://github.com/mrx7014/PulseDL/releases">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/version-dark.svg" />
      <img src="docs/assets/badges/version-light.svg" alt="Version v1.0.0" />
    </picture>
  </a>&nbsp;
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/kotlin-dark.svg" />
    <img src="docs/assets/badges/kotlin-light.svg" alt="Kotlin" />
  </picture>&nbsp;
  <a href="LICENSE">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/license-dark.svg" />
      <img src="docs/assets/badges/license-light.svg" alt="License GPL-3.0" />
    </picture>
  </a>&nbsp;
  <a href="https://github.com/yt-dlp/yt-dlp">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/ytdlp-dark.svg" />
      <img src="docs/assets/badges/ytdlp-light.svg" alt="Powered by yt-dlp" />
    </picture>
  </a>
</p>

<!-- Row 2: Balanced Material 3 Expressive Outlined Assist Chips (26px) -->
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
  <a href="#languages">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/nav-languages-dark.svg" />
      <img src="docs/assets/badges/nav-languages-light.svg" alt="Languages" />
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
      <img src="docs/assets/badges/nav-build-light.svg" alt="Build" />
    </picture>
  </a>&nbsp;
  <a href="#license">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/nav-license-dark.svg" />
      <img src="docs/assets/badges/nav-license-light.svg" alt="License" />
    </picture>
  </a>
</p>

<br />

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/wavy-divider-dark.svg" />
  <img src="docs/assets/wavy-divider-light.svg" alt="" width="340" />
</picture>

</div>

<a id="features"></a>

## ✨ Features

| | Capability | Details |
| :---: | :--- | :--- |
| 🔗 | **Input & Discovery** | URL paste, smart clipboard detection, Android Share-Sheet (`ACTION_SEND`), and **in-app YouTube search** (`ytsearch`). |
| 🔍 | **Real Format Explorer** | Full media preview plus every real format with resolution up to **8K (4320p)**, `fps`, codec (`AV1`, `VP9`, `H.264`, `H.265`, `Opus`, `AAC`), **HDR** badges, and exact/estimated size. |
| 🎬 | **Video & Audio** | Video containers (`MP4`, `MKV`, `WebM`) with codec preference and FFmpeg muxing; audio extraction (`MP3`, `M4A`, `Opus`, `FLAC`, `WAV`) with bitrate choice, cover art, and metadata. |
| ✂️ | **Trimming & Chapters** | Stateful `RangeSlider` synced with `HH:MM:SS` fields (`--download-sections`), multiple cuts, `--force-keyframes-at-cuts`, `--split-chapters`, and interactive chapter picker. |
| 📑 | **Playlists & Channels** | Bulk selection, index ranges (`1-5, 8, 12-15`), **per-item quality override**, and `--download-archive` duplicate skipping. |
| 💬 | **Subtitles** | Manual & auto-generated captions, searchable multi-language picker, `SRT` conversion, and embed vs. save separately. |
| 🛡️ | **SponsorBlock** | Mark chapters or remove segments across all 8 categories (`sponsor`, `selfpromo`, `interaction`, `intro`, `outro`, `preview`, `filler`, `music_offtopic`). |
| 🍪 | **Cookies & Extras** | `cookies.txt` import, **in-app WebView login** (auto-exports Netscape cookies), `--live-from-start`, proxy, rate limit, `aria2c`, concurrent fragments (`-N`), retries, and `-o` templates. |
| 💻 | **Custom Commands** | Raw `yt-dlp` arguments editor, quick-insert flags, Room-persisted templates, stop control, automatic file export, and a real-time monospace console. |
| 📥 | **Queue & History** | Parallel WorkManager + `dataSync` foreground service (`1–4` jobs), pause & `.part` resume (`--continue`), live yt-dlp log sheet, and searchable Room library with open/share/re-download/delete. |
| ⚙️ | **Storage & Updater** | **SAF** folder picker or **MediaStore**, Dynamic Color, **AMOLED pure black**, **12 languages + RTL**, and in-app `yt-dlp` updates (`Stable` / `Nightly`). |

<div align="center">
  <br />
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/wavy-divider-dark.svg" />
    <img src="docs/assets/wavy-divider-light.svg" alt="" width="340" />
  </picture>
</div>

<a id="material-3-expressive"></a>

## 🎨 Material 3 Expressive

Built on **`androidx.compose.material3:1.5.0`** stable and **`compose-bom:2026.12.00`**:

- **`MaterialExpressiveTheme` & `MotionScheme.expressive()`** — spring-driven motion specs across screens and cards
- **Connected `ToggleButton` Groups** — shape-morphing segmented selectors for mode, container, codec, SponsorBlock, and theme
- **`SplitButtonLayout`** — primary download action paired with an expandable quick-actions menu
- **`LinearWavyProgressIndicator`** — expressive wavy progress on active downloads, custom commands, and WebView loads
- **`ContainedLoadingIndicator` & `LoadingIndicator`** — morphing loaders for media inspection, search, and binary updates
- **Stateful `RangeSlider` & `Slider`** — `rememberRangeSliderState` trimming and `rememberSliderState` tuning controls
- **`HorizontalFloatingToolbar`** — floating bottom navigation pill with live active-download count badge
- **Dynamic Color & AMOLED Black** — Android 12+ Material You palettes plus pure `#000000` dark theme

<div align="center">
  <br />
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/wavy-divider-dark.svg" />
    <img src="docs/assets/wavy-divider-light.svg" alt="" width="340" />
  </picture>
</div>

<a id="languages"></a>

## 🌍 Languages & RTL

Instant per-app language switching via `AppCompatDelegate` + `localeConfig` across **12 languages** (279 strings, 100% key parity):

| Language | Native | Tag | | Language | Native | Tag |
| :--- | :--- | :---: | :---: | :--- | :--- | :---: |
| English | English | `en` | | Indonesian | Bahasa Indonesia | `id` |
| Arabic *(RTL)* | العربية | `ar` | | Hindi | हिन्दी | `hi` |
| French | Français | `fr` | | German | Deutsch | `de` |
| Chinese (Simplified) | 简体中文 | `zh-CN` | | Portuguese | Português | `pt` |
| Spanish | Español | `es` | | Russian | Русский | `ru` |
| Thai | ไทย | `th` | | Turkish | Türkçe | `tr` |

<div align="center">
  <br />
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/wavy-divider-dark.svg" />
    <img src="docs/assets/wavy-divider-light.svg" alt="" width="340" />
  </picture>
</div>

<a id="architecture"></a>

## 🏗️ Architecture & Engine

**MVVM + Unidirectional Data Flow (UDF)** with Hilt, Room, DataStore Preferences, WorkManager (`FOREGROUND_SERVICE_DATA_SYNC`), Coil 3, and [`youtubedl-android`](https://github.com/yausername/youtubedl-android) `0.18.1` (`libpython.so`, **QuickJS `libqjs.so`**, **FFmpeg 7.1.1**, **aria2c**) packaged with `useLegacyPackaging = true`.

```mermaid
flowchart LR
    UI["Jetpack Compose UI\n(Material 3 Expressive)"] --> VM["Hilt ViewModels\n(StateFlow UDF)"]
    VM --> COORD["DownloadQueueCoordinator"]
    COORD --> WM["WorkManager\n(dataSync FGS)"]
    WM --> ENGINE["YtDlpEngine\n(QuickJS · FFmpeg · aria2c)"]
    WM --> EXPORT["OutputFileExporter\n(SAF · MediaStore)"]
    WM --> DB["Room Database"]
    ENGINE --> LOG["LiveLogBus"] --> UI
    DB --> VM
```

<details>
<summary>📂 <strong>Project Structure</strong></summary>

```text
app/src/main/java/com/pulsedl/app/
├── core/
│   ├── database/     # Room entities & DAOs (DownloadTask, History, CommandTemplate)
│   ├── datastore/    # DataStore Preferences repository
│   ├── di/           # Hilt bindings
│   ├── model/        # MediaInfo, MediaFormat, DownloadConfig, AppSettings, YtDlpError
│   ├── storage/      # OutputFileExporter (SAF/MediaStore), CookieManagerStore, DownloadArchiveManager
│   ├── ui/           # PulseDlTheme (MaterialExpressiveTheme + AMOLED), ExpressiveComponents
│   ├── util/         # Formatters, FormatSelectionHelper, PlaylistRangeParser, NetscapeCookieFormatter
│   ├── worker/       # DownloadQueueCoordinator, DownloadWorker (FGS), DownloadNotificationManager
│   └── ytdlp/        # YtDlpEngine, YtDlpCommandBuilder, YtDlpOutputParser, YtDlpErrorMapper, LiveLogBus
├── feature/
│   ├── home/         # HomeScreen, FormatExplorer, Trimming, Subtitles, Playlist, SponsorBlock, Extras, YouTubeSearch
│   ├── queue/        # QueueScreen, DownloadTaskCard, LiveLogBottomSheet
│   ├── commands/     # CustomCommandsScreen, Saved Templates, Live Console
│   ├── history/      # HistoryScreen (Search, Multi-Select, Re-Download, Storage Delete)
│   └── settings/     # SettingsScreen, WebViewLoginScreen
└── navigation/       # Type-safe Compose Navigation routes
```

</details>

<div align="center">
  <br />
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/wavy-divider-dark.svg" />
    <img src="docs/assets/wavy-divider-light.svg" alt="" width="340" />
  </picture>
</div>

<a id="building-from-source"></a>

## 🛠️ Building from Source

Requires **JDK 21** and Android SDK **`platforms;android-37.1`** + **`build-tools;37.0.0`** (`minSdk 24`, `targetSdk 37`).

```bash
git clone https://github.com/mrx7014/PulseDL.git
cd PulseDL

./gradlew testDebugUnitTest   # Run unit tests (22 tests)
./gradlew assembleDebug       # Build split Debug APKs (arm64-v8a & armeabi-v7a)
./gradlew assembleRelease     # Build R8-minified Release APKs (arm64-v8a & armeabi-v7a)
```

Split APKs are generated under `app/build/outputs/apk/<buildType>/` and automatically uploaded on every push via [`.github/workflows/android-build.yml`](.github/workflows/android-build.yml).

<div align="center">
  <br />
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/wavy-divider-dark.svg" />
    <img src="docs/assets/wavy-divider-light.svg" alt="" width="340" />
  </picture>
</div>

<a id="license"></a>

## ⚖️ License

Licensed under **GNU GPL-3.0** — see [LICENSE](LICENSE).

Built with open-source software: [**youtubedl-android**](https://github.com/yausername/youtubedl-android) (GPL-3.0) · [**yt-dlp**](https://github.com/yt-dlp/yt-dlp) (Unlicense) · [**FFmpeg**](https://ffmpeg.org/) (GPL-3.0) · [**aria2**](https://aria2.github.io/) (GPL-2.0+) · [**QuickJS**](https://bellard.org/quickjs/) (MIT).
