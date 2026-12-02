package com.huanchengfly.tieba.post.api.retrofit.interfaces

import com.huanchengfly.tieba.post.api.models.web.CancelDislikeResponse
import com.huanchengfly.tieba.post.api.models.web.DislikedForumsResponse
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.QueryMap

/** 推荐中屏蔽的吧（Oolong DislikedForumService 同款），参数走 signed web query。 */
interface DislikedForumApi {
    @Headers(
        "Accept: application/json, text/plain, */*",
        "X-Requested-With: XMLHttpRequest",
        "Referer: https://tieba.baidu.com/mo/q/hybrid-main-service/forumBlock/hybrid?nonavigationbar=1&customfullscreen=1&nohead=1&skin=default",
    )
    @GET("c/u/user/getDislikeList")
    suspend fun list(@QueryMap params: Map<String, String>): DislikedForumsResponse

    @Headers(
        "Accept: application/json, text/plain, */*",
        "X-Requested-With: XMLHttpRequest",
        "Referer: https://tieba.baidu.com/mo/q/hybrid-main-service/forumBlock/hybrid?nonavigationbar=1&customfullscreen=1&nohead=1&skin=default",
    )
    @GET("c/c/excellent/submitCancelDislike")
    suspend fun cancel(@QueryMap params: Map<String, String>): CancelDislikeResponse
}
