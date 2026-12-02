package com.huanchengfly.tieba.post.ui.page.main

import kotlinx.serialization.Serializable

/** Top-level destinations of the bottom navigation suite. */
sealed interface MainDestination {

    @Serializable
    data object Home : MainDestination

    @Serializable
    data object Explore : MainDestination

    @Serializable
    data object Notification : MainDestination

    @Serializable
    data object User : MainDestination
}

/** Bottom-navigation order of [MainDestination]. Index order is the value persisted in settings. */
val MainDestinationOrder: List<MainDestination> = listOf(
    MainDestination.Home,
    MainDestination.Explore,
    MainDestination.Notification,
    MainDestination.User,
)
