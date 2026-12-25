package com.dlpdroid.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NetscapeCookieFormatterTest {

    @Test
    fun `formats WebView cookie headers into valid 7-column Netscape cookie file`() {
        val export = NetscapeCookieFormatter.buildNetscapeCookies(
            mapOf(
                "https://www.youtube.com" to "SID=abc123; HSID=def456; PREF=tz=Africa.Cairo",
                "http://example.com/path" to "session=xyz",
            ),
        )
        assertEquals(4, export.cookieCount)
        assertTrue(export.content.startsWith("# Netscape HTTP Cookie File"))
        val dataLines = export.content.lines().filter { it.isNotBlank() && !it.startsWith("#") }
        assertEquals(4, dataLines.size)
        dataLines.forEach { line ->
            val cols = line.split('\t')
            assertEquals("Expected 7 tab-separated columns: $line", 7, cols.size)
        }
        assertTrue(dataLines.any { it.startsWith(".www.youtube.com\tTRUE\t/\tTRUE\t") && it.endsWith("\tSID\tabc123") })
        assertTrue(dataLines.any { it.startsWith(".example.com\tTRUE\t/\tFALSE\t") && it.endsWith("\tsession\txyz") })
    }

    @Test
    fun `deduplicates identical domain and cookie name pairs`() {
        val export = NetscapeCookieFormatter.buildNetscapeCookies(
            mapOf(
                "https://youtube.com/watch?v=1" to "SID=first; GPS=1",
                "https://youtube.com/feed" to "SID=duplicate; YSC=token",
            ),
        )
        assertEquals(3, export.cookieCount)
    }

    @Test
    fun `extracts hosts and root domains safely`() {
        assertEquals("m.youtube.com", NetscapeCookieFormatter.extractNormalizedHost("https://m.youtube.com/watch?v=1"))
        assertEquals("youtube.com", NetscapeCookieFormatter.rootDomainOf("m.youtube.com"))
        assertNull(NetscapeCookieFormatter.extractNormalizedHost("localhost"))
    }
}
