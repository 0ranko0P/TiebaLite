package com.huanchengfly.tieba.post.ui.page.settings

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.page.Destination

/**
 * 设置搜索索引：覆盖设置首页入口与各子页里的真实设置项。
 *
 * [route] 为命中后跳转的导航路由（子页路由）；[parentTitleRes] 用作结果行副标题，
 * 告诉用户这一项住在哪个设置页里。[keywords] 是别名/口语词，供模糊匹配命中
 * （例如「夜间」命中深色主题、「省流」命中收起图片视频）。
 */
internal data class SettingsSearchItem(
    @StringRes val titleRes: Int,
    val route: Any,
    @StringRes val parentTitleRes: Int,
    val icon: ImageVector,
    val iconColor: Color,
    val keywords: List<String> = emptyList(),
)

private val ui = Destination.SettingsPage.UI
private val habit = Destination.SettingsPage.Habit
private val privacy = Destination.SettingsPage.Privacy
private val more = Destination.SettingsPage.More
private val oksign = Destination.SettingsPage.OKSign
private val block = Destination.SettingsPage.BlockSettings
private val account = Destination.SettingsPage.AccountManage

internal val settingsSearchIndex: List<SettingsSearchItem> = listOf(
    // ── 个性化 ──
    SettingsSearchItem(
        titleRes = R.string.settings_default_start, route = ui,
        parentTitleRes = R.string.title_settings_custom,
        icon = SettingsTileIcons.Ui, iconColor = SettingsIconColors.Purple,
        keywords = listOf("启动", "首页", "默认页", "主页", "打开"),
    ),
    SettingsSearchItem(
        titleRes = R.string.settings_nav_floating, route = ui,
        parentTitleRes = R.string.title_settings_custom,
        icon = SettingsTileIcons.Ui, iconColor = SettingsIconColors.Purple,
        keywords = listOf("底栏", "导航栏", "悬浮", "底部"),
    ),
    SettingsSearchItem(
        titleRes = R.string.settings_home_page_show_history_forum, route = ui,
        parentTitleRes = R.string.title_settings_custom,
        icon = SettingsTileIcons.Ui, iconColor = SettingsIconColors.Purple,
        keywords = listOf("首页", "最近", "历史", "逛"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_hide_explore, route = ui,
        parentTitleRes = R.string.title_settings_custom,
        icon = SettingsTileIcons.Ui, iconColor = SettingsIconColors.Purple,
        keywords = listOf("动态", "探索", "发现", "隐藏"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_custom_font_size, route = Destination.SettingsPage.AppFont,
        parentTitleRes = R.string.title_settings_custom,
        icon = SettingsTileIcons.Ui, iconColor = SettingsIconColors.Purple,
        keywords = listOf("字体", "字号", "大小", "字"),
    ),
    SettingsSearchItem(
        titleRes = R.string.settings_image_darken_when_night_mode, route = ui,
        parentTitleRes = R.string.title_settings_custom,
        icon = SettingsTileIcons.Ui, iconColor = SettingsIconColors.Purple,
        keywords = listOf("夜间", "深色", "图片", "压暗", "缩略图"),
    ),
    SettingsSearchItem(
        titleRes = R.string.settings_group_theme, route = ui,
        parentTitleRes = R.string.title_settings_custom,
        icon = SettingsTileIcons.Ui, iconColor = SettingsIconColors.Purple,
        keywords = listOf("深色", "夜间", "浅色", "暗黑", "主题", "跟随系统", "外观"),
    ),
    // ── 使用习惯 ──
    SettingsSearchItem(
        titleRes = R.string.title_settings_image_load_type, route = habit,
        parentTitleRes = R.string.title_settings_read_habit,
        icon = SettingsTileIcons.Habit, iconColor = SettingsIconColors.Yellow,
        keywords = listOf("图片", "加载", "原图", "省流"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_settings_image_watermark, route = habit,
        parentTitleRes = R.string.title_settings_read_habit,
        icon = SettingsTileIcons.Habit, iconColor = SettingsIconColors.Yellow,
        keywords = listOf("水印", "图片", "保存"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_hide_media, route = habit,
        parentTitleRes = R.string.title_settings_read_habit,
        icon = SettingsTileIcons.Habit, iconColor = SettingsIconColors.Yellow,
        keywords = listOf("隐藏", "收起", "图片", "视频", "媒体", "省流"),
    ),
    SettingsSearchItem(
        titleRes = R.string.settings_video_autoplay, route = habit,
        parentTitleRes = R.string.title_settings_read_habit,
        icon = SettingsTileIcons.Habit, iconColor = SettingsIconColors.Yellow,
        keywords = listOf("视频", "自动播放", "动态"),
    ),
    SettingsSearchItem(
        titleRes = R.string.settings_incognito_mode, route = habit,
        parentTitleRes = R.string.title_settings_read_habit,
        icon = SettingsTileIcons.Habit, iconColor = SettingsIconColors.Yellow,
        keywords = listOf("无痕", "浏览记录", "历史", "隐私"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_settings_default_sort_type, route = habit,
        parentTitleRes = R.string.title_settings_read_habit,
        icon = SettingsTileIcons.Habit, iconColor = SettingsIconColors.Yellow,
        keywords = listOf("排序", "回复", "发帖", "吧"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_show_both_username_and_nickname, route = habit,
        parentTitleRes = R.string.title_settings_read_habit,
        icon = SettingsTileIcons.Habit, iconColor = SettingsIconColors.Yellow,
        keywords = listOf("昵称", "用户名", "ID", "显示"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_settings_sticky_header, route = Destination.SettingsPage.StickyHeader,
        parentTitleRes = R.string.title_settings_read_habit,
        icon = SettingsTileIcons.Habit, iconColor = SettingsIconColors.Yellow,
        keywords = listOf("吸顶", "功能栏", "帖子", "标题"),
    ),
    SettingsSearchItem(
        titleRes = R.string.settings_collect_thread_see_lz, route = habit,
        parentTitleRes = R.string.title_settings_read_habit,
        icon = SettingsTileIcons.Habit, iconColor = SettingsIconColors.Yellow,
        keywords = listOf("收藏", "只看楼主", "楼主"),
    ),
    SettingsSearchItem(
        titleRes = R.string.settings_collect_thread_desc_sort, route = habit,
        parentTitleRes = R.string.title_settings_read_habit,
        icon = SettingsTileIcons.Habit, iconColor = SettingsIconColors.Yellow,
        keywords = listOf("收藏", "倒序", "排序"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_hide_reply, route = habit,
        parentTitleRes = R.string.title_settings_read_habit,
        icon = SettingsTileIcons.Habit, iconColor = SettingsIconColors.Yellow,
        keywords = listOf("隐藏", "回复", "回贴", "入口"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_hide_reply_warning, route = habit,
        parentTitleRes = R.string.title_settings_read_habit,
        icon = SettingsTileIcons.Habit, iconColor = SettingsIconColors.Yellow,
        keywords = listOf("回复", "回贴", "风险", "提示", "警告"),
    ),
    // ── 隐私 ──
    SettingsSearchItem(
        titleRes = R.string.title_settings_app_link, route = privacy,
        parentTitleRes = R.string.title_settings_privacy,
        icon = SettingsTileIcons.Privacy, iconColor = SettingsIconColors.Blue,
        keywords = listOf("链接", "跳转", "默认打开", "App Links", "外部"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_settings_clipboard_link, route = privacy,
        parentTitleRes = R.string.title_settings_privacy,
        icon = SettingsTileIcons.Privacy, iconColor = SettingsIconColors.Blue,
        keywords = listOf("剪贴板", "口令", "链接", "读取"),
    ),
    // ── 更多 ──
    SettingsSearchItem(
        titleRes = R.string.title_use_webview, route = more,
        parentTitleRes = R.string.title_settings_more,
        icon = SettingsTileIcons.More, iconColor = SettingsIconColors.Gray,
        keywords = listOf("webview", "网页", "内核", "浏览器"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_settings_worker, route = Destination.SettingsPage.WorkInfo,
        parentTitleRes = R.string.title_settings_more,
        icon = SettingsTileIcons.More, iconColor = SettingsIconColors.Gray,
        keywords = listOf("后台", "任务", "worker", "工作"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_settings_log, route = Destination.SettingsPage.LogViewer,
        parentTitleRes = R.string.title_settings_more,
        icon = SettingsTileIcons.More, iconColor = SettingsIconColors.Gray,
        keywords = listOf("日志", "log", "运行", "排查"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_clear_picture_cache, route = more,
        parentTitleRes = R.string.title_settings_more,
        icon = SettingsTileIcons.More, iconColor = SettingsIconColors.Gray,
        keywords = listOf("缓存", "清理", "清除", "图片", "空间"),
    ),
    // ── 一键签到 ──
    SettingsSearchItem(
        titleRes = R.string.title_auto_sign, route = oksign,
        parentTitleRes = R.string.title_oksign,
        icon = SettingsTileIcons.OkSign, iconColor = SettingsIconColors.Green,
        keywords = listOf("签到", "自动", "一键"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_oksign_slow_mode, route = oksign,
        parentTitleRes = R.string.title_oksign,
        icon = SettingsTileIcons.OkSign, iconColor = SettingsIconColors.Green,
        keywords = listOf("签到", "慢速", "限速"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_oksign_use_official_oksign, route = oksign,
        parentTitleRes = R.string.title_oksign,
        icon = SettingsTileIcons.OkSign, iconColor = SettingsIconColors.Green,
        keywords = listOf("签到", "官方", "一键"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_oksign_fail_auto_stop, route = oksign,
        parentTitleRes = R.string.title_oksign,
        icon = SettingsTileIcons.OkSign, iconColor = SettingsIconColors.Green,
        keywords = listOf("签到", "失败", "中止", "停止"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_ignore_battery_optimization, route = oksign,
        parentTitleRes = R.string.title_oksign,
        icon = SettingsTileIcons.OkSign, iconColor = SettingsIconColors.Green,
        keywords = listOf("电池", "优化", "白名单", "后台", "签到"),
    ),
    // ── 屏蔽设置 ──
    SettingsSearchItem(
        titleRes = R.string.settings_hide_blocked_content, route = block,
        parentTitleRes = R.string.title_block_settings,
        icon = SettingsTileIcons.Block, iconColor = SettingsIconColors.Red,
        keywords = listOf("屏蔽", "隐藏", "彻底"),
    ),
    SettingsSearchItem(
        titleRes = R.string.settings_block_video, route = block,
        parentTitleRes = R.string.title_block_settings,
        icon = SettingsTileIcons.Block, iconColor = SettingsIconColors.Red,
        keywords = listOf("屏蔽", "视频", "不看"),
    ),
    SettingsSearchItem(
        titleRes = R.string.settings_block_forum, route = Destination.SettingsPage.ForumBlockList,
        parentTitleRes = R.string.title_block_settings,
        icon = SettingsTileIcons.Block, iconColor = SettingsIconColors.Red,
        keywords = listOf("屏蔽", "吧", "管理", "黑名单"),
    ),
    SettingsSearchItem(
        titleRes = R.string.settings_block_user, route = Destination.SettingsPage.UserBlockList,
        parentTitleRes = R.string.title_block_settings,
        icon = SettingsTileIcons.Block, iconColor = SettingsIconColors.Red,
        keywords = listOf("屏蔽", "用户", "黑名单"),
    ),
    SettingsSearchItem(
        titleRes = R.string.settings_block_keyword, route = Destination.SettingsPage.KeywordBlockList,
        parentTitleRes = R.string.title_block_settings,
        icon = SettingsTileIcons.Block, iconColor = SettingsIconColors.Red,
        keywords = listOf("屏蔽", "关键词", "词"),
    ),
    SettingsSearchItem(
        titleRes = R.string.settings_disliked_forums, route = Destination.SettingsPage.DislikedForums,
        parentTitleRes = R.string.title_block_settings,
        icon = SettingsTileIcons.Block, iconColor = SettingsIconColors.Red,
        keywords = listOf("不感兴趣", "吧", "推荐"),
    ),
    SettingsSearchItem(
        titleRes = R.string.button_backup, route = block,
        parentTitleRes = R.string.title_block_settings,
        icon = SettingsTileIcons.Block, iconColor = SettingsIconColors.Red,
        keywords = listOf("备份", "导出", "保存"),
    ),
    SettingsSearchItem(
        titleRes = R.string.button_restore, route = block,
        parentTitleRes = R.string.title_block_settings,
        icon = SettingsTileIcons.Block, iconColor = SettingsIconColors.Red,
        keywords = listOf("恢复", "导入", "还原"),
    ),
    // ── 账号管理 ──
    SettingsSearchItem(
        titleRes = R.string.title_new_account, route = account,
        parentTitleRes = R.string.title_account_manage,
        icon = SettingsTileIcons.Account, iconColor = SettingsIconColors.Blue,
        keywords = listOf("添加", "账号", "登录", "小号"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_exit_account, route = account,
        parentTitleRes = R.string.title_account_manage,
        icon = SettingsTileIcons.Account, iconColor = SettingsIconColors.Blue,
        keywords = listOf("退出", "登录", "账号"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_modify_username, route = account,
        parentTitleRes = R.string.title_account_manage,
        icon = SettingsTileIcons.Account, iconColor = SettingsIconColors.Blue,
        keywords = listOf("修改", "用户名", "改名"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_copy_bduss, route = account,
        parentTitleRes = R.string.title_account_manage,
        icon = SettingsTileIcons.Account, iconColor = SettingsIconColors.Blue,
        keywords = listOf("BDUSS", "复制", "cookie", "凭证"),
    ),
    // ── 设置首页入口本身 ──
    SettingsSearchItem(
        titleRes = R.string.title_account_manage, route = account,
        parentTitleRes = R.string.title_settings,
        icon = SettingsTileIcons.Account, iconColor = SettingsIconColors.Blue,
        keywords = listOf("账号", "管理", "登录"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_oksign, route = oksign,
        parentTitleRes = R.string.title_settings,
        icon = SettingsTileIcons.OkSign, iconColor = SettingsIconColors.Green,
        keywords = listOf("签到", "一键"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_block_settings, route = block,
        parentTitleRes = R.string.title_settings,
        icon = SettingsTileIcons.Block, iconColor = SettingsIconColors.Red,
        keywords = listOf("屏蔽", "黑名单"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_settings_custom, route = ui,
        parentTitleRes = R.string.title_settings,
        icon = SettingsTileIcons.Ui, iconColor = SettingsIconColors.Purple,
        keywords = listOf("个性化", "界面", "显示", "主题"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_settings_read_habit, route = habit,
        parentTitleRes = R.string.title_settings,
        icon = SettingsTileIcons.Habit, iconColor = SettingsIconColors.Yellow,
        keywords = listOf("习惯", "阅读", "使用"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_settings_privacy, route = privacy,
        parentTitleRes = R.string.title_settings,
        icon = SettingsTileIcons.Privacy, iconColor = SettingsIconColors.Blue,
        keywords = listOf("隐私", "安全"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_settings_more, route = more,
        parentTitleRes = R.string.title_settings,
        icon = SettingsTileIcons.More, iconColor = SettingsIconColors.Gray,
        keywords = listOf("更多", "其他", "高级"),
    ),
    SettingsSearchItem(
        titleRes = R.string.title_about, route = Destination.SettingsPage.About,
        parentTitleRes = R.string.title_settings,
        icon = SettingsTileIcons.About, iconColor = SettingsIconColors.Blue,
        keywords = listOf("关于", "版本", "更新"),
    ),
)

/**
 * 模糊匹配打分：越小越靠前，[Int.MAX_VALUE] 表示不命中。
 * 1 标题子串 → 2 别名子串 → 3 标题子序列（跳字模糊，如「启动页」命中「启动首选页」）
 * → 4 别名子序列。子串优先保证精确输入排在最前。
 */
internal fun settingsSearchRank(query: String, title: String, keywords: List<String>): Int {
    if (query.isEmpty()) return 0
    if (title.contains(query, ignoreCase = true)) return 1
    if (keywords.any { it.contains(query, ignoreCase = true) }) return 2
    if (isSubsequence(query, title)) return 3
    if (keywords.any { isSubsequence(query, it) }) return 4
    return Int.MAX_VALUE
}

private fun isSubsequence(query: String, text: String): Boolean {
    var i = 0
    for (ch in text) {
        if (i < query.length && ch.equals(query[i], ignoreCase = true)) i++
    }
    return i == query.length
}