package com.huanchengfly.tieba.post.ui.models.message

import androidx.compose.runtime.Immutable
import com.huanchengfly.tieba.post.core.network.model.MessageListBean.FeedItem.User

/**
 * UI Model of [User]
 * */
@Immutable
class ReplyUser(
    val id: Long,
    val nameShow: String,
    val avatarUrl: String?,
    val isFans: Boolean
)