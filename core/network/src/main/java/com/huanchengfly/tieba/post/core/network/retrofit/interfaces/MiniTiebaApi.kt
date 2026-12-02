package com.huanchengfly.tieba.post.core.network.retrofit.interfaces

import com.huanchengfly.tieba.post.core.network.Header
import com.huanchengfly.tieba.post.core.network.model.AgreeBean
import com.huanchengfly.tieba.post.core.network.model.LikeForumResponse
import com.huanchengfly.tieba.post.core.network.model.PicPageBean
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Headers
import retrofit2.http.POST

/**
 * Retrofit API declaration for Mini Tieba Network API
 *
 * @author HuanChengFly
 * @since 4.0.0 Alpha 16
 */
internal interface MiniTiebaApi {

    @Headers("${Header.FORCE_LOGIN}: ${Header.FORCE_LOGIN_TRUE}")
    @POST("/c/c/agree/opAgree")
    @FormUrlEncoded
    suspend fun opAgree(
        @Field("thread_id") threadId: String,
        @Field("post_id") postId: String,
        @Field("agree_type") agreeType: Int = 2,
        @Field("obj_type") objType: Int = 3,
        @Field("op_type") opType: Int = 0,
        @retrofit2.http.Header("client_user_token") clientUserToken: String?,
        @Field("cuid_gid") cuidGid: String = "",
        @Field("tbs") tbs: String?,
        @Field("stoken") stoken: String?,
    ): AgreeBean

    @Headers("${Header.FORCE_LOGIN}: ${Header.FORCE_LOGIN_TRUE}")
    @POST("/c/c/agree/opAgree")
    @FormUrlEncoded
    suspend fun disagree(
        @Field("post_id") postId: String,
        @Field("thread_id") threadId: String,
        @retrofit2.http.Header("client_user_token") client_user_token: String?,
        @Field("_client_version") client_version: String = "8.0.8.0",
        @retrofit2.http.Header(Header.USER_AGENT) user_agent: String = "bdtb for Android $client_version",
        @Field("cuid_gid") cuid_gid: String = "",
        @Field("agree_type") agree_type: Int = 5,
        @Field("obj_type") obj_type: Int = 3,
        @Field("op_type") op_type: Int = 1,
        @Field("tbs") tbs: String,
        @Field("stoken") stoken: String,
    ): AgreeBean

    @POST("/c/f/pb/picpage")
    @FormUrlEncoded
    suspend fun picPage(
        @Field("forum_id") forumId: String,
        @Field("kw") forumName: String,
        @Field("tid") threadId: String,
        @Field("pic_id") picId: String,
        @Field("pic_index") picIndex: String,
        @Field("obj_type") objType: String,
        @Field("page_name") page_name: String = "PB",
        @Field("next") next: Int = 10,
        @Field("user_id") myUid: String?,
        @Field("scr_h") scr_h: String,
        @Field("scr_w") scr_w: String,
        @Field("q_type") q_type: Int = 2,
        @Field("prev") prev: Int,
        @Field("not_see_lz") not_see_lz: Int
    ): PicPageBean

    @Headers("${Header.FORCE_LOGIN}: ${Header.FORCE_LOGIN_TRUE}")
    @POST("/c/c/forum/like")
    @FormUrlEncoded
    suspend fun likeForum(
        @Field("fid") forumId: String,
        @Field("kw") forumName: String,
        @Field("tbs") tbs: String?,
    ): LikeForumResponse
}
