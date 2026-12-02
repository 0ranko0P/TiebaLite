package com.huanchengfly.tieba.post.core.network.model

import com.huanchengfly.tieba.post.core.network.session.OAIDProvider
import com.huanchengfly.tieba.post.core.network.util.LenientJson
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OAID(
    @SerialName("v")
    val encodedOAID: String,
    @SerialName("sc")
    val statusCode: Int,
    @SerialName("sup")
    val support: Int,
    val isTrackLimited: Int,
) {
    constructor(oaidProvider: OAIDProvider): this(
        encodedOAID = oaidProvider.encodedOAID,
        statusCode = oaidProvider.statusCode,
        support = if (oaidProvider.isOAIDSupported) 1 else 0,
        isTrackLimited = if (oaidProvider.isTrackLimited) 1 else 0,
    )

    fun toJson(): String = LenientJson.encodeToString(this)
}
