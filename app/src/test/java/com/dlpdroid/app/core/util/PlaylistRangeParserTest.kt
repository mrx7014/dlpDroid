package com.dlpdroid.app.core.util

import com.dlpdroid.app.core.model.DownloadConfig
import com.dlpdroid.app.core.model.DownloadMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaylistRangeParserTest {

    @Test
    fun `parses mixed single indices, ranges, reversed ranges, and open bounds`() {
        val parsed = PlaylistRangeParser.parseIndexRange("1-3, 6, 10-8, 14-", maxCount = 15)
        assertEquals(setOf(1, 2, 3, 6, 8, 9, 10, 14, 15), parsed)
    }

    @Test
    fun `clamps out of bounds and ignores invalid tokens`() {
        val parsed = PlaylistRangeParser.parseIndexRange("-2, abc, 99, 4-100", maxCount = 5)
        assertEquals(setOf(1, 2, 4, 5), parsed)
    }

    @Test
    fun `empty or zero maxCount returns empty set`() {
        assertTrue(PlaylistRangeParser.parseIndexRange("", 10).isEmpty())
        assertTrue(PlaylistRangeParser.parseIndexRange("1-5", 0).isEmpty())
    }

    @Test
    fun `per-item quality override adjusts mode and height without leaking playlist spec`() {
        val base = DownloadConfig(
            url = "https://youtube.com/playlist?list=PL123",
            mode = DownloadMode.VIDEO,
            qualityHeight = 1080,
            playlistItemsSpec = "1-5",
            useDownloadArchive = true,
        )

        val q720 = PlaylistRangeParser.applyItemQualityOverride(
            baseConfig = base,
            entryUrl = "https://youtube.com/watch?v=item1",
            override = PlaylistItemQuality.Q720,
        )
        assertEquals("https://youtube.com/watch?v=item1", q720.url)
        assertEquals(720, q720.qualityHeight)
        assertEquals(DownloadMode.VIDEO, q720.mode)
        assertNull(q720.playlistItemsSpec)
        assertTrue(q720.useDownloadArchive)

        val mp3 = PlaylistRangeParser.applyItemQualityOverride(
            baseConfig = base,
            entryUrl = "https://youtube.com/watch?v=item2",
            override = PlaylistItemQuality.AUDIO_MP3,
        )
        assertEquals(DownloadMode.AUDIO, mp3.mode)
        assertNull(mp3.qualityHeight)
        assertEquals("mp3", mp3.audioFormat.ext)
    }
}
