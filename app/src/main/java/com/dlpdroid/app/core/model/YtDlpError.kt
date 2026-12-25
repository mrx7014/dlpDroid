package com.dlpdroid.app.core.model

import androidx.annotation.StringRes
import com.dlpdroid.app.R

sealed class YtDlpError(
    @StringRes val titleRes: Int,
    @StringRes val messageRes: Int,
    @StringRes val hintRes: Int?,
    val rawDetails: String = "",
) {
    class NetworkError(rawDetails: String = "") : YtDlpError(
        titleRes = R.string.error_network_title,
        messageRes = R.string.error_network_message,
        hintRes = R.string.error_hint_check_connection,
        rawDetails = rawDetails,
    )

    class PrivateOrMembersOnly(rawDetails: String = "") : YtDlpError(
        titleRes = R.string.error_private_title,
        messageRes = R.string.error_private_message,
        hintRes = R.string.error_hint_sign_in_cookies,
        rawDetails = rawDetails,
    )

    class SignInOrBotCheck(rawDetails: String = "") : YtDlpError(
        titleRes = R.string.error_signin_title,
        messageRes = R.string.error_signin_message,
        hintRes = R.string.error_hint_sign_in_cookies,
        rawDetails = rawDetails,
    )

    class AgeRestricted(rawDetails: String = "") : YtDlpError(
        titleRes = R.string.error_age_title,
        messageRes = R.string.error_age_message,
        hintRes = R.string.error_hint_sign_in_cookies,
        rawDetails = rawDetails,
    )

    class GeoBlocked(rawDetails: String = "") : YtDlpError(
        titleRes = R.string.error_geo_title,
        messageRes = R.string.error_geo_message,
        hintRes = R.string.error_hint_use_proxy,
        rawDetails = rawDetails,
    )

    class VideoUnavailable(rawDetails: String = "") : YtDlpError(
        titleRes = R.string.error_unavailable_title,
        messageRes = R.string.error_unavailable_message,
        hintRes = R.string.error_hint_verify_url,
        rawDetails = rawDetails,
    )

    class RateLimited(rawDetails: String = "") : YtDlpError(
        titleRes = R.string.error_rate_limit_title,
        messageRes = R.string.error_rate_limit_message,
        hintRes = R.string.error_hint_try_later,
        rawDetails = rawDetails,
    )

    class UnsupportedUrl(rawDetails: String = "") : YtDlpError(
        titleRes = R.string.error_unsupported_url_title,
        messageRes = R.string.error_unsupported_url_message,
        hintRes = R.string.error_hint_verify_url,
        rawDetails = rawDetails,
    )

    class StorageFull(rawDetails: String = "") : YtDlpError(
        titleRes = R.string.error_storage_title,
        messageRes = R.string.error_storage_message,
        hintRes = R.string.error_hint_free_space,
        rawDetails = rawDetails,
    )

    class ExtractorOutdated(rawDetails: String = "") : YtDlpError(
        titleRes = R.string.error_extractor_title,
        messageRes = R.string.error_extractor_message,
        hintRes = R.string.error_hint_update_ytdlp,
        rawDetails = rawDetails,
    )

    class InvalidArguments(rawDetails: String = "") : YtDlpError(
        titleRes = R.string.error_invalid_args_title,
        messageRes = R.string.error_invalid_args_message,
        hintRes = R.string.error_hint_check_args,
        rawDetails = rawDetails,
    )

    class EngineInitFailed(rawDetails: String = "") : YtDlpError(
        titleRes = R.string.error_engine_init_title,
        messageRes = R.string.error_engine_init_message,
        hintRes = R.string.error_hint_restart_app,
        rawDetails = rawDetails,
    )

    class Cancelled(rawDetails: String = "") : YtDlpError(
        titleRes = R.string.error_cancelled_title,
        messageRes = R.string.error_cancelled_message,
        hintRes = null,
        rawDetails = rawDetails,
    )

    class Unknown(rawDetails: String = "") : YtDlpError(
        titleRes = R.string.error_unknown_title,
        messageRes = R.string.error_unknown_message,
        hintRes = R.string.error_hint_update_ytdlp,
        rawDetails = rawDetails,
    )
}
