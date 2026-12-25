package com.dlpdroid.app.core.ytdlp

import com.dlpdroid.app.core.model.ChapterInfo
import com.dlpdroid.app.core.model.MediaFormat
import com.dlpdroid.app.core.model.MediaInfo
import com.dlpdroid.app.core.model.PlaylistEntry
import com.dlpdroid.app.core.model.SubtitleTrack
import java.util.Locale
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.longOrNull

object YtDlpOutputParser {

    private val lenientJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val progressRegex = Regex(
        """\[download]\s+(\d+(?:\.\d+)?)%\s+of\s+~?\s*([^\s]+)(?:\s+at\s+([^\s]+))?(?:\s+ETA\s+([^\s]+))?""",
    )
    private val aria2ProgressRegex = Regex(
        """\((\d{1,3})%\).*?DL:([^\s\]]+)(?:.*?ETA:([^\s\]]+))?""",
    )
    private val destinationRegex = Regex(
        """(?:\[download]\s+Destination:\s+|\[Merger]\s+Merging formats into\s+"|\[ExtractAudio]\s+Destination:\s+|\[Fixup[^\]]*]\s+.*?:\s+)(.+?)"?$""",
    )
    private val stageRegex = Regex("""^\[([A-Za-z0-9_]+)]""")

    data class ParsedProgressLine(
        val progressPercent: Float? = null,
        val totalSizeText: String? = null,
        val speedText: String? = null,
        val etaSeconds: Long? = null,
        val stage: String? = null,
        val destinationPath: String? = null,
    )

    fun parseProgressLine(line: String): ParsedProgressLine {
        val trimmed = line.trim()
        val stage = stageRegex.find(trimmed)?.groupValues?.getOrNull(1)
        val destination = destinationRegex.find(trimmed)?.groupValues?.getOrNull(1)?.trim()?.trim('"')

        progressRegex.find(trimmed)?.let { match ->
            val percent = match.groupValues[1].toFloatOrNull()
            val total = match.groupValues[2]
            val speed = match.groupValues.getOrNull(3)?.takeIf { it.isNotBlank() && it != "Unknown" }
            val etaStr = match.groupValues.getOrNull(4)
            return ParsedProgressLine(
                progressPercent = percent,
                totalSizeText = total,
                speedText = speed,
                etaSeconds = parseEtaToSeconds(etaStr),
                stage = stage ?: "download",
                destinationPath = destination,
            )
        }

        aria2ProgressRegex.find(trimmed)?.let { match ->
            val percent = match.groupValues[1].toFloatOrNull()
            val speed = match.groupValues.getOrNull(2)?.let { "$it/s" }
            val etaStr = match.groupValues.getOrNull(3)
            return ParsedProgressLine(
                progressPercent = percent,
                speedText = speed,
                etaSeconds = parseCompactEtaToSeconds(etaStr),
                stage = "aria2c",
                destinationPath = destination,
            )
        }

        return ParsedProgressLine(
            stage = stage,
            destinationPath = destination,
        )
    }

    fun parseMediaInfoJson(rawJson: String, fallbackUrl: String): MediaInfo {
        val jsonLine = extractJsonPayload(rawJson)
        val root = lenientJson.parseToJsonElement(jsonLine).jsonObject
        val type = root.string("type") ?: root.string("_type").orEmpty()
        val entriesArray = root["entries"] as? JsonArray
        val isPlaylist = type.equals("playlist", ignoreCase = true) ||
            type.equals("multi_video", ignoreCase = true) ||
            (entriesArray != null && entriesArray.isNotEmpty() && root["formats"] == null)

        if (isPlaylist) {
            val entries = entriesArray.orEmpty().mapIndexedNotNull { idx, elem ->
                val obj = elem as? JsonObject ?: return@mapIndexedNotNull null
                val entryId = obj.string("id").orEmpty()
                val rawEntryUrl = obj.string("webpage_url")
                    ?: obj.string("url")
                    ?: entryId.takeIf { it.isNotBlank() }?.let { "https://www.youtube.com/watch?v=$it" }
                    ?: return@mapIndexedNotNull null
                val entryUrl = normalizeEntryUrl(rawEntryUrl, obj.string("ie_key"))
                PlaylistEntry(
                    index = obj.int("playlist_index") ?: (idx + 1),
                    id = entryId,
                    title = obj.string("title").orEmpty().ifBlank { entryUrl },
                    url = entryUrl,
                    channel = obj.string("channel")
                        ?: obj.string("uploader")
                        ?: root.string("channel")
                        ?: root.string("uploader")
                        ?: "",
                    durationSeconds = obj.double("duration")?.toLong() ?: 0L,
                    thumbnailUrl = extractBestThumbnail(obj),
                )
            }
            val playlistTitle = root.string("title").orEmpty().ifBlank { fallbackUrl }
            return MediaInfo(
                id = root.string("id").orEmpty(),
                url = fallbackUrl,
                webpageUrl = root.string("webpage_url") ?: fallbackUrl,
                title = playlistTitle,
                channel = root.string("channel") ?: root.string("uploader").orEmpty(),
                durationSeconds = entries.sumOf { it.durationSeconds },
                thumbnailUrl = extractBestThumbnail(root).ifBlank {
                    entries.firstOrNull()?.thumbnailUrl.orEmpty()
                },
                extractor = root.string("extractor_key") ?: root.string("extractor").orEmpty(),
                isLive = false,
                isPlaylist = true,
                playlistTitle = playlistTitle,
                playlistCount = root.int("playlist_count") ?: entries.size,
                entries = entries,
            )
        }

        val formats = parseFormats(root["formats"] as? JsonArray)
        val chapters = parseChapters(root["chapters"] as? JsonArray)
        val manualSubs = parseSubtitles(root["subtitles"] as? JsonObject, isAuto = false)
        val autoSubs = parseSubtitles(root["automatic_captions"] as? JsonObject, isAuto = true)

        return MediaInfo(
            id = root.string("id").orEmpty(),
            url = fallbackUrl,
            webpageUrl = root.string("webpage_url") ?: fallbackUrl,
            title = root.string("title").orEmpty().ifBlank { fallbackUrl },
            channel = root.string("channel")
                ?: root.string("uploader")
                ?: root.string("artist")
                ?: "",
            durationSeconds = root.double("duration")?.toLong() ?: 0L,
            thumbnailUrl = extractBestThumbnail(root),
            extractor = root.string("extractor_key") ?: root.string("extractor").orEmpty(),
            isLive = root.bool("is_live") == true || root.string("live_status") == "is_live",
            isPlaylist = false,
            formats = formats,
            chapters = chapters,
            subtitles = manualSubs,
            autoSubtitles = autoSubs,
        )
    }

    private fun extractJsonPayload(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.startsWith("{")) return trimmed
        val firstBrace = trimmed.indexOf('{')
        val lastBrace = trimmed.lastIndexOf('}')
        if (firstBrace >= 0 && lastBrace > firstBrace) {
            return trimmed.substring(firstBrace, lastBrace + 1)
        }
        return trimmed
    }

    private fun parseFormats(array: JsonArray?): List<MediaFormat> {
        if (array == null) return emptyList()
        return array.mapNotNull { elem ->
            val obj = elem as? JsonObject ?: return@mapNotNull null
            val formatId = obj.string("format_id") ?: return@mapNotNull null
            val vcodec = obj.string("vcodec")
            val acodec = obj.string("acodec")
            val ext = obj.string("ext").orEmpty()
            // Skip storyboard image formats (e.g. mhtml) that aren't downloadable media
            if (ext.equals("mhtml", ignoreCase = true)) return@mapNotNull null
            val width = obj.int("width")
            val height = obj.int("height")
            val resolution = obj.string("resolution")
                ?: if (width != null && height != null) "${width}x${height}" else ""

            MediaFormat(
                formatId = formatId,
                ext = ext,
                resolution = resolution,
                width = width,
                height = height,
                fps = obj.double("fps"),
                vcodec = vcodec,
                acodec = acodec,
                abr = obj.double("abr"),
                vbr = obj.double("vbr"),
                tbr = obj.double("tbr"),
                filesizeBytes = obj.long("filesize"),
                filesizeApproxBytes = obj.long("filesize_approx"),
                dynamicRange = obj.string("dynamic_range"),
                formatNote = obj.string("format_note").orEmpty(),
                language = obj.string("language"),
                protocol = obj.string("protocol").orEmpty(),
            )
        }.filter { it.hasVideo || it.hasAudio }
    }

    private fun parseChapters(array: JsonArray?): List<ChapterInfo> {
        if (array == null) return emptyList()
        return array.mapNotNull { elem ->
            val obj = elem as? JsonObject ?: return@mapNotNull null
            val start = obj.double("start_time") ?: return@mapNotNull null
            val end = obj.double("end_time") ?: return@mapNotNull null
            ChapterInfo(
                title = obj.string("title").orEmpty().ifBlank { "Chapter" },
                startTimeSec = start,
                endTimeSec = end,
            )
        }
    }

    private fun parseSubtitles(obj: JsonObject?, isAuto: Boolean): List<SubtitleTrack> {
        if (obj == null) return emptyList()
        return obj.entries.mapNotNull { (langCode, value) ->
            if (langCode.equals("live_chat", ignoreCase = true)) return@mapNotNull null
            val variants = value as? JsonArray
            val firstVariant = variants?.firstOrNull() as? JsonObject
            val name = firstVariant?.string("name")
                ?: Locale.forLanguageTag(langCode).displayName.takeIf { it.isNotBlank() }
                ?: langCode
            val ext = firstVariant?.string("ext") ?: "vtt"
            SubtitleTrack(
                languageCode = langCode,
                languageName = name,
                ext = ext,
                isAutoGenerated = isAuto,
            )
        }.sortedBy { it.languageName.lowercase() }
    }

    private fun extractBestThumbnail(obj: JsonObject): String {
        val direct = obj.string("thumbnail")
        if (!direct.isNullOrBlank()) return direct
        val thumbs = obj["thumbnails"] as? JsonArray ?: return ""
        return thumbs
            .mapNotNull { it as? JsonObject }
            .maxByOrNull { (it.int("width") ?: 0) * (it.int("height") ?: 0) }
            ?.string("url")
            .orEmpty()
    }

    private fun normalizeEntryUrl(rawUrl: String, ieKey: String?): String {
        if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) return rawUrl
        if (ieKey.equals("Youtube", ignoreCase = true) || rawUrl.length == 11) {
            return "https://www.youtube.com/watch?v=$rawUrl"
        }
        return rawUrl
    }

    private fun parseEtaToSeconds(eta: String?): Long? {
        if (eta.isNullOrBlank() || eta.equals("Unknown", ignoreCase = true)) return null
        val parts = eta.split(":").mapNotNull { it.toLongOrNull() }
        return when (parts.size) {
            2 -> parts[0] * 60L + parts[1]
            3 -> parts[0] * 3600L + parts[1] * 60L + parts[2]
            else -> null
        }
    }

    private fun parseCompactEtaToSeconds(eta: String?): Long? {
        if (eta.isNullOrBlank()) return null
        var total = 0L
        Regex("""(\d+)([hms])""").findAll(eta).forEach { match ->
            val value = match.groupValues[1].toLongOrNull() ?: 0L
            when (match.groupValues[2]) {
                "h" -> total += value * 3600L
                "m" -> total += value * 60L
                "s" -> total += value
            }
        }
        return total.takeIf { it > 0L }
    }

    private fun JsonObject.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content

    private fun JsonObject.int(key: String): Int? =
        (this[key] as? JsonPrimitive)?.intOrNull

    private fun JsonObject.long(key: String): Long? =
        (this[key] as? JsonPrimitive)?.longOrNull

    private fun JsonObject.double(key: String): Double? =
        (this[key] as? JsonPrimitive)?.doubleOrNull

    private fun JsonObject.bool(key: String): Boolean? =
        (this[key] as? JsonPrimitive)?.booleanOrNull
}
