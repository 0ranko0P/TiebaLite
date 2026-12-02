package com.huanchengfly.tieba.post.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GetUserBlackInfoBean(
    @SerialName("perm_list")
    val permList: PermissionListBean? = null,
    @SerialName("is_black_white")
    val isBlackWhite: Int = -1,
)