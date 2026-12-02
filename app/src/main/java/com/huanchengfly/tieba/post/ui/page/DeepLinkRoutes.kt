package com.huanchengfly.tieba.post.ui.page

import android.net.Uri

/**
 * Maps a deep-link Uri onto its [Destination].
 *
 * miuix-nav has no `navDeepLink` equivalent, so the five base paths the app advertises are resolved
 * here and pushed onto the back stack by the host. Arguments arrive as query parameters, matching
 * the route patterns the previous Navigation Compose graph declared.
 */
fun deepLinkDestination(uri: Uri): Destination? {
    if (uri.scheme == null) return null
    val host = uri.host ?: return null
    fun q(name: String): String? = uri.getQueryParameter(name)
    return when ("$TB_LITE_DOMAIN://$host") {
        "$TB_LITE_DOMAIN://history" -> Destination.History
        "$TB_LITE_DOMAIN://notifications" -> Destination.Notification(
            type = q("type")?.toIntOrNull() ?: 0,
        )
        "$TB_LITE_DOMAIN://forum" -> Destination.Forum(
            forumName = q("forumName") ?: return null,
            avatar = q("avatar"),
            transitionKey = q("transitionKey"),
        )
        "$TB_LITE_DOMAIN://favorite" -> Destination.ThreadStore
        "$TB_LITE_DOMAIN://search" -> Destination.Search(
            keyword = q("keyword").orEmpty(),
        )
        else -> null
    }
}
