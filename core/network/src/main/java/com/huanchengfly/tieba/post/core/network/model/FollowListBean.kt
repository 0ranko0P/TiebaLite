package com.huanchengfly.tieba.post.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FollowListBean(
    @SerialName("pn")
    val pageNum: Int = 1,
    @SerialName("has_more")
    val hasMore: Int = 0,
    @SerialName("total_follow_num")
    val totalFollowNum: Int = 0,
    @SerialName("tips_text")
    val tipsText: String? = null,
    @SerialName("follow_list")
    var followList: List<FollowUserBean> = emptyList(),
) {

    @Serializable
    data class FollowUserBean(
        @SerialName("bazhu_grade")
        val bazhuGrade: BazhuGradeBean? = null,
        val intro: String? = null,
        @SerialName("has_concerned")
        val hasConcerned: Int = 0,
        @SerialName("follow_from")
        val followFrom: String? = null,
        val id: Long = 0,
        val name: String? = "",
        @SerialName("name_show")
        val nameShow: String? = "",
        val portrait: String? = null,
        @SerialName("display_auth_type")
        val displayAuthType: Int = 0,
    )

    @Serializable
    data class BazhuGradeBean(
        val desc: String? = null,
        val level: String? = null,
    )
}
