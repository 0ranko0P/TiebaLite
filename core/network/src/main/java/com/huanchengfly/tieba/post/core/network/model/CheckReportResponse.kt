package com.huanchengfly.tieba.post.core.network.model

import kotlinx.serialization.Serializable

/** Where to report a post: a web page the server prepares. */
@Serializable
data class CheckReportResponse(
    val errno: Int = 0,
    val errmsg: String = "",
    val data: Data = Data(),
) {
    @Serializable
    data class Data(val url: String = "")
}