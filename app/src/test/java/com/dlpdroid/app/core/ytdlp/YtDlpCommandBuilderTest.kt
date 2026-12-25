package com.dlpdroid.app.core.ytdlp

import com.dlpdroid.app.core.model.AudioBitrate
import com.dlpdroid.app.core.model.AudioFormat
import com.dlpdroid.app.core.model.DownloadConfig
import com.dlpdroid.app.core.model.DownloadMode
import com.dlpdroid.app.core.model.SponsorBlockCategory
import com.dlpdroid.app.core.model.SponsorBlockMode
import com.dlpdroid.app.core.model.TrimSection
import com.dlpdroid.app.core.model.VideoCodecPreference
import com.dlpdroid.app.core.model.VideoContainer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class YtDlpCommandBuilderTest {

    @Test
    fun buildsVideoDownloadWithContainerCodecAndMerge() {
        val config = DownloadConfig(
            url = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            mode = DownloadMode.VIDEO,
            qualityHeight = 2160,
            videoContainer = VideoContainer.MKV,
            videoCodecPreference = VideoCodecPreference.AV1,
            embedThumbnail = true,
            embedMetadata = true,
            embedChapters = true,
        )

        val spec = YtDlpCommandBuilder.buildDownloadCommand(config, "/tmp/staging")
        val argMap = spec.args.toMap()

        assertEquals("bestvideo[height<=2160]+bestaudio/best[height<=2160]/best", argMap["-f"])
        assertEquals("vcodec:av01", argMap["-S"])
        assertEquals("mkv", argMap["--merge-output-format"])
        assertTrue(spec.args.any { it.first == "--embed-thumbnail" })
        assertTrue(spec.args.any { it.first == "--embed-metadata" })
        assertTrue(spec.args.any { it.first == "--embed-chapters" })
        assertTrue(spec.args.any { it.first == "--continue" })
        assertTrue(spec.args.any { it.first == "--no-playlist" })
    }

    @Test
    fun buildsAudioDownloadAndSkipsThumbnailForWav() {
        val mp3Config = DownloadConfig(
            url = "https://youtu.be/abc12345678",
            mode = DownloadMode.AUDIO,
            audioFormat = AudioFormat.MP3,
            audioBitrate = AudioBitrate.K320,
            embedThumbnail = true,
            embedMetadata = true,
        )
        val mp3Spec = YtDlpCommandBuilder.buildDownloadCommand(mp3Config, "/tmp/staging")
        val mp3Map = mp3Spec.args.toMap()
        assertEquals("mp3", mp3Map["--audio-format"])
        assertEquals("320K", mp3Map["--audio-quality"])
        assertTrue(mp3Spec.args.any { it.first == "-x" })
        assertTrue(mp3Spec.args.any { it.first == "--embed-thumbnail" })

        val wavConfig = mp3Config.copy(audioFormat = AudioFormat.WAV)
        val wavSpec = YtDlpCommandBuilder.buildDownloadCommand(wavConfig, "/tmp/staging")
        assertFalse(wavSpec.args.any { it.first == "--embed-thumbnail" })
        assertFalse(wavSpec.args.any { it.first == "--audio-quality" })
    }

    @Test
    fun buildsTrimmingSubtitlesSponsorBlockAndAria2c() {
        val config = DownloadConfig(
            url = "https://youtu.be/abc12345678",
            mode = DownloadMode.VIDEO,
            trimSections = listOf(
                TrimSection(10, 75),
                TrimSection(120, 180),
            ),
            forceKeyframesAtCuts = true,
            splitChapters = true,
            writeSubtitles = true,
            writeAutoSubtitles = true,
            subtitleLanguages = listOf("en", "ar"),
            convertSubtitlesToSrt = true,
            embedSubtitles = true,
            sponsorBlockMode = SponsorBlockMode.REMOVE,
            sponsorBlockCategories = setOf(SponsorBlockCategory.SPONSOR, SponsorBlockCategory.INTRO),
            useAria2c = true,
            proxyUrl = "socks5://127.0.0.1:1080",
            rateLimit = "2M",
            useDownloadArchive = true,
        )

        val spec = YtDlpCommandBuilder.buildDownloadCommand(
            config = config,
            stagingDir = "/tmp/staging",
            archiveFilePath = "/tmp/archive.txt",
        )
        val sections = spec.args.filter { it.first == "--download-sections" }.map { it.second }
        assertEquals(listOf("*00:00:10-00:01:15", "*00:02:00-00:03:00"), sections)
        assertTrue(spec.args.any { it.first == "--force-keyframes-at-cuts" })
        assertTrue(spec.args.any { it.first == "--split-chapters" })
        assertTrue(spec.args.any { it.first == "--sub-langs" && it.second == "en,ar" })
        assertTrue(spec.args.any { it.first == "--convert-subs" && it.second == "srt" })
        assertTrue(spec.args.any { it.first == "--embed-subs" })
        assertTrue(spec.args.any { it.first == "--sponsorblock-remove" && it.second?.contains("sponsor") == true })
        assertTrue(spec.args.any { it.first == "--downloader" && it.second == "libaria2c.so" })
        assertTrue(spec.args.any { it.first == "--proxy" && it.second == "socks5://127.0.0.1:1080" })
        assertTrue(spec.args.any { it.first == "--limit-rate" && it.second == "2M" })
        assertTrue(spec.args.any { it.first == "--download-archive" && it.second == "/tmp/archive.txt" })
    }

    @Test
    fun tokenizesQuotedCustomArgumentsCorrectly() {
        val tokens = YtDlpCommandBuilder.tokenizeArguments(
            """-f "bv*+ba/b" --add-header 'User-Agent: Custom Agent' --write-info-json""",
        )
        assertEquals(
            listOf("-f", "bv*+ba/b", "--add-header", "User-Agent: Custom Agent", "--write-info-json"),
            tokens,
        )
    }
}
