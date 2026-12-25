<div align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/assets/banner-dark.jpg">
    <img alt="PulseDL — Android GUI for yt-dlp" src="docs/assets/banner-light.jpg" width="100%">
  </picture>

  <h3>A modern, open-source Android GUI for yt-dlp with QuickJS, FFmpeg, and aria2c built in.</h3>

  <p>
  <a href="https://github.com/mrx7014/PulseDL/releases"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/pill/get-github-dark.svg"><img alt="Get it on GitHub" src="docs/assets/badges/pill/get-github-light.svg" height="56"></picture></a>
  <a href="https://github.com/mrx7014/PulseDL/actions/workflows/android-build.yml"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/pill/get-actions-dark.svg"><img alt="Latest Actions APKs" src="docs/assets/badges/pill/get-actions-light.svg" height="56"></picture></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/mrx7014/PulseDL/"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/pill/get-obtainium-dark.svg"><img alt="Auto-updates on Obtainium" src="docs/assets/badges/pill/get-obtainium-light.svg" height="56"></picture></a>
  </p>
  <p>
  <picture><source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/split/android-dark.svg"><img alt="Android 7.0+" src="docs/assets/badges/split/android-light.svg" height="32"></picture>
  <a href="https://github.com/mrx7014/PulseDL/releases"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/split/version-dark.svg"><img alt="Version v1.0.0" src="docs/assets/badges/split/version-light.svg" height="32"></picture></a>
  <picture><source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/split/language-dark.svg"><img alt="Language: Kotlin" src="docs/assets/badges/split/language-light.svg" height="32"></picture>
  <a href="LICENSE"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/split/license-dark.svg"><img alt="License: GPL-3.0" src="docs/assets/badges/split/license-light.svg" height="32"></picture></a>
  <a href="https://github.com/yt-dlp/yt-dlp"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/split/engine-dark.svg"><img alt="Engine: yt-dlp" src="docs/assets/badges/split/engine-light.svg" height="32"></picture></a>
  </p>

  <p>
    PulseDL brings the complete power of <code>yt-dlp</code> to Android in a single-activity Jetpack Compose app.<br>
    Everything runs locally on your device — no cloud servers, no ads, no tracking.
  </p>

  <p>
    <a href="#download"><b>Download APK</b></a> ·
    <a href="#features"><b>Features</b></a> ·
    <a href="#building-from-source"><b>Build</b></a> ·
    <a href="#languages"><b>Languages</b></a> ·
    <a href="#license"><b>License</b></a>
  </p>
</div>

---

## Why PulseDL?

Running `yt-dlp` on Android usually means juggling Termux scripts, missing JavaScript runtimes, broken background jobs, or simplified downloaders that hide format selection, trimming, subtitles, and custom flags.

PulseDL puts the entire `yt-dlp` toolchain directly on your phone — with **QuickJS**, **FFmpeg 7.1**, and **aria2c** bundled inside the APK — wrapped in a responsive Material 3 interface backed by WorkManager so downloads keep running reliably in the background.

---

## Features

### Input & Format Inspection
- Paste any URL, detect links automatically from the clipboard, or share straight from any app via the Android Share-Sheet
- Built-in **YouTube search** (`ytsearch`) with one-tap inspect or instant background download
- Rich media preview showing thumbnail, title, channel, duration, and live status
- Full **real format explorer** displaying resolution up to **8K (4320p)**, frame rate (`fps`), video/audio codecs (`AV1`, `VP9`, `H.264`, `H.265`, `Opus`, `AAC`), **HDR** tags, and exact or estimated file sizes

### Video, Audio & Trimming
- Download any quality up to 8K in `MP4`, `MKV`, or `WebM` with codec preference and automatic FFmpeg video + audio muxing
- Audio-only extraction to `MP3`, `M4A`, `Opus`, `FLAC`, or `WAV` with bitrate choice, embedded cover art, and metadata
- Precision trimming with a range slider synced to exact `HH:MM:SS` fields (`--download-sections`)
- Support for multiple trim sections, optional `--force-keyframes-at-cuts`, `--split-chapters`, and tap-to-add chapters

### Playlists, Subtitles & SponsorBlock
- Playlist and channel item picker with bulk selection, index ranges (`1-5, 8, 12-15`), **per-item quality overrides**, and `--download-archive` duplicate skipping
- Manual and auto-generated subtitles with searchable multi-language selection, `SRT` conversion, and embed vs. save-separately modes
- **SponsorBlock** integration to mark chapters or remove segments across all 8 categories (`sponsor`, `selfpromo`, `interaction`, `intro`, `outro`, `preview`, `filler`, `music_offtopic`)

### Power-User Controls & Custom Commands
- Import `cookies.txt` or sign in through the built-in **in-app WebView login** (automatically exports Netscape cookies)
- Live stream downloads (`--live-from-start`), HTTP/SOCKS5 proxy, rate limit (`--limit-rate`), **aria2c** acceleration, concurrent fragments (`-N`), retries, and custom filename templates (`-o`)
- **Custom Commands** tab with raw `yt-dlp` arguments editor, quick-insert flags, saved Room templates, stop control, automatic file export, and a live output console

### Queue, Library & Settings
- Parallel download queue (`1–4` concurrent jobs) running in a WorkManager `dataSync` foreground service with notifications
- Pause downloads cleanly and resume partial `.part` files (`--continue`), retry, cancel, and inspect real-time per-task `yt-dlp` logs
- Searchable history library with Video/Audio filter, multi-select, open, share, re-download, and optional file deletion from storage
- Custom save folder (**SAF** or **MediaStore**), System/Light/Dark themes, Dynamic Color, **AMOLED pure black**, and in-app `yt-dlp` binary updates (`Stable` / `Nightly`)

---

## Download

<div align="center">
  <a href="https://github.com/mrx7014/PulseDL/releases"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/pill/get-github-dark.svg"><img alt="Get it on GitHub" src="docs/assets/badges/pill/get-github-light.svg" height="56"></picture></a>
  <a href="https://github.com/mrx7014/PulseDL/actions/workflows/android-build.yml"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/pill/get-actions-dark.svg"><img alt="Latest Actions APKs" src="docs/assets/badges/pill/get-actions-light.svg" height="56"></picture></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/mrx7014/PulseDL/"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/assets/badges/pill/get-obtainium-dark.svg"><img alt="Auto-updates on Obtainium" src="docs/assets/badges/pill/get-obtainium-light.svg" height="56"></picture></a>
</div>

#### Which APK should I download?

PulseDL ships per-ABI split APKs to keep download sizes smaller while bundling Python, QuickJS, FFmpeg, and aria2c:

| Your device | APK file |
| :--- | :--- |
| Most modern phones and tablets (64-bit, `arm64-v8a`) | `app-arm64-v8a-release.apk` |
| Older 32-bit ARM phones (`armeabi-v7a`) | `app-armeabi-v7a-release.apk` |

- **Not sure?** Choose `arm64-v8a` — it works on virtually all modern Android phones.
- Latest CI builds are automatically uploaded under **GitHub Actions → Artifacts** (`pulsedl-debug-apks` and `pulsedl-release-apks`).

### Requirements
**Minimum Requirement:** Android 7.0+ (API 24) · **Target SDK:** 37

---

## Building from Source

Requires **JDK 21** and Android SDK **`platforms;android-37.1`** + **`build-tools;37.0.0`**.

```bash
git clone https://github.com/mrx7014/PulseDL.git
cd PulseDL

./gradlew testDebugUnitTest   # Run unit tests (22 tests)
./gradlew assembleDebug       # Build split Debug APKs (arm64-v8a & armeabi-v7a)
./gradlew assembleRelease     # Build R8-minified Release APKs (arm64-v8a & armeabi-v7a)
```

<details>
<summary><b>Architecture & Project Structure</b></summary>

PulseDL uses **MVVM + Unidirectional Data Flow (UDF)** with Hilt, Room, DataStore Preferences, WorkManager (`FOREGROUND_SERVICE_DATA_SYNC`), Coil 3, and `youtubedl-android:0.18.1` (`useLegacyPackaging = true`).

```text
app/src/main/java/com/pulsedl/app/
├── core/
│   ├── database/     # Room entities & DAOs (DownloadTask, History, CommandTemplate)
│   ├── datastore/    # DataStore Preferences repository
│   ├── di/           # Hilt modules
│   ├── model/        # MediaInfo, MediaFormat, DownloadConfig, AppSettings, YtDlpError
│   ├── storage/      # OutputFileExporter (SAF/MediaStore), CookieManagerStore, DownloadArchiveManager
│   ├── ui/           # PulseDlTheme, ExpressiveComponents
│   ├── util/         # Formatters, FormatSelectionHelper, PlaylistRangeParser, NetscapeCookieFormatter
│   ├── worker/       # DownloadQueueCoordinator, DownloadWorker (FGS), DownloadNotificationManager
│   └── ytdlp/        # YtDlpEngine, YtDlpCommandBuilder, YtDlpOutputParser, YtDlpErrorMapper, LiveLogBus
├── feature/
│   ├── home/         # Input, Preview, FormatExplorer, Trimming, Subtitles, Playlist, SponsorBlock, Extras, YouTubeSearch
│   ├── queue/        # Download queue manager & live yt-dlp log sheet
│   ├── commands/     # Custom raw yt-dlp arguments editor, saved templates, live console
│   ├── history/      # Searchable library with open, share, re-download, delete
│   └── settings/     # SAF folder, cookies import, WebView login, themes, 12 languages, yt-dlp updater
└── navigation/       # Type-safe Compose Navigation routes
```

</details>

---

<a id="languages"></a>

## Languages

PulseDL includes **12 built-in languages** with instant per-app switching and full **RTL** layout support:

English · العربية *(RTL)* · Français · 简体中文 · Español · ไทย · Bahasa Indonesia · हिन्दी · Deutsch · Português · Русский · Türkçe

---

## Acknowledgments

PulseDL stands on the shoulders of great open-source projects:

- **[youtubedl-android](https://github.com/yausername/youtubedl-android):** Embedded Python, QuickJS, FFmpeg, aria2c, and yt-dlp runtime for Android.
- **[yt-dlp](https://github.com/yt-dlp/yt-dlp):** The core media extraction and download engine.
- **[FFmpeg](https://ffmpeg.org/):** Stream merging, audio transcoding, trimming, and metadata embedding.
- **[aria2](https://aria2.github.io/):** Multi-connection accelerated download support.
- **[QuickJS](https://bellard.org/quickjs/):** Lightweight JavaScript engine required for modern YouTube extraction.
- **[Jetpack Compose](https://developer.android.com/jetpack/compose)** & **[Material Design 3](https://m3.material.io/):** Modern declarative UI and design system.
- **[Coil](https://coil-kt.github.io/coil/):** Fast asynchronous image loading for media thumbnails.

---

<a id="license"></a>

## License & Copyright

**PulseDL** is Free Software: you can use, study, share, and improve it at your will.
It is distributed under the **GNU General Public License v3.0 (GPL-3.0)** — see [LICENSE](LICENSE).

> Any project redistributing or deriving from PulseDL's source code (including the bundled `youtubedl-android` components) must also be licensed under **GPL-3.0**.

---

<div align="center">
  <sub>Built with Kotlin, Jetpack Compose & Material 3</sub>
</div>
