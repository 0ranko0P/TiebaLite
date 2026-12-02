package com.huanchengfly.tieba.post.api.retrofit.interfaces

import com.huanchengfly.tieba.post.api.models.web.ForumRankingResponse
import com.huanchengfly.tieba.post.api.models.web.ThreadRankingResponse
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.QueryMap

/** 日榜 web JSON 接口（Oolong HotListService 同款），参数走 signed web query。 */
interface HotRankingApi {
    @Headers(
        "Accept: application/json, text/plain, */*",
        "X-Requested-With: XMLHttpRequest",
        "Referer: https://tieba.baidu.com/mo/q/hybrid-usergrow-base/informativeTab",
    )
    @GET("c/f/material/threadbang")
    suspend fun threadRanking(@QueryMap params: Map<String, String>): ThreadRankingResponse

    @Headers(
        "Accept: application/json, text/plain, */*",
        "X-Requested-With: XMLHttpRequest",
        "Referer: https://tieba.baidu.com/mo/q/hybrid-usergrow-base/informativeTab",
    )
    @GET("c/f/material/forumbang")
    suspend fun forumRanking(@QueryMap params: Map<String, String>): ForumRankingResponse
}