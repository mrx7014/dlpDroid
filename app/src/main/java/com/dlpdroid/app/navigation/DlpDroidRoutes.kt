package com.dlpdroid.app.navigation

import kotlinx.serialization.Serializable

sealed interface DlpDroidRoute {
    @Serializable
    data object Home : DlpDroidRoute

    @Serializable
    data object Queue : DlpDroidRoute

    @Serializable
    data object Commands : DlpDroidRoute

    @Serializable
    data object History : DlpDroidRoute

    @Serializable
    data object Settings : DlpDroidRoute

    @Serializable
    data object WebViewLogin : DlpDroidRoute
}
