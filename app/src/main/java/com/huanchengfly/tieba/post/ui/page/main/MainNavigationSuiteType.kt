package com.huanchengfly.tieba.post.ui.page.main

import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import com.huanchengfly.tieba.post.ui.widgets.compose.isNavigationBar

/**
 * Extended [NavigationSuiteType] for main navigation.
 */
enum class MainNavigationSuiteType {

    /** Floating navigation bar rendered by Miuix Glass. */
    FloatingNavigationBar,

    /** Compact floating navigation bar rendered by Miuix Glass. */
    FloatingNavigationBarCompact,

    /** @see [NavigationSuiteType.ShortNavigationBarCompact] */
    ShortNavigationBarCompact,

    /** @see [NavigationSuiteType.ShortNavigationBarMedium] */
    ShortNavigationBarMedium,

    /** @see [NavigationSuiteType.WideNavigationRailCollapsed] */
    WideNavigationRailCollapsed,

    /** @see [NavigationSuiteType.WideNavigationRailExpanded] */
    WideNavigationRailExpanded,

    /** @see [NavigationSuiteType.NavigationBar] */
    NavigationBar,

    /** @see [NavigationSuiteType.NavigationRail] */
    NavigationRail,

    /** @see [NavigationSuiteType.NavigationDrawer] */
    NavigationDrawer,

    /** @see [NavigationSuiteType.None] */
    None;

    companion object {
        fun fromNavigationSuiteType(type: NavigationSuiteType, floating: Boolean): MainNavigationSuiteType {
            if (type.isNavigationBar && floating) {
                return FloatingNavigationBar
            }
            return when (type) {
                NavigationSuiteType.ShortNavigationBarCompact -> ShortNavigationBarCompact
                NavigationSuiteType.ShortNavigationBarMedium -> ShortNavigationBarMedium
                NavigationSuiteType.WideNavigationRailCollapsed -> WideNavigationRailCollapsed
                NavigationSuiteType.WideNavigationRailExpanded -> WideNavigationRailExpanded
                NavigationSuiteType.NavigationBar -> NavigationBar
                NavigationSuiteType.NavigationRail -> NavigationRail
                NavigationSuiteType.NavigationDrawer -> NavigationDrawer
                NavigationSuiteType.None -> None
                else -> None
            }
        }

        val MainNavigationSuiteType.isFloatingNavigationBar
            get() = this == FloatingNavigationBar || this == FloatingNavigationBarCompact

    }
}