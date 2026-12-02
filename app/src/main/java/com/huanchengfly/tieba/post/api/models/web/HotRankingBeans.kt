package com.huanchengfly.tieba.post.api.models.web

import com.google.gson.annotations.SerializedName

/** 帖子日榜（c/f/material/threadbang），Oolong 同款 web JSON 接口。 */
data class ThreadRankingResponse(val data: Data? = null) {
    data class Data(@SerializedName("tab_list") val tabs: List<Tab> = emptyList())

    data class Tab(
        val name: String = "",
        @SerializedName("tab_code") val code: String = "",
        @SerializedName("sort_rule") val rule: String = "",
        @SerializedName("label_list") val labels: List<String> = emptyList(),
        @SerializedName("thread_list") val threads: List<WebThread> = emptyList(),
    )
}

/** 贴吧日榜（c/f/material/forumbang）。 */
data class ForumRankingResponse(val data: Data? = null) {
    data class Data(@SerializedName("tab_list") val tabs: List<Tab> = emptyList())

    data class Tab(
        val name: String = "",
        @SerializedName("tab_code") val code: String = "",
        @SerializedName("sort_rule") val rule: String = "",
        @SerializedName("forum_list") val forums: List<Forum> = emptyList(),
    )

    data class Forum(
        @SerializedName("forum_id") val id: Long = 0,
        @SerializedName("forum_name") val name: String = "",
        val avatar: String = "",
        @SerializedName("member_count") val members: Long = 0,
        @SerializedName("is_like") val liked: Int = 0,
        @SerializedName("score_desc") val score: String = "",
    )
}

/** web 榜单页返回的帖子，字段与客户端列表 JSON 同源。 */
data class WebThread(
    val id: Long = 0,
    val tid: Long = 0,
    val title: String = "",
    @SerializedName("is_ntitle") val noTitle: Int = 0,
    val author: WebUser? = null,
    @SerializedName("author_id") val authorId: Long = 0,
    val fid: Long = 0,
    val fname: String = "",
    @SerializedName("forum_info") val forum: WebForum? = null,
    @SerializedName("create_time") val createTime: Long = 0,
    @SerializedName("last_time_int") val lastTime: Long = 0,
    @SerializedName("rich_abstract") val richAbstract: List<WebContent> = emptyList(),
    @SerializedName("first_post_id") val firstPostId: Long = 0,
    val media: List<WebMedia> = emptyList(),
    @SerializedName("reply_num") val replyCount: Int = 0,
    @SerializedName("share_num") val shareCount: Long = 0,
    @SerializedName("agree_num") val agreeCount: Long = 0,
    val agree: WebAgree? = null,
    @SerializedName("is_good") val good: Int = 0,
    @SerializedName("is_top") val top: Int = 0,
)

data class WebUser(
    val id: Long = 0,
    val name: String = "",
    @SerializedName("name_show") val nameShow: String = "",
    val portrait: String = "",
)

data class WebForum(val id: Long = 0, val name: String = "", val avatar: String = "")

data class WebAgree(@SerializedName("has_agree") val agreed: Int = 0)

/** PbContent 的 JSON 形态。 */
data class WebContent(
    val type: Int = 0,
    val text: String = "",
    val link: String = "",
    val c: String = "",
    val src: String = "",
    val bsize: String = "",
    @SerializedName("cdn_src") val cdnSrc: String = "",
    @SerializedName("big_cdn_src") val bigCdnSrc: String = "",
    @SerializedName("origin_src") val originSrc: String = "",
    @SerializedName("origin_size") val originSize: Int = 0,
)

/**
 * 榜单帖的 media 数组。注意它和 [WebContent]（rich_abstract 里的图片元素）字段不同：
 * media 用的是客户端 JSON 的 `big_pic / src_pic / origin_pic`，
 * 而 `cdn_src / big_cdn_src / origin_src` 属于 rich_abstract。
 */
data class WebMedia(
    val type: Int = 0,
    @SerializedName("big_pic") val bigPic: String = "",
    @SerializedName("src_pic") val srcPic: String = "",
    @SerializedName("origin_pic") val originPic: String = "",
    @SerializedName("origin_size") val originSize: Int = 0,
    @SerializedName("post_id") val postId: Long = 0,
    @SerializedName("dynamic_pic") val dynamicPic: String = "",
    @SerializedName("is_long_pic") val isLongPic: Int = 0,
    @SerializedName("show_original_btn") val showOriginalBtn: Int = 0,
    val width: Int = 0,
    val height: Int = 0,
)