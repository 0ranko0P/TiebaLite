package com.huanchengfly.tieba.post.ui.models.settings

import androidx.annotation.IntDef
import androidx.compose.runtime.Immutable
import com.huanchengfly.tieba.post.utils.ImageUtil

@IntDef(ForumFAB.POST, ForumFAB.REFRESH, ForumFAB.BACK_TO_TOP, ForumFAB.HIDE, ForumFAB.SIGN_IN, ForumFAB.SEARCH)
@Retention(AnnotationRetention.SOURCE)
annotation class ForumFAB {
    companion object {
        const val POST = 1
        const val REFRESH = 2
        const val BACK_TO_TOP = 4
        const val HIDE = 8
        const val SIGN_IN = 16
        const val SEARCH = 32
    }
}

/**
 * 帖子排序方式
 * */
@IntDef(ForumSortType.BY_REPLY, ForumSortType.BY_SEND)
@Retention(AnnotationRetention.SOURCE)
annotation class ForumSortType {
    companion object {
        const val BY_REPLY = 0
        const val BY_SEND = 1
    }
}

/**
 * 图片上传水印
 * */
@IntDef(WaterType.NO, WaterType.USER_NAME, WaterType.FORUM_NAME)
@Retention(AnnotationRetention.SOURCE)
annotation class WaterType {
    companion object {
        const val NO = 0
        const val USER_NAME = 1
        const val FORUM_NAME = 2
    }
}

/**
 * User habit
 *
 * @param collectedDesc 收藏贴倒序浏览
 * @param favoriteDesc 收藏贴自动开启倒序浏览
 * @param favoriteSeeLz 从收藏进入的贴子将自动切换至只看楼主
 * @param forumSortType 吧页面默认排序方式
 * @param hideMedia 隐藏贴子列表的图片和视频
 * @param hideReply 隐藏回贴入口
 * @param hideReplyWarning 隐藏回贴风险提示
 * @param imageLoadType 图片加载设置
 * @param imageWatermarkType 图片上传水印设置
 * @param incognitoMode 不保存浏览记录（贴子/吧浏览历史）
 * @param showBothName 同时显示用户名和昵称
 * @param stickyHeader 帖子页面是否使用StickyHeader
 * @param videoAutoplay 视频自动播放
 * */
@Immutable
data class HabitSettings(
    val collectedDesc: Boolean = false,
    val favoriteDesc: Boolean = false,
    val favoriteSeeLz: Boolean = true,
    @ForumSortType val forumSortType: Int = ForumSortType.BY_REPLY,
    val hideMedia: Boolean = false,
    val hideReply: Boolean = false,
    val hideReplyWarning: Boolean = false,
    val imageLoadType: Int = ImageUtil.SETTINGS_SMART_ORIGIN,
    @WaterType val imageWatermarkType: Int = WaterType.FORUM_NAME,
    val incognitoMode: Boolean = false,
    val showBothName: Boolean = false,
    /** 默认「跟随帖子滚动」：不占用顶部空间，顶栏随内容折叠，阅读空间最大。 */
    val stickyHeader: Boolean = false,
    val videoAutoplay: Boolean = true,
)