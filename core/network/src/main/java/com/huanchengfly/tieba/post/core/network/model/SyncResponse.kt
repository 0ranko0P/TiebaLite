package com.huanchengfly.tieba.post.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** The ids the server assigns to this installation. */
@Serializable
data class SyncResponse(
    val client: Client = Client(),
    @SerialName("wl_config")
    val wlConfig: WlConfig = WlConfig(),
) {
    @Serializable
    data class Client(
        @SerialName("client_id")
        val clientId: String = ""
    )

    @Serializable
    data class WlConfig(
        @SerialName("sample_id")
        val sampleId: String = ""
    )
}