package com.huanchengfly.tieba.post.ui.page.settings

import com.huanchengfly.tieba.post.ui.miuix.AppIcons
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.huanchengfly.tieba.post.ui.common.AppNavigator
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.models.database.Account
import com.huanchengfly.tieba.post.repository.user.Settings
import com.huanchengfly.tieba.post.ui.page.Destination.Login
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import com.huanchengfly.tieba.post.ui.miuix.LocalLiquidGlassPopupBackdrop
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.SegmentedPreference
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.StringLabelOptions
import com.huanchengfly.tieba.post.ui.widgets.compose.preference.preference
import com.huanchengfly.tieba.post.ui.widgets.compose.rememberDialogState
import com.huanchengfly.tieba.post.utils.AccountUtil
import com.huanchengfly.tieba.post.utils.LocalAccount
import com.huanchengfly.tieba.post.utils.StringUtil.normalized
import com.huanchengfly.tieba.post.utils.TiebaUtil
import com.huanchengfly.tieba.post.utils.launchUrl
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
private fun Flow<List<Account>>.collectLabelOptionsAsState(): State<StringLabelOptions<Long>> {
    return produceState(initialValue = emptyMap(), this) {
        this@collectLabelOptionsAsState
            .map { accounts ->
                accounts.associate { it.uid to it.name }
            }
            .collect { value = it }
    }
}

@Composable
fun AccountManagePage(
    myLittleTailSettings: Settings<String>,
    navigator: AppNavigator,
    /** 面板模式：平板设置页的右栏自己画标题栏，本页不再画自己的顶栏。 */
    paneMode: Boolean = false,
) {
    val context = LocalContext.current
    val accountUtil = remember { AccountUtil.getInstance() }
    val account = LocalAccount.current ?: return
    val accountName = account.nickname ?: account.name
    val accounts by accountUtil.allAccounts.collectLabelOptionsAsState()

    SettingsScaffold(
        titleRes = R.string.title_account_manage,
        onBack = navigator::navigateUp,
        paneMode = paneMode,
    ) {
        group(verticalPadding = 16.dp) {
            if (accounts.size > 1) {
                listPref(
                    value = account.uid,
                    title = context.getString(R.string.title_switch_account),
                    onValueChange = accountUtil::switchAccount,
                    options = accounts,
                )
            } else {
                preference(
                    title = accountName,
                    icon = AppIcons.ContactsCircle,
                )
            }

            preference(
                title = R.string.title_new_account,
                onClick = { navigator.navigate(Login) },
            )

            customPreference { position ->
                val logoutDialogState = rememberDialogState()
                SegmentedPreference(
                    title = R.string.title_exit_account,
                    position = position,
                    onClick = logoutDialogState::show,
                )

                GlassDialog(
                    show = logoutDialogState.show,
                    onDismissRequest = { logoutDialogState.show = false },
                    backdrop = LocalLiquidGlassPopupBackdrop.current,
                    title = stringResource(R.string.title_exit_account),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        GlassDialogButton(
                            onClick = { logoutDialogState.show = false },
                            modifier = Modifier.weight(1f),
                        ) {
                            MiuixText(
                                text = stringResource(id = R.string.button_cancel),
                                style = MiuixTheme.textStyles.button,
                            )
                        }
                        GlassDialogButton(
                            onClick = {
                                if (accounts.size == 1) {
                                    navigator.navigateUp()
                                }
                                accountUtil.exit(context.applicationContext, account)
                                logoutDialogState.show = false
                            },
                            modifier = Modifier.weight(1f),
                            role = GlassDialogButtonRole.Primary,
                        ) {
                            MiuixText(
                                text = stringResource(id = R.string.button_sure),
                                style = MiuixTheme.textStyles.button,
                            )
                        }
                    }
                }
            }
        }

        group(title = R.string.settings_group_account_expire, titleVerticalPadding = Dp.Hairline) {
            customPreference {
                MiuixText(
                    text = stringResource(id = R.string.tip_account_error),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        group(title = R.string.settings_group_account_edit) {
            preference(
                title = R.string.title_modify_username,
                onClick = {
                    val url = "https://wappass.baidu.com/static/manage-chunk/change-username.html#/showUsername"
                    launchUrl(context, navigator, url)
                },
            )

            preference(
                title = R.string.title_copy_bduss,
                onClick = { TiebaUtil.copyText(context, account.bduss, isSensitive = true) },
            )

            customPreference(key = R.string.title_my_tail) { position ->
                val dialogState = rememberDialogState()
                val myLittleTail by myLittleTailSettings.collectAsStateWithLifecycle(initialValue = "")

                SegmentedPreference(
                    title = stringResource(id = R.string.title_my_tail),
                    position = position,
                    onClick = dialogState::show
                )

                var tailText by remember { mutableStateOf(myLittleTail) }
                LaunchedEffect(dialogState.show) {
                    if (dialogState.show) tailText = myLittleTail
                }
                val tailFocusRequester = remember { FocusRequester() }
                val softwareKeyboardController = LocalSoftwareKeyboardController.current
                fun commitTail() {
                    val newValue = tailText.normalized().trim()
                    if (newValue != myLittleTail) {
                        myLittleTailSettings.set(newValue)
                    }
                }
                GlassDialog(
                    show = dialogState.show,
                    onDismissRequest = { dialogState.show = false },
                    backdrop = LocalLiquidGlassPopupBackdrop.current,
                    title = stringResource(id = R.string.title_dialog_modify_little_tail),
                ) {
                    LaunchedEffect(dialogState.show) {
                        if (dialogState.show) tailFocusRequester.requestFocus()
                    }
                    MiuixTextField(
                        value = tailText,
                        onValueChange = { tailText = it },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            softwareKeyboardController?.hide()
                            dialogState.show = false
                            commitTail()
                        }),
                        modifier = Modifier
                            .focusRequester(tailFocusRequester)
                            .fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        GlassDialogButton(
                            onClick = { dialogState.show = false },
                            modifier = Modifier.weight(1f),
                        ) {
                            MiuixText(
                                text = stringResource(id = R.string.button_cancel),
                                style = MiuixTheme.textStyles.button,
                            )
                        }
                        GlassDialogButton(
                            onClick = {
                                dialogState.show = false
                                commitTail()
                            },
                            modifier = Modifier.weight(1f),
                            role = GlassDialogButtonRole.Primary,
                        ) {
                            MiuixText(
                                text = stringResource(id = R.string.button_sure),
                                style = MiuixTheme.textStyles.button,
                            )
                        }
                    }
                }
            }
        }
    }
}