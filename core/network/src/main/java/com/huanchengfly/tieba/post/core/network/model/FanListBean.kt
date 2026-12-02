package com.huanchengfly.tieba.post.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FanListBean(
    val page: PageBean = PageBean(),
    @SerialName("user_list")
    val userList: List<FanUserBean> = emptyList(),
    @SerialName("error_code")
    val errorCode: Int = 0,
    @SerialName("error_msg")
    val errorMsg: String? = null,
    @SerialName("tips_text")
    val tipsText: String? = null,
    val time: Long = 0,
) {

    @Serializable
    data class PageBean(
        @SerialName("current_page")
        val currentPage: Int = 1,
        @SerialName("total_count")
        val totalCount: Int = 0,
        @SerialName("total_page")
        val totalPage: Int = 1,
        @SerialName("has_more")
        val hasMore: Int = 0,
    )

    @Serializable
    data class FanUserBean(
        val id: Long = 0,
        val name: String? = null,
        @SerialName("name_show")
        val nameShow: String? = null,
        val intro: String? = null,
        val portrait: String? = null,
        @SerialName("follow_time")
        val followTime: Int = 0,
        @SerialName("has_concerned")
        val hasConcerned: Int = 0,
    )
}
