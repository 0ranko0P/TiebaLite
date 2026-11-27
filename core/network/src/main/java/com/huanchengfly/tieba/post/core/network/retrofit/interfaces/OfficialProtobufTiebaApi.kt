package com.huanchengfly.tieba.post.core.network.retrofit.interfaces

import com.huanchengfly.tieba.post.core.network.model.protos.addPost.AddPostResponse
import com.huanchengfly.tieba.post.core.network.model.protos.addPollPost.AddPollPostReponse
import com.huanchengfly.tieba.post.core.network.model.protos.addThread.AddThreadResponse
import com.huanchengfly.tieba.post.core.network.model.protos.forumGuide.ForumGuideResponse
import com.huanchengfly.tieba.post.core.network.model.protos.forumRecommend.ForumRecommendResponse
import com.huanchengfly.tieba.post.core.network.model.protos.forumRuleDetail.ForumRuleDetailResponse
import com.huanchengfly.tieba.post.core.network.model.protos.frsPage.FrsPageResponse
import com.huanchengfly.tieba.post.core.network.model.protos.GeneralTabList.GeneralTabListResponse
import com.huanchengfly.tieba.post.core.network.model.protos.agreeMe.AgreeMeResponse
import com.huanchengfly.tieba.post.core.network.model.protos.getBawuInfo.GetBawuInfoResponse
import com.huanchengfly.tieba.post.core.network.model.protos.getForumDetail.GetForumDetailResponse
import com.huanchengfly.tieba.post.core.network.model.protos.getHistoryForum.GetHistoryForumResponse
import com.huanchengfly.tieba.post.core.network.model.protos.getLevelInfo.GetLevelInfoResponse
import com.huanchengfly.tieba.post.core.network.model.protos.getMemberInfo.GetMemberInfoResponse
import com.huanchengfly.tieba.post.core.network.model.protos.getUserInfo.GetUserInfoResponse
import com.huanchengfly.tieba.post.core.network.model.protos.hotThreadList.HotThreadListResponse
import com.huanchengfly.tieba.post.core.network.model.protos.pbFloor.PbFloorResponse
import com.huanchengfly.tieba.post.core.network.model.protos.pbPage.PbPageResponse
import com.huanchengfly.tieba.post.core.network.model.protos.personalized.PersonalizedResponse
import com.huanchengfly.tieba.post.core.network.model.protos.profile.ProfileResponse
import com.huanchengfly.tieba.post.core.network.model.protos.searchSug.SearchSugResponse
import com.huanchengfly.tieba.post.core.network.model.protos.threadList.ThreadListResponse
import com.huanchengfly.tieba.post.core.network.model.protos.topicList.TopicListResponse
import com.huanchengfly.tieba.post.core.network.model.protos.userLike.UserLikeResponse
import com.huanchengfly.tieba.post.core.network.model.protos.userPost.UserPostResponse
import com.huanchengfly.tieba.post.core.network.retrofit.body.MyMultipartBody
import kotlinx.coroutines.flow.Flow
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * Retrofit API declaration for Protobuf Tieba Network API
 *
 * @author HuanChengFly
 * @since 4.0.0 Dev 12
 */
internal interface OfficialProtobufTiebaApi {

    @POST("c/u/feed/agreeme?cmd=309593&format=protobuf")
    suspend fun agreeMe(
        @Body body: MyMultipartBody,
    ): AgreeMeResponse

    @POST("/c/f/excellent/personalized?cmd=309264")
    fun personalizedFlow(
        @Body body: MyMultipartBody,
    ): Flow<PersonalizedResponse>

    @POST("/c/f/concern/userlike?cmd=309474")
    fun userLikeFlow(
        @Body body: MyMultipartBody,
    ): Flow<UserLikeResponse>

    @POST("/c/f/forum/hotThreadList?cmd=309661")
    fun hotThreadListFlow(
        @Body body: MyMultipartBody,
    ): Flow<HotThreadListResponse>

    @POST("/c/f/recommend/topicList?cmd=309289")
    fun topicListFlow(
        @Body body: MyMultipartBody,
    ): Flow<TopicListResponse>

    @POST("/c/f/forum/forumrecommend?cmd=303011")
    fun forumRecommendFlow(
        @Body body: MyMultipartBody,
    ): Flow<ForumRecommendResponse>

    @POST("/c/f/forum/forumGuide?cmd=309683&format=protobuf")
    fun forumGuideFlow(
        @Body body: MyMultipartBody,
    ): Flow<ForumGuideResponse>

    @POST("/c/f/frs/page?cmd=301001")
    fun frsPageFlow(
        @Body body: MyMultipartBody,
        @Header("forum_name") forumName: String? = null,
    ): Flow<FrsPageResponse>

    @POST("/c/f/frs/threadlist?cmd=301002")
    fun threadListFlow(
        @Body body: MyMultipartBody,
    ): Flow<ThreadListResponse>

    @POST("/c/u/user/profile?cmd=303012&format=protobuf")
    fun profileFlow(
        @Body body: MyMultipartBody,
    ): Flow<ProfileResponse>

    @POST("/c/f/pb/page?cmd=302001&format=protobuf")
    fun pbPageFlow(
        @Body body: MyMultipartBody,
    ): Flow<PbPageResponse>

    @POST("/c/f/pb/floor?cmd=302002&format=protobuf")
    fun pbFloorFlow(
        @Body body: MyMultipartBody,
    ): Flow<PbFloorResponse>

    @POST("/c/c/post/add?cmd=309731&format=protobuf")
    fun addPostFlow(
        @Body body: MyMultipartBody,
    ): Flow<AddPostResponse>

    @POST("/c/c/thread/add?cmd=309730&format=protobuf")
    fun addThreadFlow(
        @Body body: MyMultipartBody,
    ): Flow<AddThreadResponse>

    @POST("/c/s/searchSug?cmd=309438&format=protobuf")
    fun searchSugFlow(
        @Body body: MyMultipartBody,
    ): Flow<SearchSugResponse>

    @POST("/c/f/forum/getforumdetail?cmd=303021&format=protobuf")
    fun getForumDetailFlow(
        @Body body: MyMultipartBody,
    ): Flow<GetForumDetailResponse>

    @POST("/c/f/forum/getBawuInfo?cmd=301007&format=protobuf")
    fun getBawuInfoFlow(
        @Body body: MyMultipartBody,
    ): Flow<GetBawuInfoResponse>

    @POST("/c/f/forum/getLevelInfo?cmd=301005&format=protobuf")
    fun getLevelInfoFlow(
        @Body body: MyMultipartBody,
    ): Flow<GetLevelInfoResponse>

    @POST("/c/f/forum/getMemberInfo?cmd=301004&format=protobuf")
    fun getMemberInfoFlow(
        @Body body: MyMultipartBody,
    ): Flow<GetMemberInfoResponse>

    @POST("/c/f/forum/forumRuleDetail?cmd=309690&format=protobuf")
    fun forumRuleDetailFlow(
        @Body body: MyMultipartBody,
    ): Flow<ForumRuleDetailResponse>

    @POST("/c/u/feed/userpost?cmd=303002&format=protobuf")
    fun userPostFlow(
        @Body body: MyMultipartBody,
    ): Flow<UserPostResponse>

    @POST("/c/u/user/getuserinfo?cmd=303024&format=protobuf")
    fun getUserInfoFlow(
        @Body body: MyMultipartBody,
    ): Flow<GetUserInfoResponse>

    @POST("/c/f/forum/gethistoryforum?cmd=309601&format=protobuf")
    fun getHistoryForumFlow(
        @Body body: MyMultipartBody,
    ): Flow<GetHistoryForumResponse>

    @POST("/c/c/post/addPollPost?cmd=309006&format=protobuf")
    fun addPollPostProtobuf(
        @Body body: MyMultipartBody,
    ): Flow<AddPollPostReponse>

    @POST("/c/f/frs/generalTabList?cmd=309622&format=protobuf")
    fun generalTabListFlow(
        @Body body: MyMultipartBody,
    ): Flow<GeneralTabListResponse>
}