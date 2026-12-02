package com.huanchengfly.tieba.post.api.models.web

import com.google.gson.annotations.SerializedName

/** c/u/user/getDislikeList：账号在推荐里屏蔽掉的吧。 */
data class DislikedForumsResponse(
    @SerializedName("forum_list") val forums: List<DislikedForumBean>? = null,
    /** 字符串 "1" 表示还有下一页。 */
    @SerializedName("has_more") val hasMore: String? = null,
)

data class DislikedForumBean(
    /** 注意服务端给的是字符串，不是数字。 */
    @SerializedName("forum_id") val forumId: String? = null,
    @SerializedName("forum_name") val forumName: String? = null,
    val avatar: String? = null,
    val slogan: String? = null,
)

/** c/c/excellent/submitCancelDislike 只关心是否成功，错误码留着排查用。 */
data class CancelDislikeResponse(
    @SerializedName("error_code") val errorCode: Int = 0,
    @SerializedName("error_msg") val errorMsg: String? = null,
)
