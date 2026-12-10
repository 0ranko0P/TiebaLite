package com.huanchengfly.tieba.post.core.network.retrofit.impls

import android.text.TextUtils
import com.huanchengfly.tieba.post.core.common.ktx.booleanToString
import com.huanchengfly.tieba.post.core.common.ktx.urlEncode
import com.huanchengfly.tieba.post.core.network.ClientVersion
import com.huanchengfly.tieba.post.core.network.Param
import com.huanchengfly.tieba.post.core.network.exception.TiebaNotLoggedInException
import com.huanchengfly.tieba.post.core.network.model.AgreeBean
import com.huanchengfly.tieba.post.core.network.model.CheckReportResponse
import com.huanchengfly.tieba.post.core.network.model.FanListBean
import com.huanchengfly.tieba.post.core.network.model.FollowBean
import com.huanchengfly.tieba.post.core.network.model.FollowListBean
import com.huanchengfly.tieba.post.core.network.model.ForumGuideBean
import com.huanchengfly.tieba.post.core.network.model.GetForumListBean
import com.huanchengfly.tieba.post.core.network.model.GetUserBlackInfoBean
import com.huanchengfly.tieba.post.core.network.model.InitNickNameBean
import com.huanchengfly.tieba.post.core.network.model.LikeForumResponse
import com.huanchengfly.tieba.post.core.network.model.LoginBean
import com.huanchengfly.tieba.post.core.network.model.MSignBean
import com.huanchengfly.tieba.post.core.network.model.MessageListBean
import com.huanchengfly.tieba.post.core.network.model.MsgBean
import com.huanchengfly.tieba.post.core.network.model.PermissionListBean
import com.huanchengfly.tieba.post.core.network.model.PicPageBean
import com.huanchengfly.tieba.post.core.network.model.SearchForumBean
import com.huanchengfly.tieba.post.core.network.model.SearchThreadBean
import com.huanchengfly.tieba.post.core.network.model.SearchUserBean
import com.huanchengfly.tieba.post.core.network.model.SignResultBean
import com.huanchengfly.tieba.post.core.network.model.SyncResponse
import com.huanchengfly.tieba.post.core.network.model.ThreadStoreResponse
import com.huanchengfly.tieba.post.core.network.model.TopicDetailBean
import com.huanchengfly.tieba.post.core.network.model.UserLikeForumBean
import com.huanchengfly.tieba.post.core.network.model.protos.GeneralTabList.GeneralTabListRequest
import com.huanchengfly.tieba.post.core.network.model.protos.GeneralTabList.GeneralTabListRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.GeneralTabList.GeneralTabListResponse
import com.huanchengfly.tieba.post.core.network.model.protos.addPollPost.AddPollPostReponse
import com.huanchengfly.tieba.post.core.network.model.protos.addPollPost.AddPollPostRequest
import com.huanchengfly.tieba.post.core.network.model.protos.addPollPost.AddPollPostRequestDate
import com.huanchengfly.tieba.post.core.network.model.protos.addPost.AddPostRequest
import com.huanchengfly.tieba.post.core.network.model.protos.addPost.AddPostRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.addPost.AddPostResponse
import com.huanchengfly.tieba.post.core.network.model.protos.addThread.AddThreadRequest
import com.huanchengfly.tieba.post.core.network.model.protos.addThread.AddThreadRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.addThread.AddThreadResponse
import com.huanchengfly.tieba.post.core.network.model.protos.agreeMe.AgreeMeRequest
import com.huanchengfly.tieba.post.core.network.model.protos.agreeMe.AgreeMeRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.agreeMe.AgreeMeResponse
import com.huanchengfly.tieba.post.core.network.model.protos.forumGuide.ForumGuideRequest
import com.huanchengfly.tieba.post.core.network.model.protos.forumGuide.ForumGuideRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.forumGuide.ForumGuideResponse
import com.huanchengfly.tieba.post.core.network.model.protos.forumRecommend.ForumRecommendRequest
import com.huanchengfly.tieba.post.core.network.model.protos.forumRecommend.ForumRecommendRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.forumRecommend.ForumRecommendResponse
import com.huanchengfly.tieba.post.core.network.model.protos.forumRuleDetail.ForumRuleDetailRequest
import com.huanchengfly.tieba.post.core.network.model.protos.forumRuleDetail.ForumRuleDetailRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.forumRuleDetail.ForumRuleDetailResponse
import com.huanchengfly.tieba.post.core.network.model.protos.frsPage.FrsPageRequest
import com.huanchengfly.tieba.post.core.network.model.protos.frsPage.FrsPageRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.frsPage.FrsPageResponse
import com.huanchengfly.tieba.post.core.network.model.protos.getBawuInfo.GetBawuInfoRequest
import com.huanchengfly.tieba.post.core.network.model.protos.getBawuInfo.GetBawuInfoRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.getBawuInfo.GetBawuInfoResponse
import com.huanchengfly.tieba.post.core.network.model.protos.getForumDetail.GetForumDetailRequest
import com.huanchengfly.tieba.post.core.network.model.protos.getForumDetail.GetForumDetailRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.getForumDetail.GetForumDetailResponse
import com.huanchengfly.tieba.post.core.network.model.protos.getHistoryForum.GetHistoryForumRequest
import com.huanchengfly.tieba.post.core.network.model.protos.getHistoryForum.GetHistoryForumRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.getHistoryForum.GetHistoryForumResponse
import com.huanchengfly.tieba.post.core.network.model.protos.getLevelInfo.GetLevelInfoRequest
import com.huanchengfly.tieba.post.core.network.model.protos.getLevelInfo.GetLevelInfoRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.getLevelInfo.GetLevelInfoResponse
import com.huanchengfly.tieba.post.core.network.model.protos.getMemberInfo.GetMemberInfoRequest
import com.huanchengfly.tieba.post.core.network.model.protos.getMemberInfo.GetMemberInfoRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.getMemberInfo.GetMemberInfoResponse
import com.huanchengfly.tieba.post.core.network.model.protos.getUserInfo.GetUserInfoRequest
import com.huanchengfly.tieba.post.core.network.model.protos.getUserInfo.GetUserInfoRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.getUserInfo.GetUserInfoResponse
import com.huanchengfly.tieba.post.core.network.model.protos.hotThreadList.HotThreadListRequest
import com.huanchengfly.tieba.post.core.network.model.protos.hotThreadList.HotThreadListRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.hotThreadList.HotThreadListResponse
import com.huanchengfly.tieba.post.core.network.model.protos.pbFloor.PbFloorRequest
import com.huanchengfly.tieba.post.core.network.model.protos.pbFloor.PbFloorRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.pbFloor.PbFloorResponse
import com.huanchengfly.tieba.post.core.network.model.protos.pbPage.PbPageRequest
import com.huanchengfly.tieba.post.core.network.model.protos.pbPage.PbPageRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.pbPage.PbPageResponse
import com.huanchengfly.tieba.post.core.network.model.protos.personalized.PersonalizedRequest
import com.huanchengfly.tieba.post.core.network.model.protos.personalized.PersonalizedRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.personalized.PersonalizedResponse
import com.huanchengfly.tieba.post.core.network.model.protos.profile.ProfileRequest
import com.huanchengfly.tieba.post.core.network.model.protos.profile.ProfileRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.profile.ProfileResponse
import com.huanchengfly.tieba.post.core.network.model.protos.searchSug.SearchSugRequest
import com.huanchengfly.tieba.post.core.network.model.protos.searchSug.SearchSugRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.searchSug.SearchSugResponse
import com.huanchengfly.tieba.post.core.network.model.protos.threadList.AdParam
import com.huanchengfly.tieba.post.core.network.model.protos.threadList.ThreadListRequest
import com.huanchengfly.tieba.post.core.network.model.protos.threadList.ThreadListRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.threadList.ThreadListResponse
import com.huanchengfly.tieba.post.core.network.model.protos.topicList.TopicListRequest
import com.huanchengfly.tieba.post.core.network.model.protos.topicList.TopicListRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.topicList.TopicListResponse
import com.huanchengfly.tieba.post.core.network.model.protos.userLike.UserLikeRequest
import com.huanchengfly.tieba.post.core.network.model.protos.userLike.UserLikeRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.userLike.UserLikeResponse
import com.huanchengfly.tieba.post.core.network.model.protos.userPost.UserPostRequest
import com.huanchengfly.tieba.post.core.network.model.protos.userPost.UserPostRequestData
import com.huanchengfly.tieba.post.core.network.model.protos.userPost.UserPostResponse
import com.huanchengfly.tieba.post.core.network.retrofit.ITiebaApi
import com.huanchengfly.tieba.post.core.network.retrofit.RetrofitTiebaApi
import com.huanchengfly.tieba.post.core.network.retrofit.body.MyMultipartBody
import com.huanchengfly.tieba.post.core.network.session.ClientConfigProvider
import com.huanchengfly.tieba.post.core.network.session.CredentialProvider
import com.huanchengfly.tieba.post.core.network.session.DeviceInfoProvider
import com.huanchengfly.tieba.post.core.network.session.OAIDProvider
import com.huanchengfly.tieba.post.core.network.util.CacheUtil.base64Encode
import com.huanchengfly.tieba.post.core.network.util.UIDManager
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.JsonObject
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

internal class MixedTiebaApiImpl(
    internal val clientConfigProvider: ClientConfigProvider,
    internal val credentialProvider: CredentialProvider,
    internal val deviceInfoProvider: DeviceInfoProvider,
    internal val oaidProvider: OAIDProvider,
    internal val uidManager: UIDManager,
    internal val retrofitTiebaApi: RetrofitTiebaApi,
) : ITiebaApi {

    override fun personalizedProtoFlow(loadType: Int, page: Int): Flow<PersonalizedResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_V12_API.personalizedFlow(
            buildProtobufRequestBody(
                data = PersonalizedRequest(
                    PersonalizedRequestData(
                        app_pos = buildAppPosInfo(),
                        common = buildCommonRequest(clientVersion = ClientVersion.TIEBA_V12),
                        load_type = loadType,
                        pn = page,
                        need_tags = 0,
                        page_thread_count = 11,
                        pre_ad_thread_count = 0,
                        sug_count = 0,
                        tag_code = 0,
                        q_type = 1,
                        need_forumlist = 0,
                        new_net_type = 1,
                        new_install = 0,
                        request_times = 0,
                        invoke_source = "",
                        scr_dip = deviceInfoProvider.density.toDouble(),
                        scr_h = deviceInfoProvider.screenHeight,
                        scr_w = deviceInfoProvider.screenWidth
                    )
                ),
                clientVersion = ClientVersion.TIEBA_V12
            )
        )
    }

    override suspend fun opAgree(
        threadId: String,
        postId: String,
        opType: Int,
        objType: Int,
        agreeType: Int,
    ): AgreeBean =
        retrofitTiebaApi.MINI_TIEBA_API.opAgree(
            threadId,
            postId,
            opType = opType,
            clientUserToken = credentialProvider.getUid(),
            objType = objType,
            agreeType = agreeType,
            tbs = credentialProvider.getTbs(),
            stoken = credentialProvider.getSToken(),
        )

    override suspend fun disagree(
        threadId: String,
        postId: String,
        opType: Int
    ): AgreeBean =
        retrofitTiebaApi.MINI_TIEBA_API.disagree(
            postId,
            threadId,
            op_type = opType,
            client_user_token = credentialProvider.getUid(),
            tbs = credentialProvider.getTbs() ?: throw TiebaNotLoggedInException(),
            stoken = credentialProvider.getSToken() ?: throw TiebaNotLoggedInException(),
        )

    override suspend fun picPage(
        forumId: String,
        forumName: String,
        threadId: String,
        seeLz: Boolean,
        picId: String,
        picIndex: String,
        objType: String,
        prev: Boolean
    ): PicPageBean = retrofitTiebaApi.MINI_TIEBA_API.picPage(
        forumId,
        forumName,
        threadId,
        picId,
        picIndex,
        objType,
        myUid = credentialProvider.getUid(),
        scr_h = deviceInfoProvider.screenHeight.toString(),
        scr_w = deviceInfoProvider.screenWidth.toString(),
        prev = if (prev) 10 else 0,
        next = if (prev) 0 else 10,
        not_see_lz = if (seeLz) 0 else 1
    )

    override suspend fun unlikeForum(
        forumId: String,
        forumName: String,
        tbs: String
    ): JsonObject =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.unfavolike(
            forumId,
            forumName,
            tbs,
            client_user_token = credentialProvider.getUid()!!,
            stoken = credentialProvider.getSToken(),
        )

    override suspend fun likeForum(
        forumId: String,
        forumName: String,
        tbs: String
    ): LikeForumResponse =
        retrofitTiebaApi.MINI_TIEBA_API.likeForum(forumId, forumName, tbs)

    override suspend fun sign(forumId: String, forumName: String, tbs: String): SignResultBean =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.sign(forumId, forumName, tbs, client_user_token = credentialProvider.getUid()!!)

    override suspend fun delThread(
        forumId: Long,
        forumName: String,
        threadId: Long,
        tbs: String?,
        delMyThread: Boolean,
        isHide: Boolean,
    ): JsonObject =
        retrofitTiebaApi.OFFICIAL_TIEBA_API
            .delThread(
                forumId,
                forumName,
                threadId,
                tbs,
                deleteMyThread = if (delMyThread) 1 else 0,
                isFrsMask = if (isHide) 1 else 0
            )

    override suspend fun delPost(
        forumId: Long,
        forumName: String,
        threadId: Long,
        postId: Long,
        tbs: String?,
        isFloor: Boolean,
        delMyPost: Boolean
    ): JsonObject =
        retrofitTiebaApi.OFFICIAL_TIEBA_API
            .delPost(
                forumId,
                forumName,
                threadId,
                postId,
                isFloor = if (isFloor) 1 else 0,
                src = if (isFloor) 3 else 1,
                isVipDel = if (delMyPost) 0 else 1,
                deleteMyPost = if (delMyPost) 1 else 0,
                tbs = tbs
            )

    override suspend fun searchUser(
        keyword: String,
    ): SearchUserBean =
        retrofitTiebaApi.HYBRID_TIEBA_API.searchUser(keyword)

    override suspend fun msg(): MsgBean = retrofitTiebaApi.NEW_TIEBA_API.msg()

    override suspend fun threadStore(page: Int, pageSize: Int): ThreadStoreResponse =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.threadStore(
            pageSize,
            pageSize * page,
            client_user_token = credentialProvider.getUid()!!,
            stoken = credentialProvider.getSToken(),
            user_id = credentialProvider.getUid()!!,
        )

    override suspend fun removeStore(
        threadId: Long,
        forumId: Long?,
        tbs: String
    ): JsonObject =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.removeStore(
            threadId = threadId.toString(),
            forumId = forumId?.toString() ?: "null",
            tbs = tbs,
            stoken = credentialProvider.getSToken()!!,
            user_id = credentialProvider.getUid()!!,
        )

    override suspend fun removeStore(threadId: String): JsonObject =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.removeStore(
            threadId,
            tbs = credentialProvider.getTbs()!!,
            stoken = credentialProvider.getSToken()!!,
            user_id = credentialProvider.getUid()!!,
        )

    override suspend fun addStore(threadId: Long, postId: Long): JsonObject =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.addStore(
            data = """[{"pid":"$postId","status":1,"tid":"$threadId"}]""",
            stoken = credentialProvider.getSToken()!!,
            client_user_token = credentialProvider.getUid()!!,
        )

    override suspend fun replyMe(page: Int): MessageListBean =
        retrofitTiebaApi.NEW_TIEBA_API.replyMe(page)

    override suspend fun atMe(page: Int): MessageListBean =
        retrofitTiebaApi.NEW_TIEBA_API.atMe(page)

    override suspend fun agreeMe(after: Long): AgreeMeResponse =
        retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_V22_API.agreeMe(
            buildProtobufRequestBody(
                AgreeMeRequest(
                    AgreeMeRequestData(
                        common = buildCommonRequest(clientVersion = ClientVersion.TIEBA_V22),
                        id = after,
                        rn = 20,
                        scr_w = deviceInfoProvider.screenWidth,
                        scr_h = deviceInfoProvider.screenHeight,
                        scr_dip = deviceInfoProvider.density.toInt(),
                    )
                ),
                clientVersion = ClientVersion.TIEBA_V22,
                needSToken = true
            )
        )

    override suspend fun submitDislike(dislikeJson: String): JsonObject =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.submitDislike(
            dislike = dislikeJson,
            stoken = credentialProvider.getSToken()!!
        )

    override suspend fun fanList(page: Int, uid: Long?): FanListBean =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.fansList(page, uid)

    override suspend fun follow(
        portrait: String,
        tbs: String
    ): FollowBean = retrofitTiebaApi.OFFICIAL_TIEBA_API.follow(
        portrait,
        tbs,
        stoken = credentialProvider.getSToken() ?: throw TiebaNotLoggedInException(),
    )

    override suspend fun unfollow(
        portrait: String,
        tbs: String
    ): JsonObject = retrofitTiebaApi.OFFICIAL_TIEBA_API.unfollow(
        portrait,
        tbs,
        stoken = credentialProvider.getSToken() ?: throw TiebaNotLoggedInException(),
    )

    override suspend fun followList(page: Int, uid: Long): FollowListBean =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.followList(page, uid)

    override suspend fun searchForum(keyword: String): SearchForumBean =
        retrofitTiebaApi.HYBRID_TIEBA_API.searchForum(keyword)

    override suspend fun searchThread(
        keyword: String, page: Int, sort: Int,
    ): SearchThreadBean =
        retrofitTiebaApi.HYBRID_TIEBA_API.searchThread(
            keyword,
            page,
            sort,
            clientVersion = "99.9.101",
        )

    override fun topicDetailFlow(
        topicId: String,
        topicName: String,
        isNew: Int,
        isShare: Int,
        page: Int,
        pageSize: Int,
        offset: Int,
        lastId: String
    ): Flow<TopicDetailBean> =
        retrofitTiebaApi.HYBRID_TIEBA_API.topicDetailFlow(
            topicId,
            topicName,
            isNew,
            isShare,
            page,
            pageSize,
            offset,
            lastId
        )

    override suspend fun searchPost(
        keyword: String,
        forumName: String,
        forumId: Long,
        sortType: Int,
        filterType: Int,
        page: Int,
        pageSize: Int,
    ): SearchThreadBean =
        retrofitTiebaApi.HYBRID_TIEBA_API.searchThread(
            keyword,
            page,
            sortType,
            filterType,
            pageSize,
            forumName,
            ct = 2,
            isUseZonghe = null,
            clientVersion = ClientVersion.TIEBA_V12.version,
            referer = "https://tieba.baidu.com/mo/q/hybrid-usergrow-search/searchGlobal?entryPage=frs&loadingSignal=1&forumName=${forumName.urlEncode()}&forumId=$forumId&customfullscreen=1&nonavigationbar=1&cuid=${uidManager.newCUID}&cuid_galaxy2=${uidManager.newCUID}&cuid_gid=&timestamp=${System.currentTimeMillis()}&_client_version=${ClientVersion.TIEBA_V12.version}&_client_type=2"
        )

    override suspend fun checkReportPost(postId: String): CheckReportResponse =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.checkReport(
            category = "1",
            reportParam = mapOf(
                "pid" to postId
            ),
            stoken = credentialProvider.getSToken(),
        )

    override suspend fun initNickName(bduss: String, sToken: String): InitNickNameBean =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.initNickName(bduss, sToken)

    override suspend fun login(bduss: String, sToken: String): LoginBean =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.login("$bduss|", sToken, null)

    override suspend fun profileModify(
        birthdayShowStatus: Boolean,
        birthdayTime: String,
        intro: String,
        sex: String,
        nickName: String,
    ): JsonObject =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.profileModify(
            birthdayShowStatus.booleanToString(),
            birthdayTime,
            intro,
            sex,
            nickName,
            sToken  = credentialProvider.getSToken()!!,
        )

    override suspend fun imgPortrait(file: File): JsonObject {
        return retrofitTiebaApi.OFFICIAL_TIEBA_API.imgPortrait(
            MyMultipartBody.Builder("--------7da3d81520810*").apply {
                setType(MyMultipartBody.FORM)
                addFormDataPart(Param.CLIENT_VERSION, ClientVersion.TIEBA_V12.version)
                addFormDataPart("pic", "file", file.asRequestBody())
            }.build()
        )
    }

    override suspend fun getForumList(): GetForumListBean =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.getForumList(
            bduss = credentialProvider.getBduss()!!,
            stoken = credentialProvider.getSToken()!!,
            userId = credentialProvider.getUid()!!
        )

    override suspend fun mSign(
        forumIds: String,
        tbs: String
    ): MSignBean =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.mSign(
            forumIds,
            tbs,
            stoken = credentialProvider.getSToken()!!,
            userId = credentialProvider.getUid()!!
        )

    override fun userLikeFlow(
        pageTag: String,
        lastRequestUnix: Long,
        loadType: Int
    ): Flow<UserLikeResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_API.userLikeFlow(
            buildProtobufRequestBody(
                UserLikeRequest(
                    UserLikeRequestData(
                        common = buildCommonRequest(),
                        pageTag = pageTag,
                        lastRequestUnix = lastRequestUnix,
                        followType = 1,
                        loadType = loadType
                    )
                )
            )
        )
    }

    override fun hotThreadListFlow(tabCode: String): Flow<HotThreadListResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_API.hotThreadListFlow(
            buildProtobufRequestBody(
                HotThreadListRequest(
                    HotThreadListRequestData(
                        common = buildCommonRequest(),
                        tabCode = tabCode,
                        tabId = "1"
                    )
                )
            )
        )
    }

    override fun topicListFlow(): Flow<TopicListResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_API.topicListFlow(
            buildProtobufRequestBody(
                TopicListRequest(
                    TopicListRequestData(
                        common = buildCommonRequest(),
                        call_from = "newbang",
                        list_type = "all",
                        need_tab_list = "0",
                        fid = 0L
                    )
                )
            )
        )
    }

    override fun forumRecommendNewFlow(
        sortType: Int
    ): Flow<ForumRecommendResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_API.forumRecommendFlow(
            buildProtobufRequestBody(
                ForumRecommendRequest(
                    ForumRecommendRequestData(
                        common = buildCommonRequest(),
                        like_forum = 1,
                        recommend = 1,
                        sort_type = sortType,
                        topic = 0
                    )
                )
            )
        )
    }

    override fun forumGuideNewFlow(
        sortType: Int,
    ): Flow<ForumGuideResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_API.forumGuideFlow(
            buildProtobufRequestBody(
                ForumGuideRequest(
                    ForumGuideRequestData(
                        sort_type = sortType,
                        call_from = 0
                    )
                ),
                clientVersion = ClientVersion.TIEBA_V12
            ),
        )
    }

    override fun frsPage(
        forumName: String,
        page: Int,
        loadType: Int,
        sortType: Int,
        goodClassifyId: Int?
    ): Flow<FrsPageResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_V12_API.frsPageFlow(
            buildProtobufRequestBody(
                FrsPageRequest(
                    FrsPageRequestData(
                        ad_param = buildAdParam(),
                        app_pos = buildAppPosInfo(),
                        call_from = 0,
                        category_id = 0,
                        cid = goodClassifyId ?: 0,
                        common = buildCommonRequest(clientVersion = ClientVersion.TIEBA_V12),
                        ctime = 0,
                        data_size = 0,
                        hot_thread_id = 0,
                        is_default_navtab = 0,
                        is_good = if (goodClassifyId != null) 1 else 0,
                        is_selection = 0,
                        kw = forumName.urlEncode(),
                        last_click_tid = 0,
                        load_type = loadType,
                        net_error = 0,
                        pn = page,
                        q_type = 2,
                        rn = 90,
                        rn_need = 30,
                        scr_dip = deviceInfoProvider.density.toDouble(),
                        scr_h = deviceInfoProvider.screenHeight,
                        scr_w = deviceInfoProvider.screenWidth,
                        sort_type = sortType,
                        st_param = 0,
                        st_type = "recom_flist",
                        up_schema = "",
                        with_group = 1,
                        yuelaou_locate = ""
                    )
                ),
                clientVersion = ClientVersion.TIEBA_V12
            ),
            forumName = forumName.urlEncode()
        )
    }

    override fun threadList(
        forumId: Long,
        forumName: String,
        page: Int,
        sortType: Int,
        threadIds: String
    ): Flow<ThreadListResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_V12_API.threadListFlow(
            buildProtobufRequestBody(
                ThreadListRequest(
                    ThreadListRequestData(
                        ad_param = AdParam(3, 0, null),
                        app_pos = buildAppPosInfo(),
                        common = buildCommonRequest(clientVersion = ClientVersion.TIEBA_V12),
                        scr_dip = deviceInfoProvider.density.toDouble(),
                        scr_h = deviceInfoProvider.screenHeight,
                        scr_w = deviceInfoProvider.screenWidth,
                        forum_id = forumId,
                        forum_name = forumName,
                        pn = page,
                        q_type = 2,
                        user_id = credentialProvider.getUid()?.toLongOrNull(),
                        thread_ids = threadIds,
                        sort_type = sortType,
                        need_abstract = 0,
                        st_type = 0,
                        last_click_tid = 0
                    )
                ),
                clientVersion = ClientVersion.TIEBA_V12
            )
        )
    }

    override fun generalTabList(
        forumId: Long,
        forumName: String,
        tabId: Int,
        tabType: Int,
        tabName: String,
        isGeneralTab: Int,
        pn: Int,
        sortType: Int,
        lastThreadId: Long,
        isDefaultNavTab: Int,
    ): Flow<GeneralTabListResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_POST_API.generalTabListFlow(
            buildProtobufRequestBody(
                GeneralTabListRequest(
                    GeneralTabListRequestData(
                        common = buildCommonRequest(clientVersion = ClientVersion.TIEBA_V12),
                        tab_id = tabId,
                        forum_id = forumId,
                        pn = pn,
                        rn = 30,
                        scr_w = deviceInfoProvider.screenWidth,
                        scr_h = deviceInfoProvider.screenHeight,
                        scr_dip = deviceInfoProvider.density.toInt(),
                        last_thread_id = lastThreadId,
                        is_default_navtab = isDefaultNavTab,
                        tab_name = tabName,
                        is_general_tab = isGeneralTab,
                        sort_type = sortType,
                        tab_type = tabType,
                        ad_ext_params = "",
                        ad_bear_context = "",
                        has_ad_bear = 0,
                        ad_bear_sid = "",
                        ad_bear_sid_price = 0.0,
                        request_times = 0,
                        frs_common_info = "",
                        is_newfrs = 1,
                        is_video_doublerow = 0,
                    )
                ),
                clientVersion = ClientVersion.TIEBA_V12
            )
        )
    }

    override suspend fun sync(clientId: String?): SyncResponse =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.sync(
            clientId,
            phoneScreen = "${deviceInfoProvider.screenWidth},${deviceInfoProvider.screenHeight}",
            androidIdR = base64Encode(uidManager.getAndroidId("000")),
            imeiR = base64Encode(deviceInfoProvider.imei),
            scr_dip = deviceInfoProvider.density.toString(),
            scr_h = deviceInfoProvider.screenHeight.toString(),
            scr_w = deviceInfoProvider.screenWidth.toString(),
            sToken = credentialProvider.getSToken(),
            cookie = clientConfigProvider.getBaiduId()?.let { "ka=open;BAIDUID=$it" } ?: "ka=open"
        )

    override fun addPostFlow(
        content: String,
        forumId: String,
        forumName: String,
        threadId: String,
        tbs: String?,
        nameShow: String?,
        postId: String?,
        subPostId: String?,
        replyUserId: String?
    ): Flow<AddPostResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_POST_API
            .addPostFlow(
                buildProtobufRequestBody(
                    AddPostRequest(
                        AddPostRequestData(
                            anonymous = "1",
                            barrage_time = "0".takeIf { postId.isNullOrEmpty() },
                            can_no_forum = "0",
                            common = buildCommonRequest(
                                clientVersion = ClientVersion.TIEBA_V12_POST,
                                tbs = tbs ?: credentialProvider.getTbs()
                            ),
                            content = content,
                            entrance_type = "0",
                            fid = forumId,
                            floor_num = "0",
                            kw = forumName,
                            is_ad = "0",
                            is_addition = "0",
                            is_barrage = "0",
                            is_feedback = "0",
                            is_giftpost = "0",
                            is_pictxt = "0",
                            is_show_bless = 0,
                            is_twzhibo_thread = "0",
                            name_show = nameShow ?: credentialProvider.getNickname().orEmpty(),
                            new_vcode = "1",
                            post_from = if (postId.isNullOrEmpty() && subPostId.isNullOrEmpty()) "13" else if (subPostId.isNullOrEmpty()) "0" else null,
                            quote_id = postId,
                            reply_uid = replyUserId.takeIf { !postId.isNullOrEmpty() },
                            repostid = postId,
                            sub_post_id = subPostId,
                            show_custom_figure = 0,
                            takephoto_num = "0",
                            tid = threadId,
                            v_fid = "".takeIf { postId.isNullOrEmpty() },
                            v_fname = "".takeIf { postId.isNullOrEmpty() },
                            vcode_tag = "12",
                        )
                    ),
                    clientVersion = ClientVersion.TIEBA_V12_POST
                )
            )
    }

    override fun userProfileFlow(uid: Long): Flow<ProfileResponse> {
        val selfUid = credentialProvider.getUid()?.toLongOrNull()
        val isSelf = selfUid == uid
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_V12_API.profileFlow(
            buildProtobufRequestBody(
                ProfileRequest(
                    ProfileRequestData(
                        common = buildCommonRequest(clientVersion = ClientVersion.TIEBA_V12),
                        friend_uid = uid.takeIf { !isSelf },
                        friend_uid_portrait = "",
                        has_plist = 1,
                        is_from_usercenter = 1,
                        is_guest = if (isSelf) 0 else 1,
                        need_post_count = 1,
                        page = 1,
                        pn = 1,
                        q_type = 0,
                        rn = 20,
                        scr_dip = deviceInfoProvider.density.toDouble(),
                        scr_h = deviceInfoProvider.screenHeight,
                        scr_w = deviceInfoProvider.screenWidth,
                        uid = selfUid,
                    )
                ),
                clientVersion = ClientVersion.TIEBA_V12
            )
        )
    }

    override fun pbPageFlow(
        threadId: Long,
        page: Int,
        postId: Long,
        seeLz: Boolean,
        back: Boolean,
        sortType: Int,
        forumId: Long?,
        stType: String,
        mark: Int,
        lastPostId: Long?,
    ): Flow<PbPageResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_V12_API.pbPageFlow(
            buildProtobufRequestBody(
                PbPageRequest(
                    PbPageRequestData(
                        common = buildCommonRequest(clientVersion = ClientVersion.TIEBA_V12),
                        kz = threadId,
                        pid = postId,
                        pn = page,
                        r = sortType,
                        lz = if (seeLz) 1 else 0,
                        forum_id = forumId ?: 0,
                        ad_param = com.huanchengfly.tieba.post.core.network.model.protos.pbPage.AdParam(
                            load_count = 0,
                            refresh_count = 1,
                            is_req_ad = 1
                        ),
                        mark = mark,
                        last_pid = lastPostId ?: 0,
                        app_pos = buildAppPosInfo(),
                        back = if (back) 1 else 0,
                        banner = 0,
                        broadcast_id = 0,
                        floor_rn = 4,
                        floor_sort_type = 1,
                        from_push = 0,
                        from_smart_frs = 0,
                        immersion_video_comment_source = 0,
                        is_comm_reverse = 0,
                        is_fold_comment_req = 0,
                        is_jumpfloor = 0,
                        jumpfloor_num = 0,
                        need_repost_recommend_forum = 0,
                        obj_locate = "",
                        obj_param1 = "10",
                        obj_source = "",
                        ori_ugc_type = 0,
                        pb_rn = 0,
                        q_type = 2,
                        request_times = 0,
                        rn = 15,
                        s_model = 0,
                        scr_dip = deviceInfoProvider.density.toDouble(),
                        scr_h = deviceInfoProvider.screenHeight,
                        scr_w = deviceInfoProvider.screenWidth,
                        similar_from = 0,
                        source_type = 2,
                        st_type = stType,
                        thread_type = 0,
                        weipost = 0,
                        with_floor = 1
                    )
                ),
                clientVersion = ClientVersion.TIEBA_V12
            )
        )
    }

    override fun pbFloorFlow(
        threadId: Long,
        postId: Long,
        forumId: Long,
        page: Int,
        subPostId: Long
    ): Flow<PbFloorResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_V22_API.pbFloorFlow(
            buildProtobufRequestBody(
                PbFloorRequest(
                    PbFloorRequestData(
                        common = buildCommonRequest(clientVersion = ClientVersion.TIEBA_V22),
                        forum_id = forumId,
                        kz = threadId,
                        pid = postId,
                        pn = page,
                        spid = subPostId,
                        scr_dip = deviceInfoProvider.density.toDouble(),
                        scr_h = deviceInfoProvider.screenHeight,
                        scr_w = deviceInfoProvider.screenWidth,
                        is_comm_reverse = 0,
                        ori_ugc_type = 0
                    )
                ),
                clientVersion = ClientVersion.TIEBA_V22,
                needSToken = false
            )
        )
    }

    override fun searchSuggestionsFlow(keyword: String, isForum: Boolean): Flow<SearchSugResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_V12_API.searchSugFlow(
            buildProtobufRequestBody(
                SearchSugRequest(
                    SearchSugRequestData(
                        common = buildCommonRequest(clientVersion = ClientVersion.TIEBA_V12),
                        word = keyword,
                        isforum = isForum.booleanToString()
                    )
                ),
                clientVersion = ClientVersion.TIEBA_V12,
                needSToken = true
            )
        )
    }

    override fun getForumDetailFlow(forumId: Long): Flow<GetForumDetailResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_V12_API.getForumDetailFlow(
            buildProtobufRequestBody(
                GetForumDetailRequest(
                    GetForumDetailRequestData(
                        common = buildCommonRequest(clientVersion = ClientVersion.TIEBA_V12),
                        forum_id = forumId,
                    )
                ),
                clientVersion = ClientVersion.TIEBA_V12,
                needSToken = true
            )
        )
    }

    override fun getBawuInfoFlow(forumId: Long): Flow<GetBawuInfoResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_V12_API.getBawuInfoFlow(
            buildProtobufRequestBody(
                GetBawuInfoRequest(
                    GetBawuInfoRequestData(
                        common = buildCommonRequest(clientVersion = ClientVersion.TIEBA_V12),
                        forum_id = forumId,
                    )
                ),
                clientVersion = ClientVersion.TIEBA_V12,
                needSToken = true
            )
        )
    }

    override fun getLevelInfoFlow(forumId: Long): Flow<GetLevelInfoResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_V12_API.getLevelInfoFlow(
            buildProtobufRequestBody(
                GetLevelInfoRequest(
                    GetLevelInfoRequestData(
                        common = buildCommonRequest(clientVersion = ClientVersion.TIEBA_V12),
                        forum_id = forumId,
                    )
                ),
                clientVersion = ClientVersion.TIEBA_V12,
                needSToken = true
            )
        )
    }

    override fun getMemberInfoFlow(forumId: Long): Flow<GetMemberInfoResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_V12_API.getMemberInfoFlow(
            buildProtobufRequestBody(
                GetMemberInfoRequest(
                    GetMemberInfoRequestData(
                        common = buildCommonRequest(clientVersion = ClientVersion.TIEBA_V12),
                        forum_id = forumId,
                    )
                ),
                clientVersion = ClientVersion.TIEBA_V12,
                needSToken = true
            )
        )
    }

    override fun forumRuleDetailFlow(forumId: Long): Flow<ForumRuleDetailResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_V12_API.forumRuleDetailFlow(
            buildProtobufRequestBody(
                ForumRuleDetailRequest(
                    ForumRuleDetailRequestData(
                        common = buildCommonRequest(clientVersion = ClientVersion.TIEBA_V12),
                        forum_id = forumId,
                    )
                ),
                clientVersion = ClientVersion.TIEBA_V12,
                needSToken = true
            )
        )
    }

    override fun userPostFlow(uid: Long, page: Int, isThread: Boolean): Flow<UserPostResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_V12_API.userPostFlow(
            buildProtobufRequestBody(
                UserPostRequest(
                    UserPostRequestData(
                        uid = uid,
                        rn = 20,
                        is_thread = if (isThread) 1 else 0,
                        need_content = 1,
                        pn = page,
                        common = buildCommonRequest(clientVersion = ClientVersion.TIEBA_V12),
                        scr_w = deviceInfoProvider.screenWidth,
                        scr_h = deviceInfoProvider.screenHeight,
                        scr_dip = deviceInfoProvider.density.toDouble(),
                        q_type = 1,
                        is_view_card = if (isThread) 1 else 0,
                        subtype = 0.takeUnless { isThread },
                    )
                ),
                clientVersion = ClientVersion.TIEBA_V12,
                needSToken = true
            )
        )
    }

    override suspend fun userLikeForumFlow(uid: String, page: Int): UserLikeForumBean {
        val myUid = credentialProvider.getUid()
        return retrofitTiebaApi.OFFICIAL_TIEBA_API.userLikeForum(
            page = page,
            uid = myUid,
            friendUid = if (!TextUtils.equals(uid, myUid)) uid else null,
            is_guest = if (!TextUtils.equals(uid, myUid)) "1" else null
        )
    }

    override fun getUserInfoFlow(): Flow<GetUserInfoResponse> {
        return getUserInfoFlow(credentialProvider.getUid()!!.toLong(), null, null)
    }

    override fun getUserInfoFlow(
        uid: Long,
        bduss: String?,
        sToken: String?,
    ): Flow<GetUserInfoResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_V12_API.getUserInfoFlow(
            buildProtobufRequestBody(
                GetUserInfoRequest(
                    GetUserInfoRequestData(
                        common = buildCommonRequest(
                            clientVersion = ClientVersion.TIEBA_V12,
                            bduss = bduss,
                            stoken = sToken
                        ),
                        uid = uid,
                        scr_w = deviceInfoProvider.screenWidth
                    )
                ),
                clientVersion = ClientVersion.TIEBA_V12,
                needSToken = true
            )
        )
    }

    override fun getHistoryForumFlow(history: String): Flow<GetHistoryForumResponse> {
        return retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_V12_API.getHistoryForumFlow(
            buildProtobufRequestBody(
                GetHistoryForumRequest(
                    GetHistoryForumRequestData(
                        common = buildCommonRequest(clientVersion = ClientVersion.TIEBA_V12),
                        history = history,
                    )
                ),
                clientVersion = ClientVersion.TIEBA_V12,
                needSToken = true
            )
        )
    }

    override fun addThreadFlow(
        threadContent: String,
        kw: String,
        fid: String,
        title: String,
        isHide: Int,
        isTitle: Int
    ): Flow<AddThreadResponse> =
        retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_POST_API
            .addThreadFlow(
                buildProtobufRequestBody(
                    AddThreadRequest(
                        AddThreadRequestData(
                            anonymous = "1",
                            can_no_forum = "0",
                            common = buildCommonRequest(
                                clientVersion = ClientVersion.TIEBA_V12_POST,
                                tbs = credentialProvider.getTbs()
                            ),
                            content = threadContent,
                            entrance_type = "0",
                            fid = fid,
                            is_hide = isHide.toString(),
                            is_ntitle = isTitle.toString(),
                            is_pictxt = "0",
                            is_show_bless = 0,
                            kw = kw,
                            name_show = credentialProvider.getNickname().orEmpty(),
                            new_vcode = "1",
                            show_custom_figure = 0,
                            takephoto_num = "0",
                            title = title,
                            vcode_tag = "12",
                        )
                    ),
                    clientVersion = ClientVersion.TIEBA_V12_POST
                )
            )

    override suspend fun setUserBlack(
        blackUid: Long,
        tbs: String,
        permList: PermissionListBean
    ): JsonObject =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.setUserBlack(
            blackUid,
            tbs,
            "{\"follow\":${permList.follow},\"interact\":${permList.interact},\"chat\":${permList.chat}}",
            stoken = credentialProvider.getSToken()!!,
        )

    override suspend fun getUserBlackInfo(
        blackUid: Long
    ): GetUserBlackInfoBean =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.getUserBlack(
            blackUid,
            stoken = credentialProvider.getSToken()!!,
        )

    override suspend fun forumGuide(
        sortType: Int?,
        callFrom: Int?,
        pageNo: Int,
        resNum: Int,
        topForumNum: Int?,
    ): ForumGuideBean =
        retrofitTiebaApi.OFFICIAL_TIEBA_API.forumGuide(
            sortType,
            callFrom,
            pageNo,
            resNum,
            topForumNum,
            tbs = credentialProvider.getTbs(),
            stoken = credentialProvider.getSToken()!!,
        )

    override fun addPollPostProtobuf(
        forumId: Long?,
        threadId: Long,
        option: String
    ): Flow<AddPollPostReponse> =
        retrofitTiebaApi.OFFICIAL_PROTOBUF_TIEBA_POST_API.addPollPostProtobuf(
            buildProtobufRequestBody(
                AddPollPostRequest(
                    AddPollPostRequestDate(
                        forum_id = forumId ?: 0L,
                        thread_id = threadId,
                        options = option,
                    )
                )
            )
        )
}
