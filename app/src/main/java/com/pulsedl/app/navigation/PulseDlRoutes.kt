package com.pulsedl.app.navigation

import kotlinx.serialization.Serializable

sealed interface PulseDlRoute {
    @Serializable
    data object Home : PulseDlRoute

    @Serializable
    data object Queue : PulseDlRoute

    @Serializable
    data object Commands : PulseDlRoute

    @Serializable
    data object History : PulseDlRoute

    @Serializable
    data object Settings : PulseDlRoute

    @Serializable
    data object WebViewLogin : PulseDlRoute
}
