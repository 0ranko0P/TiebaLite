package com.huanchengfly.tieba.post.ui.page

import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import com.huanchengfly.tieba.post.ui.models.Author
import com.huanchengfly.tieba.post.ui.models.UserData
import com.huanchengfly.tieba.post.ui.page.main.notifications.list.NotificationsType
import com.huanchengfly.tieba.post.ui.page.thread.ThreadFrom
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import com.huanchengfly.tieba.post.ui.page.Destination

@Serializable
sealed interface Destination : top.yukonga.miuix.kmp.nav.core.NavKey {

    @Serializable
    data object Main: Destination

    /**
     * 宽屏分栏右侧宿主的占位起始页。右栏回到这里就表示没有打开的帖子，分栏收起；
     * 它本身不渲染任何内容。
     */
    @Serializable
    data object DetailRoot: Destination

    @Serializable
    data object AppTheme: Destination

    @Serializable
    data object History: Destination

    @Serializable
    data object HotTopicList: Destination

    @Serializable
    data class HotTopicDetail(val topicId: Long, val topicName: String): Destination

    @Serializable
    data class Notification(
        val type: Int = NotificationsType.ReplyMe.ordinal
    ): Destination

    @Serializable
    data class Chat(
        val peerUid: Long,
        val peerName: String = "",
        val peerPortrait: String = "",
    ): Destination

    @Serializable
    data object Login: Destination

    @Serializable
    data class Search(val keyword: String = "") : Destination

    /**
     * @param forumName 吧名
     * @param avatar 吧头像Url
     * @param transitionKey 过渡动画额外标识键. 此键将与吧名组合为唯一标识键, 确保推荐页, 搜索页中多个贴子来
     * 自同一个贴吧时过渡动画的唯一性.
     * */
    @Serializable
    data class Forum(val forumName: String, val avatar: String? = null, val transitionKey: String? = null): Destination

    @Serializable
    data class ForumDetail(val forumName: String): Destination

    @Serializable
    data class ForumSearchPost(val forumName: String, val forumId: Long, val keyword: String = ""): Destination

    @Serializable
    data class ForumRuleDetail(val forumId: Long): Destination

    /**
     * @param plainTransition 使用普通页面层级切换（与吧规等页面一致），不走帖子卡的共享元素
     *   「一镜到底」与淡入淡出。吧内置顶帖等没有卡片共享源、也不希望做跨页动画的入口用它。
     */
    @Serializable
    data class Thread(
        val threadId: Long,
        val forumId: Long? = null,
        val postId: Long = 0,
        val seeLz: Boolean = false,
        val sortType: Int = 0,
        val from: ThreadFrom? = null,
        val scrollToReply: Boolean = false,
        val plainTransition: Boolean = false,
    ): Destination

    @Serializable
    data object ThreadStore: Destination

    @Serializable
    data class SubPosts(
        val threadId: Long,
        val forumId: Long = 0L,
        val postId: Long = 0L,
        val subPostId: Long = 0L,
        val isSheet: Boolean = true,
    ): Destination

    @Serializable
    data class CopyText(val text: String): Destination

    @Serializable
    data class Reply(
        val forumId: Long,
        val forumName: String,
        val threadId: Long,
        val postId: Long? = null,
        val subPostId: Long? = null,
        val replyUserId: Long? = null,
        val replyUserName: String? = null,
        val replyUserPortrait: String? = null,
        val tbs: String? = null,
        val isDialog: Boolean = false,
    ): Destination

    @Serializable
    data class UserFollowList(val uid: Long): Destination

    @Serializable
    data class UserFansList(val uid: Long): Destination

    /**
     * @param uid 用户ID
     * @param avatar 用户头像Url
     * @param nickname 昵称
     * @param username 用户名
     * @param transitionKey 过渡动画额外标识键. 确保推荐页, 搜索页中包含多个相同用户时过渡动画的唯一性
     * @param recordHistory 记录访问历史
     * @param showPostsTab 打开时直接定位到回贴 Tab (仅自己的主页有回贴 Tab)
     * */
    @Serializable
    data class UserProfile(
        val uid: Long,
        val avatar: String? = null,
        val nickname: String? = null,
        val username: String? = null,
        val transitionKey: String? = null,
        val recordHistory: Boolean = true,
        val showPostsTab: Boolean = false,
    ): Destination {

        constructor(user: Author, transitionKey: String? = null, recordHistory: Boolean = true): this(
            uid = user.id,
            avatar = user.avatarUrl,
            nickname = user.name,
            transitionKey = transitionKey,
            recordHistory = recordHistory
        )

        constructor(user: UserData, transitionKey: String? = null, recordHistory: Boolean = true): this(
            uid = user.id,
            avatar = user.avatarUrl,
            nickname = user.nameShow,
            transitionKey = transitionKey,
            recordHistory = recordHistory
        )
    }

    @Serializable
    data class WebView(val initialUrl: String, val customClient: Boolean = true): Destination

    @Serializable
    object Welcome: Destination

    /**
     * Settings pages.
     *
     * They live inside [Destination] rather than in their own top-level sealed hierarchy because the
     * hosts push them onto `NavBackStack<Destination>`: kotlinx's closed-polymorphic serializer for
     * that stack only knows subtypes registered in [Destination]'s own hierarchy. A separate `NavKey`
     * type crashed at save time with
     * `Serializer for subclass 'Destination.SettingsPage$X' is not found in the polymorphic scope`.
     */
    @Serializable
    sealed interface SettingsPage : Destination {
        @Serializable
        data object Settings : SettingsPage
        @Serializable
        data object About : SettingsPage
        @Serializable
        data object AccountManage : SettingsPage
        @Serializable
        data object AppFont : SettingsPage
        @Serializable
        data object BlockSettings : SettingsPage
        @Serializable
        data object DislikedForums : SettingsPage
        @Serializable
        data object ForumBlockList : SettingsPage
        @Serializable
        data object KeywordBlockList : SettingsPage
        @Serializable
        data object UserBlockList : SettingsPage
        @Serializable
        data object UI : SettingsPage
        @Serializable
        data object Habit : SettingsPage
        @Serializable
        data object Privacy : SettingsPage
        @Serializable
        data object StickyHeader : SettingsPage
        @Serializable
        data object More : SettingsPage
        @Serializable
        data object OKSign : SettingsPage
        @Serializable
        data object WorkInfo : SettingsPage
        @Serializable
        data object LogViewer : SettingsPage
    }

    companion object {
    }
}
