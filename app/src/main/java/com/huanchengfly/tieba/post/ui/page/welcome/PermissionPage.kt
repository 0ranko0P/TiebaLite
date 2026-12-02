package com.huanchengfly.tieba.post.ui.page.welcome

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.repository.user.Settings
import com.huanchengfly.tieba.post.ui.models.settings.PrivacySettings
import com.huanchengfly.tieba.post.ui.page.settings.appLinkPreference
import com.huanchengfly.tieba.post.ui.page.settings.clipboardPreference
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.SegmentedPreference
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.SegmentedPrefsScope
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.SegmentedPrefsScreen
import com.huanchengfly.tieba.post.utils.PermissionUtils.askPermission
import com.huanchengfly.tieba.post.utils.PermissionUtils.onDenied
import com.huanchengfly.tieba.post.utils.PermissionUtils.onGranted
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val PermissionTitleVerticalPadding: Dp = 8.dp

@Immutable
private class PermissionInfo(
    val icon: ImageVector,
    val name: Int,
    val description: Int,
    val permission: String
)

private fun SegmentedPrefsScope.permissionPreference(
    info: PermissionInfo,
    onRequest: (PermissionInfo) -> Unit
) {
    customPreference { position ->
        SegmentedPreference(
            title = info.name,
            summary = info.description,
            position = position,
            containerColor = welcomePreferenceContainerColor(),
            containerBorderColor = welcomePreferenceBorderColor(),
            leadingIcon = info.icon,
            trailingContent = {
                Text(
                    text = stringResource(R.string.button_grant),
                    color = MiuixTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                    style = MiuixTheme.textStyles.body1
                )
            },
            onClick = { onRequest(info) }
        )
    }
}

@Composable
fun PermissionPage(
    modifier: Modifier = Modifier,
    settings: Settings<PrivacySettings>,
    uiState: WelcomeState,
    onPermissionResult: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    // Notification authorization goes straight to the system prompt in setup;
    // the extra in-app PermissionTip card is redundant with the row summary.
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onPermissionResult(Manifest.permission.POST_NOTIFICATIONS, granted)
    }

    // Map permissions to UI Model
    val permissionEssential = uiState.permissionEssential?.let {
        remember(it.size) { it.mapToPermissionInfo() }
    }
    val permissionOpt = uiState.permissionOptional?.let {
        remember(it.size) { it.mapToPermissionInfo() }
    }

    val onRequestPermission: (PermissionInfo) -> Unit = { info ->
        if (
            info.permission == Manifest.permission.POST_NOTIFICATIONS &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        ) {
            notificationPermissionLauncher.launch(info.permission)
        } else {
            coroutineScope.launch {
                context.askPermission(desc = info.description, info.permission)
                    .onGranted { onPermissionResult(info.permission, true) }
                    .onDenied { onPermissionResult(info.permission, false) }
            }
        }
    }

    val preferenceContainerColor = welcomePreferenceContainerColor()
    val preferenceBorderColor = welcomePreferenceBorderColor()

    // HyperOS setup geometry: option cards anchor to the bottom, under the
    // shared step header, just above the action bar.
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        SegmentedPrefsScreen(
            modifier = Modifier.fillMaxWidth(),
            settings = settings,
            initialValue = PrivacySettings(),
            contentPadding = PaddingValues(bottom = 8.dp),
            containerColor = preferenceContainerColor,
            containerBorderColor = preferenceBorderColor,
            scrollEnabled = false,
        ) {
            if (!permissionEssential.isNullOrEmpty()) {
                group(title = R.string.title_permission_essential, titleVerticalPadding = PermissionTitleVerticalPadding) {
                    permissionEssential.fastForEach { info ->
                        permissionPreference(info = info, onRequest = onRequestPermission)
                    }
                }
            }

            if (!permissionOpt.isNullOrEmpty()) {
                group(title = R.string.title_permission_optional, titleVerticalPadding = PermissionTitleVerticalPadding) {
                    permissionOpt.fastForEach { info ->
                        permissionPreference(info = info, onRequest = onRequestPermission)
                    }
                }
            }

            group(title = R.string.title_settings_privacy, titleVerticalPadding = PermissionTitleVerticalPadding) {
                appLinkPreference(
                    containerColor = preferenceContainerColor,
                    containerBorderColor = preferenceBorderColor,
                )

                clipboardPreference()
            }
        }
    }
}

private fun List<String>.mapToPermissionInfo(): List<PermissionInfo> = map {
    when (it) {
        Manifest.permission.READ_PHONE_STATE -> PermissionInfo(
            icon = AppIcons.Phone,
            name = R.string.common_permission_phone,
            description = R.string.tip_permission_phone,
            permission = it
        )

        Manifest.permission.POST_NOTIFICATIONS -> PermissionInfo(
            icon = AppIcons.NotificationFill,
            name = R.string.common_permission_post_notifications,
            description = R.string.desc_permission_post_notifications,
            permission = it
        )

        else -> throw RuntimeException()
    }
}
