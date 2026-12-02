package com.huanchengfly.tieba.post.ui.page.main

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.models.database.Account
import com.huanchengfly.tieba.post.ui.widgets.compose.AccountNavIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.Sizes
import com.huanchengfly.tieba.post.utils.LocalAccount
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

val ColorScheme.vibrantFloatingNavigationBarColor: Color
    get() = surfaceColorAtElevation(4.dp)

val ColorScheme.vibrantFloatingNavigationBarContentColor: Color
    get() = onSurface

@Composable
fun TbDrawerNavigationAction(
    onLoginClicked: () -> Unit,
    modifier: Modifier = Modifier,
    account: Account? = LocalAccount.current,
) {
    if (account != null) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = modifier.padding(all = 16.dp)
        ) {
            AccountNavIcon(onLoginClicked = onLoginClicked, size = Sizes.Large)
            Text(
                text = account.nickname ?: account.name,
                modifier = Modifier.fillMaxWidth(),
                style = MiuixTheme.textStyles.title3,
                maxLines = 1,
            )
        }
    } else {
        val context = LocalContext.current
        Row(
            modifier = modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.ic_splash),
                contentDescription = null,
                modifier = Modifier.size(Sizes.Small)
            )
            Text(
                text = remember { context.getString(R.string.app_name).uppercase() },
                modifier = Modifier.fillMaxWidth(),
                style = MiuixTheme.textStyles.title1,
                color = MiuixTheme.colorScheme.primary
            )
        }
    }
}
