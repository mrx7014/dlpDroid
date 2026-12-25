package com.dlpdroid.app.core.ytdlp

import com.dlpdroid.app.core.model.YtDlpError
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.CancellationException

object YtDlpErrorMapper {

    fun map(throwable: Throwable): YtDlpError {
        if (throwable is CancellationException || throwable is InterruptedException) {
            return YtDlpError.Cancelled(throwable.message.orEmpty())
        }
        val raw = buildString {
            var current: Throwable? = throwable
            while (current != null) {
                if (!current.message.isNullOrBlank()) {
                    if (isNotEmpty()) append('\n')
                    append(current.message)
                }
                current = current.cause
            }
        }.trim()

        if (throwable is UnknownHostException || throwable is SocketTimeoutException) {
            return YtDlpError.NetworkError(raw)
        }
        if (throwable is IOException && raw.contains("ENOSPC", ignoreCase = true)) {
            return YtDlpError.StorageFull(raw)
        }
        return mapRawMessage(raw)
    }

    fun mapRawMessage(raw: String): YtDlpError {
        val lower = raw.lowercase()
        return when {
            lower.contains("canceled") || lower.contains("cancelled") || lower.contains("sigterm") ||
                lower.contains("process destroyed") -> YtDlpError.Cancelled(raw)

            lower.contains("no space left") || lower.contains("enospc") ||
                lower.contains("disk full") -> YtDlpError.StorageFull(raw)

            lower.contains("private video") || lower.contains("members-only") ||
                lower.contains("join this channel") || lower.contains("this video is private") ->
                YtDlpError.PrivateOrMembersOnly(raw)

            lower.contains("sign in to confirm your age") || lower.contains("age-restricted") ||
                lower.contains("confirm your age") -> YtDlpError.AgeRestricted(raw)

            lower.contains("sign in to confirm you're not a bot") ||
                lower.contains("sign in to confirm you’re not a bot") ||
                lower.contains("login required") ||
                lower.contains("use --cookies") ||
                lower.contains("http error 401") ||
                lower.contains("http error 403") && lower.contains("cookies") ->
                YtDlpError.SignInOrBotCheck(raw)

            lower.contains("not available in your country") || lower.contains("geo-restricted") ||
                lower.contains("geo restricted") || lower.contains("uploader has not made this video available") ->
                YtDlpError.GeoBlocked(raw)

            lower.contains("http error 429") || lower.contains("too many requests") ||
                lower.contains("rate-limit") || lower.contains("rate limit") ->
                YtDlpError.RateLimited(raw)

            lower.contains("unsupported url") || lower.contains("is not a valid url") ->
                YtDlpError.UnsupportedUrl(raw)

            lower.contains("video unavailable") || lower.contains("has been removed") ||
                lower.contains("account associated with this video has been terminated") ||
                lower.contains("copyright claim") || lower.contains("http error 404") ->
                YtDlpError.VideoUnavailable(raw)

            lower.contains("unable to extract") || lower.contains("nsig extraction failed") ||
                lower.contains("signature extraction failed") || lower.contains("js challenge") ||
                lower.contains("javascript runtime") || lower.contains("http error 403") ->
                YtDlpError.ExtractorOutdated(raw)

            lower.contains("no such option") || lower.contains("invalid") && lower.contains("option") ||
                lower.contains("requested format is not available") ->
                YtDlpError.InvalidArguments(raw)

            lower.contains("unable to download webpage") || lower.contains("timed out") ||
                lower.contains("connection reset") || lower.contains("failed to resolve") ||
                lower.contains("temporary failure in name resolution") ||
                lower.contains("proxyerror") || lower.contains("network is unreachable") ->
                YtDlpError.NetworkError(raw)

            lower.contains("failed to initialize") || lower.contains("init") && lower.contains("python") ->
                YtDlpError.EngineInitFailed(raw)

            else -> YtDlpError.Unknown(raw)
        }
    }
}
