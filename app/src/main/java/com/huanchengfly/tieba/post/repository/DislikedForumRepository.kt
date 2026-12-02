package com.huanchengfly.tieba.post.repository

import androidx.compose.runtime.Immutable
import com.huanchengfly.tieba.post.api.DislikedForumQuery
import com.huanchengfly.tieba.post.api.retrofit.RetrofitTiebaApi
import com.huanchengfly.tieba.post.utils.AccountUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** 服务端记录的「推荐中屏蔽的吧」，与本地屏蔽规则（[BlockRepository]）是两套东西。 */
@Immutable
data class DislikedForum(
    val id: Long,
    val name: String,
    val avatar: String,
    val slogan: String,
)

@Singleton
class DislikedForumRepository @Inject constructor() {

    /** 第 [page] 页（从 1 起），返回列表与是否还有下一页。 */
    suspend fun forums(page: Int): Pair<List<DislikedForum>, Boolean> = withContext(Dispatchers.IO) {
        val uid = requireNotNull(AccountUtil.getUid()) { "Not signed in" }
        val response = RetrofitTiebaApi.DISLIKED_FORUM_API.list(
            DislikedForumQuery.signed(
                listOf("user_id" to uid, "pn" to page.toString(), "rn" to "20")
            )
        )
        val forums = response.forums.orEmpty().mapNotNull { bean ->
            val id = bean.forumId?.toLongOrNull() ?: return@mapNotNull null
            DislikedForum(
                id = id,
                name = bean.forumName.orEmpty(),
                avatar = bean.avatar.orEmpty(),
                slogan = bean.slogan.orEmpty(),
            )
        }
        forums to (response.hasMore == "1" && forums.isNotEmpty())
    }

    /** 取消屏蔽，让这个吧重新进入推荐。 */
    suspend fun cancel(forumId: Long): Unit = withContext(Dispatchers.IO) {
        val uid = requireNotNull(AccountUtil.getUid()) { "Not signed in" }
        RetrofitTiebaApi.DISLIKED_FORUM_API.cancel(
            DislikedForumQuery.signed(
                listOf("forum_id" to forumId.toString(), "user_id" to uid)
            )
        )
    }
}
