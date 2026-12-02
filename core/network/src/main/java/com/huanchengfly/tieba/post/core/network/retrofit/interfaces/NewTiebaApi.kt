package com.huanchengfly.tieba.post.core.network.retrofit.interfaces

import com.huanchengfly.tieba.post.core.network.Header
import com.huanchengfly.tieba.post.core.network.model.MessageListBean
import com.huanchengfly.tieba.post.core.network.model.MsgBean
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Headers
import retrofit2.http.POST

internal interface NewTiebaApi {

    @Headers("${Header.FORCE_LOGIN}: ${Header.FORCE_LOGIN_TRUE}")
    @POST("/c/s/msg")
    @FormUrlEncoded
    suspend fun msg(
        @Field("bookmark") bookmark: Int = 1
    ): MsgBean

    @Headers("${Header.FORCE_LOGIN}: ${Header.FORCE_LOGIN_TRUE}")
    @POST("/c/u/feed/replyme")
    @FormUrlEncoded
    suspend fun replyMe(
        @Field("pn") page: Int = 0
    ): MessageListBean

    @Headers("${Header.FORCE_LOGIN}: ${Header.FORCE_LOGIN_TRUE}")
    @POST("/c/u/feed/atme")
    @FormUrlEncoded
    suspend fun atMe(
        @Field("pn") page: Int = 0
    ): MessageListBean

    @Headers("${Header.FORCE_LOGIN}: ${Header.FORCE_LOGIN_TRUE}")
    @POST("/c/u/feed/agreeme")
    @FormUrlEncoded
    suspend fun agreeMe(
        @Field("pn") page: Int = 0
    ): MessageListBean
}