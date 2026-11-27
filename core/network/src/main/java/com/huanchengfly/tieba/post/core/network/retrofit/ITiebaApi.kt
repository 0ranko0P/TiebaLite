package com.huanchengfly.tieba.post.core.network.retrofit

import com.huanchengfly.tieba.post.core.network.model.*
import com.huanchengfly.tieba.post.core.network.model.protos.GeneralTabList.GeneralTabListResponse
import com.huanchengfly.tieba.post.core.network.model.protos.addPost.AddPostResponse
import com.huanchengfly.tieba.post.core.network.model.protos.addPollPost.AddPollPostReponse
import com.huanchengfly.tieba.post.core.network.model.protos.addThread.AddThreadResponse
import com.huanchengfly.tieba.post.core.network.model.protos.agreeMe.AgreeMeResponse
import com.huanchengfly.tieba.post.core.network.model.protos.agreeMe.AgreeMeResponseData
import com.huanchengfly.tieba.post.core.network.model.protos.forumGuide.ForumGuideResponse
import com.huanchengfly.tieba.post.core.network.model.protos.forumRecommend.ForumRecommendResponse
import com.huanchengfly.tieba.post.core.network.model.protos.forumRuleDetail.ForumRuleDetailResponse
import com.huanchengfly.tieba.post.core.network.model.protos.frsPage.FrsPageResponse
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
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.JsonObject
import java.io.File

internal interface ITiebaApi {

    /**
     * 个性推荐（每页 15 贴）
     *
     * @param loadType 加载类型（1 - 下拉刷新 2 - 加载更多）
     * @param page 分页页码
     */
    fun personalizedProtoFlow(
        loadType: Int,
        page: Int = 1
    ): Flow<PersonalizedResponse>

    /**
     * 给贴子/回复点赞/取消点赞
     *
     * **需登录**
     *
     * @param threadId 贴子 ID
     * @param postId 回复 ID
     * @param opType 操作 0 = 点赞 1 = 取消点赞
     */
    suspend fun opAgree(
        threadId: String,
        postId: String,
        opType: Int,
        objType: Int,
        agreeType: Int = 2,
    ): AgreeBean

    /**
     * 给贴子/回复点踩
     *
     * **需登录**
     *
     * @param threadId 贴子 ID
     * @param postId 回复 ID
     * @param opType 操作 0 = 点踩 1 = 取消点踩
     */
    suspend fun disagree(
        threadId: String,
        postId: String,
        opType: Int
    ): AgreeBean

    /**
     * 查看图片
     *
     * @param forumId 吧 ID
     * @param forumName 吧名
     * @param threadId 贴 ID
     * @param seeLz 是否只看楼主
     * @param picId 图片 ID
     * @param picIndex 图片索引
     * @param objType 原页面类型（pb - 贴页面 frs - 吧页面 index - 首页推荐）
     * @param prev 是否向前加载
     */
    suspend fun picPage(
        forumId: String,
        forumName: String,
        threadId: String,
        seeLz: Boolean,
        picId: String,
        picIndex: String,
        objType: String,
        prev: Boolean
    ): PicPageBean

    /**
     * 取关一个吧
     *
     * **需登录**
     *
     * @param forumId 吧 ID
     * @param forumName 吧名
     * @param tbs tbs（长）
     */
    suspend fun unlikeForum(
        forumId: String,
        forumName: String,
        tbs: String
    ): JsonObject

    /**
     * 关注一个吧
     *
     * **需登录**
     *
     * @param forumId 吧 ID
     * @param forumName 吧名
     * @param tbs tbs（长）
     */
    suspend fun likeForum(
        forumId: String,
        forumName: String,
        tbs: String
    ): LikeForumResponse

    /**
     * 吧签到
     *
     * **需登录**
     *
     * @param forumId 吧 ID
     * @param forumName 吧名
     * @param tbs tbs
     */
    suspend fun sign(
        forumId: String,
        forumName: String,
        tbs: String
    ): SignResultBean

    /**
     * 删除/隐藏贴子
     *
     * **需登录**
     *
     * @param forumId 吧 ID
     * @param forumName 吧名
     * @param threadId 贴子 ID
     * @param tbs tbs
     * @param delMyThread 是否为自己的贴子
     * @param isHide 是否为隐藏贴子
     */
    suspend fun delThread(
        forumId: Long,
        forumName: String,
        threadId: Long,
        tbs: String?,
        delMyThread: Boolean,
        isHide: Boolean
    ): JsonObject

    /**
     * 删除贴子中的回复
     *
     * **需登录**
     *
     * @param forumId 吧 ID
     * @param forumName 吧名
     * @param threadId 贴子 ID
     * @param postId 回复 ID
     * @param isFloor 是否为楼中楼回复
     * @param delMyPost 是否为当前登录用户回复
     */
    suspend fun delPost(
        forumId: Long,
        forumName: String,
        threadId: Long,
        postId: Long,
        tbs: String?,
        isFloor: Boolean = false,
        delMyPost: Boolean = true
    ): JsonObject

    /**
     * 搜索用户
     *
     * @param keyword 搜索关键词
     */
    suspend fun searchUser(
        keyword: String,
    ): SearchUserBean

    /**
     * 消息提醒数
     *
     * **需登录**
     */
    suspend fun msg(): MsgBean

    /**
     * 查看收藏贴列表
     *
     * **需登录**
     *
     * @param page 分页页码（从 0 开始）
     * @param pageSize 每页贴数（默认 20）
     */
    suspend fun threadStore(
        page: Int = 0,
        pageSize: Int = 20
    ): ThreadStoreResponse

    /**
     * 移除收藏
     *
     * **需登录**
     *
     * @param threadId 贴子 ID
     * @param tbs tbs
     */
    suspend fun removeStore(
        threadId: Long,
        forumId: Long?,
        tbs: String
    ): JsonObject

    /**
     * 移除收藏
     *
     * **需登录**
     *
     * @param threadId 贴子 ID
     */
    suspend fun removeStore(threadId: String): JsonObject

    /**
     * 添加/更新收藏
     *
     * **需登录**
     *
     * @param threadId 贴子 ID
     * @param postId 收藏到的回复 ID
     */
    suspend fun addStore(threadId: Long, postId: Long): JsonObject

    /**
     * 回复我的消息列表
     *
     * **需登录**
     *
     * @param page 分页页码（从 1 开始）
     * @return Flow
     */
    suspend fun replyMe(page: Int = 1): MessageListBean

    /**
     * 提到我的消息列表
     *
     * **需登录**
     *
     * @param page 分页页码（从 1 开始）
     * @return Flow
     */
    suspend fun atMe(page: Int = 1): MessageListBean

    /**
     * 赞我的消息列表
     *
     * **需登录**
     *
     * @param after the last item's id from the page before; 0 for the first page
     */
    suspend fun agreeMe(after: Long): AgreeMeResponse

    /**
     * 推荐“不感兴趣”
     *
     * **需登录**
     *
     * @param dislikeJson “不感兴趣”信息
     */
    suspend fun submitDislike(dislikeJson: String): JsonObject

    /**
     * 粉丝列表
     *
     * **需登录**
     *
     * @param page 分页页码
     * @param uid 用户 uid，留空表示当前登录用户
     */
    suspend fun fanList(page: Int = 1, uid: Long? = null): FanListBean

    /**
     * 关注用户（客户端接口）
     *
     * **需登录**
     *
     * @param portrait 头像
     * @param tbs tbs
     */
    suspend fun follow(portrait: String, tbs: String): FollowBean

    /**
     * 取关用户（客户端接口）
     *
     * **需登录**
     *
     * @param portrait 头像
     * @param tbs tbs
     */
    suspend fun unfollow(portrait: String, tbs: String): JsonObject

    /**
     * 关注列表（客户端接口）
     *
     * **需登录**
     *
     * @param page 分页页码
     * @param uid 用户 uid
     */
    suspend fun followList(page: Int = 1, uid: Long): FollowListBean

    /**
     * 搜索吧
     *
     * @param keyword 关键词
     */
    suspend fun searchForum(keyword: String): SearchForumBean

    /**
     * 搜索主题贴
     *
     * @param keyword 关键词
     * @param page 分页页码
     * @param sort 结果排序（0 = 旧贴在前，2 = 相关程度，5 = 新贴在前）
     */
    suspend fun searchThread(
        keyword: String,
        page: Int,
        sort: Int,
    ): SearchThreadBean

    /**
     * 话题详情
     *
     * @param topicId 话题id
     * @param topicName 话题名
     * @param isNew
     * @param isShare
     * @param page 分页页码(初始为1)
     * @param pageSize 分页大小
     * @param offset （分页页码-1）* 分页大小
     * @param lastId 上次返回的最后一个feedid，初次请求留空
     */
     fun topicDetailFlow(
        topicId: String,
        topicName: String,
        isNew: Int,
        isShare: Int,
        page: Int,
        pageSize: Int,
        offset: Int,
        lastId: String,
    ): Flow<TopicDetailBean>

    /**
     * 吧内搜索
     *
     * @param keyword 搜索关键词
     * @param forumName 搜索吧名
     * @param forumId 搜索吧 ID
     * @param sortType 排序模式（1 = 时间倒序，2 = 相关性排序）
     * @param filterType 过滤（1 = 全部，2 = 仅看主题贴）
     * @param page 分页页码（从 1 开始）
     * @param pageSize 每页贴数（默认 20）
     */
    suspend fun searchPost(
        keyword: String,
        forumName: String,
        forumId: Long,
        sortType: Int = 1,
        filterType: Int = 1,
        page: Int = 1,
        pageSize: Int = 20,
    ): SearchThreadBean

    /**
     * 获取举报贴子/回贴页面 URL
     *
     * @param postId PID
     */
    suspend fun checkReportPost(postId: String): CheckReportResponse

    /**
     * 获得用户昵称
     */
    suspend fun initNickName(bduss: String, sToken: String, ): InitNickNameBean

    /**
     * 登录
     */
    suspend fun login(bduss: String, sToken: String): LoginBean

    /**
     * 修改个人资料
     *
     * @param birthdayShowStatus 是否仅显示星座
     * @param birthdayTime 生日时间戳 / 1000
     * @param intro 个人简介（最多 500 字）
     * @param sex 性别（1 = 男，2 = 女）
     * @param nickName 昵称
     */
    suspend fun profileModify(
        birthdayShowStatus: Boolean,
        birthdayTime: String,
        intro: String,
        sex: String,
        nickName: String,
    ): JsonObject

    /**
     * 上传头像
     *
     * @param file 图片 File 对象
     *
     */
    suspend fun imgPortrait(file: File): JsonObject

    /**
     * 获取吧列表
     */
    suspend fun getForumList(): GetForumListBean

    /**
     * 一键签到（官方）
     */
    suspend fun mSign(
        forumIds: String,
        tbs: String
    ): MSignBean

    /**
     * 关注动态
     *
     * @param pageTag 页码
     * @param lastRequestUnix 上次请求的时间戳（10位）
     * @param loadType 加载类型（1 = 下拉刷新，2 = 加载更多）
     */
    fun userLikeFlow(
        pageTag: String,
        lastRequestUnix: Long,
        loadType: Int
    ): Flow<UserLikeResponse>

    /**
     * 首页热榜
     *
     * @param tabCode Tab
     */
    fun hotThreadListFlow(
        tabCode: String
    ): Flow<HotThreadListResponse>

    /**
     * 话题榜
     */
    fun topicListFlow(): Flow<TopicListResponse>

    /**
     * 关注吧列表
     *
     * **需登录**
     *
     * **返回列表限制200个吧**
     *
     * @param sortType 排序（0=更新排序 1=等级排序）
     */
    fun forumRecommendNewFlow(
        sortType: Int = 1
    ): Flow<ForumRecommendResponse>

    /**
     * 关注吧列表_V12版本
     *
     * **需登录**
     *
     * **返回列表限制200个吧**
     *
     * @param sortType 排序（0=更新排序 1=等级排序）
     */
    fun forumGuideNewFlow(
        sortType: Int = 2
    ): Flow<ForumGuideResponse>

    /**
     * 吧页面
     *
     * @param forumName 吧名
     * @param page 页码（从 1 开始）
     * @param loadType 加载类型（1 - 下拉刷新 2 - 加载更多）
     * @param sortType 排序
     * @param goodClassifyId 精品贴分类
     */
    fun frsPage(
        forumName: String,
        page: Int,
        loadType: Int,
        sortType: Int,
        goodClassifyId: Int? = null
    ): Flow<FrsPageResponse>

    /**
     * 吧页面 - 贴子列表
     *
     * @param forumId 吧 ID
     * @param forumName 吧名
     * @param page 页码（从 1 开始）
     * @param sortType 排序
     */
    fun threadList(
        forumId: Long,
        forumName: String,
        page: Int,
        sortType: Int,
        threadIds: String = "",
    ): Flow<ThreadListResponse>

    /**
     * 吧页面 - 通用标签列表
     */
    fun generalTabList(
        forumId: Long,
        forumName: String,
        tabId: Int,
        tabType: Int,
        tabName: String,
        isGeneralTab: Int,
        pn: Int = 1,
        sortType: Int = -1,
        lastThreadId: Long = 0,
        isDefaultNavTab: Int = 0,
    ): Flow<GeneralTabListResponse>

    suspend fun sync(clientId: String? = null): SyncResponse

    /**
     * 回贴（App 接口）
     *
     * **需登录**
     *
     * @param forumId 吧 ID（不可为null，0）
     * @param forumName 吧名
     * @param threadId 贴子 ID
     * @param tbs tbs
     * @param content 回复内容
     * @param postId 回复楼 ID，为空则回复贴子
     * @param replyUserId 楼中楼回复用户 ID
     */
    fun addPostFlow(
        content: String,
        forumId: String,
        forumName: String,
        threadId: String,
        tbs: String? = null,
        nameShow: String? = null,
        postId: String? = null,
        subPostId: String? = null,
        replyUserId: String? = null
    ): Flow<AddPostResponse>

    /**
     * 用户信息（Flow）
     *
     * @param uid 用户 ID
     */
    fun userProfileFlow(
        uid: Long
    ): Flow<ProfileResponse>

    /**
     * 贴子页（Flow）
     *
     * @param threadId 贴子 ID
     * @param page 页码（从 1 开始）
     * @param postId 回复 ID
     * @param seeLz 是否只看楼主
     * @param back 是否向前翻页
     * @param sortType 排序类型
     * @param forumId 吧 ID
     * @param stType 来源类型（？）
     * @param mark 是否收藏
     * @param lastPostId 最后一条回复 ID
     */
    fun pbPageFlow(
        threadId: Long,
        page: Int = 0,
        postId: Long = 0L,
        seeLz: Boolean = false,
        back: Boolean = false,
        sortType: Int = 0,
        forumId: Long? = null,
        stType: String = "",
        mark: Int = 0,
        lastPostId: Long? = null,
    ): Flow<PbPageResponse>

    /**
     * 楼中楼页面
     *
     * @param forumId 吧 ID
     * @param threadId 贴 ID
     * @param page 分页页码
     * @param postId 回复 ID
     * @param subPostId 楼中楼回复 ID
     */
    fun pbFloorFlow(
        threadId: Long,
        postId: Long,
        forumId: Long = 0L,
        page: Int = 1,
        subPostId: Long = 0L,
    ): Flow<PbFloorResponse>

    /**
     * 搜索联想
     *
     * @param keyword 关键词
     * @param isForum 是否为吧
     */
    fun searchSuggestionsFlow(
        keyword: String,
        isForum: Boolean = false,
    ): Flow<SearchSugResponse>

    /**
     * 获取吧信息
     *
     * @param forumId 吧 ID
     */
    fun getForumDetailFlow(
        forumId: Long,
    ): Flow<GetForumDetailResponse>

    /**
     * 获取吧务信息
     *
     * @param forumId 吧 ID
     */
    fun getBawuInfoFlow(
        forumId: Long,
    ): Flow<GetBawuInfoResponse>

    /**
     * 获取吧等级信息
     *
     * @param forumId 吧 ID
     */
    fun getLevelInfoFlow(
        forumId: Long,
    ): Flow<GetLevelInfoResponse>

    /**
     * 获取吧成员信息
     *
     * @param forumId 吧 ID
     */
    fun getMemberInfoFlow(
        forumId: Long,
    ): Flow<GetMemberInfoResponse>

    /**
     * 获取吧规
     *
     * @param forumId 吧 ID
     */
    fun forumRuleDetailFlow(
        forumId: Long,
    ): Flow<ForumRuleDetailResponse>

    /**
     * 查看用户的所有主题贴/回复
     *
     * @param uid 用户 ID
     * @param page 分页页码（从 1 开始）
     * @param isThread 是否查看主题贴
     */
    fun userPostFlow(
        uid: Long,
        page: Int = 1,
        isThread: Boolean = true,
    ): Flow<UserPostResponse>

    suspend fun userLikeForumFlow(
        uid: String,
        page: Int = 1,
    ): UserLikeForumBean

    /**
     * 获得当前用户信息（需登录）
     */
    fun getUserInfoFlow(): Flow<GetUserInfoResponse>

    /**
     * 获得用户信息
     */
    fun getUserInfoFlow(
        uid: Long,
        bduss: String?,
        sToken: String?,
    ): Flow<GetUserInfoResponse>

    /**
     * 获取吧浏览历史信息
     */
    fun getHistoryForumFlow(
        history: String,
    ): Flow<GetHistoryForumResponse>

    /**
     * 发帖
     * @param threadContent 帖子内容
     * @param kw 吧名
     * @param fid 吧id
     * @param title 标题(无标题是留空)
     * @param isHide 个人主页显示(0,显示 1,仅自己可见)
     * @param isTitle 是否有标题(0,有标题 1,无标题)
     */
    fun addThreadFlow(
        threadContent: String,
        kw: String,
        fid: String,
        title: String,
        isHide: Int,
        isTitle: Int,
    ): Flow<AddThreadResponse>

    /**
     * 禁止用户互动（转、评、赞踩、@）
     * @param blackUid 用户id
     * @param tbs tbs（长）
     * @param permList 参数列表：关注，互动，私信。(0,允许 1,禁止)
     */
    suspend fun setUserBlack(
        blackUid: Long,
        tbs: String,
        permList: PermissionListBean,
    ): JsonObject

    /**
     * 查询单个用户的拉黑信息
     * @param blackUid 被查询用户 uid
     */
    suspend fun getUserBlackInfo(blackUid: Long): GetUserBlackInfoBean

    /**
     * 关注吧列表(分页)
     * @param sortType 排序方式
     * @param callFrom 1来自主页?(包含热搜数据),3 来自签到页?
     * @param pageNo 页码
     * @param resNum 单页数量
     * @param topForumNum 置顶吧数量
     */
    suspend fun forumGuide(
        sortType: Int? = 3,
        callFrom: Int? = 3,
        pageNo: Int,
        resNum: Int,
        topForumNum: Int? = 0,
    ): ForumGuideBean

    /**
     * 投票
     * @param forumId 吧ID
     * @param threadId 贴ID
     * @param option 选项
     */
    fun addPollPostProtobuf(
        forumId: Long?,
        threadId: Long,
        option: String,
    ): Flow<AddPollPostReponse>
}
