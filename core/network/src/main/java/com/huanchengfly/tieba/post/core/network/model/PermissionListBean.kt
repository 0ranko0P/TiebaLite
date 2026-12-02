package com.huanchengfly.tieba.post.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class PermissionListBean(
    val follow: Int = 0,
    val interact: Int = 0,
    val chat: Int = 0
)