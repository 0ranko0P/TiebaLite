package com.huanchengfly.tieba.post.ui.page.settings

import com.huanchengfly.tieba.post.navigateDebounced
import com.huanchengfly.tieba.post.repository.user.SettingsRepository
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import com.huanchengfly.tieba.post.ui.common.windowsizeclass.isWindowWidthCompact
import com.huanchengfly.tieba.post.ui.page.settings.blocklist.ForumBlockListPage
import com.huanchengfly.tieba.post.ui.page.settings.blocklist.KeywordBlockListPage
import com.huanchengfly.tieba.post.ui.page.settings.blocklist.UserBlockListPage
import com.huanchengfly.tieba.post.ui.page.settings.dislikedforums.DislikedForumsPage
import com.huanchengfly.tieba.post.ui.page.settings.theme.AppFontPage
import kotlinx.serialization.Serializable
import top.yukonga.miuix.kmp.nav.core.NavEntryBuilder
import com.huanchengfly.tieba.post.ui.page.Destination


/**
 * Settings sub-graph as miuix-nav entries.
 *
 * Compact windows keep the list → page flow; wide windows render [TabletSettingsScreen], whose left
 * column lists entries and whose right pane renders the same pages without navigating.
 */
fun NavEntryBuilder.settingsDestinations(appNavigator: AppNavigator, settingsRepo: SettingsRepository) {
    entry<com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.Settings> {
        if (isWindowWidthCompact()) {
            SettingsPage(appNavigator)
        } else {
            TabletSettingsScreen(navigator = appNavigator, settingsRepo = settingsRepo)
        }
    }

    entry<com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.About> {
        AboutPage(onBack = { appNavigator.navigateUp() })
    }

    entry<com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.AccountManage> {
        AccountManagePage(myLittleTailSettings = settingsRepo.myLittleTail, appNavigator)
    }

    entry<com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.AppFont> {
        AppFontPage(onBack = { appNavigator.navigateUp() })
    }

    entry<com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.BlockSettings> {
        BlockSettingsPage(settings = settingsRepo.blockSettings, appNavigator)
    }

    entry<com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.DislikedForums> {
        DislikedForumsPage(onBack = { appNavigator.navigateUp() })
    }

    entry<com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.ForumBlockList> {
        ForumBlockListPage(onBack = { appNavigator.navigateUp() })
    }

    entry<com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.KeywordBlockList> {
        KeywordBlockListPage(onBack = { appNavigator.navigateUp() })
    }

    entry<com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.UserBlockList> {
        UserBlockListPage(onBack = { appNavigator.navigateUp() })
    }

    entry<com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.UI> {
        UISettingsPage(settings = settingsRepo.uiSettings, appNavigator)
    }

    entry<com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.Habit> {
        HabitSettingsPage(
            habitSettings = settingsRepo.habitSettings,
            onStickyHeaderClicked = {
                appNavigator.navigateDebounced(com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.StickyHeader)
            },
            onBack = { appNavigator.navigateUp() },
        )
    }

    entry<com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.Privacy> {
        PrivacySettingsPage(settingsRepo.privacySettings, onBack = { appNavigator.navigateUp() })
    }

    entry<com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.StickyHeader> {
        StickyHeaderSettingsPage(settingsRepo.habitSettings, onBack = { appNavigator.navigateUp() })
    }

    entry<com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.More> {
        MoreSettingsPage(appNavigator)
    }

    entry<com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.OKSign> {
        OKSignSettingsPage(settings = settingsRepo.signConfig, onBack = { appNavigator.navigateUp() })
    }

    entry<com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.WorkInfo> {
        WorkInfoPage(onBack = { appNavigator.navigateUp() })
    }

    entry<com.huanchengfly.tieba.post.ui.page.Destination.SettingsPage.LogViewer> {
        LogViewerPage(onBack = { appNavigator.navigateUp() })
    }
}
