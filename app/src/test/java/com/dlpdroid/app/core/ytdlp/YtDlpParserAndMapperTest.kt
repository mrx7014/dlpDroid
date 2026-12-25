package com.dlpdroid.app.core.ytdlp

import com.dlpdroid.app.core.model.TrimSection
import com.dlpdroid.app.core.model.YtDlpError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class YtDlpParserAndMapperTest {

    @Test
    fun parsesDownloadProgressLineAccurately() {
        val parsed = YtDlpOutputParser.parseProgressLine(
            "[download]  42.8% of ~ 128.40MiB at    4.25MiB/s ETA 00:18",
        )
        assertEquals(42.8f, parsed.progressPercent ?: 0f, 0.01f)
        assertEquals("128.40MiB", parsed.totalSizeText)
        assertEquals("4.25MiB/s", parsed.speedText)
        assertEquals(18L, parsed.etaSeconds)
        assertEquals("download", parsed.stage)
    }

    @Test
    fun parsesSingleVideoJsonWithHdrFormatsChaptersAndSubtitles() {
        val sampleJson = """
            {
              "id": "xyz12345678",
              "title": "8K HDR Demo",
              "channel": "Demo Studio",
              "duration": 245.0,
              "thumbnail": "https://img.example.com/thumb.jpg",
              "extractor_key": "Youtube",
              "is_live": false,
              "formats": [
                {
                  "format_id": "401",
                  "ext": "mp4",
                  "width": 3840,
                  "height": 2160,
                  "fps": 60.0,
                  "vcodec": "av01.0.13M.10",
                  "acodec": "none",
                  "dynamic_range": "HDR10",
                  "filesize": 150000000
                },
                {
                  "format_id": "251",
                  "ext": "webm",
                  "vcodec": "none",
                  "acodec": "opus",
                  "abr": 160.0,
                  "filesize_approx": 5000000
                }
              ],
              "chapters": [
                {"title": "Intro", "start_time": 0.0, "end_time": 30.0},
                {"title": "Main", "start_time": 30.0, "end_time": 245.0}
              ],
              "subtitles": {
                "en": [{"ext": "vtt", "name": "English"}],
                "ar": [{"ext": "vtt", "name": "Arabic"}]
              }
            }
        """.trimIndent()

        val info = YtDlpOutputParser.parseMediaInfoJson(sampleJson, "https://youtu.be/xyz12345678")
        assertEquals("8K HDR Demo", info.title)
        assertEquals("Demo Studio", info.channel)
        assertEquals(245L, info.durationSeconds)
        assertFalse(info.isPlaylist)
        assertEquals(2, info.formats.size)

        val videoFmt = info.formats.first { it.formatId == "401" }
        assertTrue(videoFmt.isVideoOnly)
        assertTrue(videoFmt.isHdr)
        assertEquals("AV1", videoFmt.normalizedVideoCodec)
        assertEquals("2160p", videoFmt.resolutionLabel)

        val audioFmt = info.formats.first { it.formatId == "251" }
        assertTrue(audioFmt.isAudioOnly)
        assertEquals("Opus", audioFmt.normalizedAudioCodec)

        assertEquals(2, info.chapters.size)
        assertEquals(2, info.subtitles.size)
    }

    @Test
    fun mapsCommonYtDlpErrorsToTypedUserErrors() {
        assertTrue(
            YtDlpErrorMapper.mapRawMessage("ERROR: [youtube] Sign in to confirm you're not a bot")
                is YtDlpError.SignInOrBotCheck,
        )
        assertTrue(
            YtDlpErrorMapper.mapRawMessage("ERROR: Private video. Sign in if you've been granted access")
                is YtDlpError.PrivateOrMembersOnly,
        )
        assertTrue(
            YtDlpErrorMapper.mapRawMessage("ERROR: HTTP Error 429: Too Many Requests")
                is YtDlpError.RateLimited,
        )
        assertTrue(
            YtDlpErrorMapper.mapRawMessage("ERROR: Sign in to confirm your age")
                is YtDlpError.AgeRestricted,
        )
        assertTrue(
            YtDlpErrorMapper.mapRawMessage("ERROR: Unable to download webpage: timed out")
                is YtDlpError.NetworkError,
        )
    }

    @Test
    fun parsesAndFormatsTrimTimestamps() {
        assertEquals(3665L, TrimSection.parseTimestamp("01:01:05"))
        assertEquals(125L, TrimSection.parseTimestamp("2:05"))
        assertEquals("01:01:05", TrimSection.formatTimestamp(3665L))
        assertEquals("*00:00:10-00:02:05", TrimSection(10, 125).toYtDlpArg())
    }
}
