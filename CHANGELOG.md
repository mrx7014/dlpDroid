# Changelog

All notable changes to **dlpDroid** are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/).

## [Unreleased]

- _No unreleased changes yet._

## [1.0.0] - 2026-12-25

### Highlights
- **Full yt-dlp Engine on Android**: Bundled `youtubedl-android 0.18.1` with **QuickJS**, **FFmpeg 7.1**, and **aria2c** (`useLegacyPackaging = true`), plus in-app `yt-dlp` Stable/Nightly updater.
- **Input, Search & Real Format Explorer**: Paste URL, smart clipboard detection, Share-Sheet support, in-app YouTube search, and every real format up to **8K (4320p)** with fps, codec, HDR badges, and estimated sizes.
- **Video, Audio, Trimming & Subtitles**: MP4/MKV/WebM muxing, MP3/M4A/Opus/FLAC/WAV audio with cover art & metadata, stateful range-slider trimming (`--download-sections`, `--force-keyframes-at-cuts`, `--split-chapters`), and manual/auto multi-language subtitles (`SRT` embed or separate).
- **Playlists, SponsorBlock & Power Controls**: Playlist index ranges & per-item quality overrides, `--download-archive`, SponsorBlock mark/remove (all 8 categories), `cookies.txt` import & in-app WebView login, proxy, rate limit, live streams, and **Custom Commands** with saved templates & live console.
- **Background Queue, Library & 12 Languages**: Parallel WorkManager `dataSync` foreground service with pause/`.part` resume and live logs, searchable Room history, SAF/MediaStore save folder, Material 3 Expressive with Dynamic Color & AMOLED black, and **12 languages with full RTL**.
