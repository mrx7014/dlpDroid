package com.dlpdroid.app.core.util

import com.dlpdroid.app.core.model.DownloadMode
import com.dlpdroid.app.core.model.MediaFormat
import com.dlpdroid.app.core.model.MediaInfo
import com.dlpdroid.app.core.model.TrimSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatSelectionHelperTest {

    private val sampleInfo = MediaInfo(
        id = "test123",
        durationSeconds = 300L,
        formats = listOf(
            MediaFormat(formatId = "22", ext = "mp4", height = 720, vcodec = "avc1", acodec = "mp4a"),
            MediaFormat(formatId = "313", ext = "webm", height = 2160, fps = 60.0, vcodec = "vp09", acodec = "none", dynamicRange = "HDR10", tbr = 20000.0),
            MediaFormat(formatId = "251", ext = "webm", vcodec = "none", acodec = "opus", abr = 160.0, filesizeBytes = 6_000_000L),
        ),
    )

    @Test
    fun `video-only format automatically pairs with bestaudio fallback`() {
        val selector = FormatSelectionHelper.resolveExplicitFormatSelector(
            mode = DownloadMode.VIDEO,
            mediaInfo = sampleInfo,
            selectedVideoFormatId = "313",
            selectedAudioFormatId = null,
        )
        assertEquals("313+bestaudio/313", selector)
    }

    @Test
    fun `video-only plus explicit audio produces merged pair`() {
        val selector = FormatSelectionHelper.resolveExplicitFormatSelector(
            mode = DownloadMode.VIDEO,
            mediaInfo = sampleInfo,
            selectedVideoFormatId = "313",
            selectedAudioFormatId = "251",
        )
        assertEquals("313+251", selector)
    }

    @Test
    fun `combined format without audio override stays single id`() {
        val selector = FormatSelectionHelper.resolveExplicitFormatSelector(
            mode = DownloadMode.VIDEO,
            mediaInfo = sampleInfo,
            selectedVideoFormatId = "22",
            selectedAudioFormatId = null,
        )
        assertEquals("22", selector)
    }

    @Test
    fun `audio mode uses selected audio track only`() {
        val selector = FormatSelectionHelper.resolveExplicitFormatSelector(
            mode = DownloadMode.AUDIO,
            mediaInfo = sampleInfo,
            selectedVideoFormatId = "313",
            selectedAudioFormatId = "251",
        )
        assertEquals("251", selector)
    }

    @Test
    fun `size estimation uses exact bytes first then bitrate fallback`() {
        val audioEstimate = FormatSelectionHelper.estimateFormatSize(sampleInfo.formats[2], 300L)
        assertNotNull(audioEstimate)
        assertTrue(audioEstimate!!.isExact)
        assertEquals(6_000_000L, audioEstimate.bytes)

        val videoEstimate = FormatSelectionHelper.estimateFormatSize(sampleInfo.formats[1], 300L)
        assertNotNull(videoEstimate)
        assertFalse(videoEstimate!!.isExact)
        // 20,000 kbps = 2,500,000 B/s * 300s = 750,000,000 B
        assertEquals(750_000_000L, videoEstimate.bytes)
    }

    @Test
    fun `effective trim sections fall back to slider subrange when explicit list is empty`() {
        val fullRange = FormatSelectionHelper.resolveEffectiveTrimSections(
            explicitSections = emptyList(),
            sliderStartSec = 0L,
            sliderEndSec = 300L,
            durationSeconds = 300L,
        )
        assertTrue(fullRange.isEmpty())

        val subRange = FormatSelectionHelper.resolveEffectiveTrimSections(
            explicitSections = emptyList(),
            sliderStartSec = 15L,
            sliderEndSec = 90L,
            durationSeconds = 300L,
        )
        assertEquals(listOf(TrimSection(15L, 90L)), subRange)

        val explicit = listOf(TrimSection(5L, 20L), TrimSection(100L, 120L))
        val result = FormatSelectionHelper.resolveEffectiveTrimSections(
            explicitSections = explicit,
            sliderStartSec = 15L,
            sliderEndSec = 90L,
            durationSeconds = 300L,
        )
        assertEquals(explicit, result)
    }

    @Test
    fun `no selection returns null selector`() {
        val selector = FormatSelectionHelper.resolveExplicitFormatSelector(
            mode = DownloadMode.VIDEO,
            mediaInfo = sampleInfo,
            selectedVideoFormatId = null,
            selectedAudioFormatId = null,
        )
        assertNull(selector)
    }
}
