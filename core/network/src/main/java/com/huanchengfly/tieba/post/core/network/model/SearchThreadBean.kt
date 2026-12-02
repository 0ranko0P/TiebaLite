package com.huanchengfly.tieba.post.core.network.model

import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SearchThreadBean(
    @SerialName("no")
    val errorCode: Int = 0,
    @SerialName("error")
    val errorMsg: String = "",
    val data: DataBean? = null,
) {

    @Serializable
    data class DataBean(
        @SerialName("has_more")
        val hasMore: Int,
        @SerialName("current_page")
        val currentPage: Int,
        @SerialName("post_list")
        val postList: List<ThreadInfoBean> = emptyList(),
    )

    /**
     * Note: Server returns formatted Tieba short number, handle carefully.
     *
     * @see [com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString]
     * @see [com.huanchengfly.tieba.post.utils.StringUtil.tiebaNumToLong]
     * */
    @Serializable
    data class ThreadInfoBean(
        val tid: Long,
        val pid: Long,
        val cid: Long,
        val title: String,
        val content: String?,
        val time: Long,
        @SerialName("modified_time")
        val modifiedTime: Long,
        @SerialName("post_num")
        val postNum: String,
        @SerialName("like_num")
        val likeNum: String,
        @SerialName("share_num")
        val shareNum: String,
        @SerialName("forum_id")
        val forumId: Long,
        @SerialName("forum_name")
        val forumName: String,
        val user: UserInfoBean,
        @SerialName("forum_info")
        val forumInfo: ForumInfo,
        val media: List<MediaInfo>? = null,
        @SerialName("main_post")
        val mainPost: MainPost? = null,
        @SerialName("post_info")
        val postInfo: PostInfo? = null,
    )

    @Serializable
    data class MediaInfo(
        val type: String,
        val size: String? = null,
        val width: Int? = null, // 一些古老视频的尺寸为 null, 一些古老图片的尺寸为 0
        val height: Int? = null,
        @SerialName("water_pic")
        val waterPic: String? = null,
        @SerialName("small_pic")
        val smallPic: String? = null,
        @SerialName("big_pic")
        val bigPic: String? = null,
        val src: String? = null,
        val vsrc: String? = null,
        val vhsrc: String? = null,
        val vpic: String? = null,
    ) {
        companion object {
            const val TYPE_PICTURE = "pic"
            const val TYPE_VIDEO = "flash"
        }
    }

    @Serializable
    data class MainPost(
        val title: String,
        val content: String,
        val tid: Long,
        val user: UserInfoBean,
    )

    @Serializable
    data class PostInfo(
        val tid: Long,
        val pid: Long,
        val title: String,
        val content: String,
        val user: UserInfoBean,
    )

    @Serializable
    data class ForumInfo(
        @SerialName("forum_name")
        val forumName: String,
        val avatar: String,
    )

    @Serializable
    data class UserInfoBean(
        @SerialName("user_name")
        val userName: String? = null,
        @SerialName("show_nickname")
        val showNickname: String? = null,
        @SerialName("user_id")
        val userId: Long? = null,
        val portrait: String? = null,
    )
}
