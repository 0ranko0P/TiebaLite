package com.huanchengfly.tieba.post.ui.page.user.edit

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.annotation.ColorInt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imeNestedScroll
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.activities.UCropActivity
import com.huanchengfly.tieba.post.activities.UCropActivity.Companion.UCropContract
import com.huanchengfly.tieba.post.arch.LoadStatus
import com.huanchengfly.tieba.post.arch.collectUiEventWithLifecycle
import com.huanchengfly.tieba.post.core.designsystem.theme.TiebaLiteTheme
import com.huanchengfly.tieba.post.core.ui.animation.FadedVisibility
import com.huanchengfly.tieba.post.core.ui.component.ActionItem
import com.huanchengfly.tieba.post.core.ui.modifier.clickableNoIndication
import com.huanchengfly.tieba.post.core.ui.util.ThemeUtil
import com.huanchengfly.tieba.post.core.ui.util.toastShort
import com.huanchengfly.tieba.post.ui.models.user.EditProfile
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.CenterAlignedTopAppBar
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.NetworkImage
import com.huanchengfly.tieba.post.ui.widgets.compose.OutlineCounterTextField
import com.huanchengfly.tieba.post.ui.widgets.compose.states.StateScreen
import com.yalantis.ucrop.UCrop
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

private val Context.croppedPortrait: File
    get() = File(cacheDir, "cropped_portrait")

/**
 * @return UCrop to launch [UCropActivity]
 * */
private fun buildUCropOptions(
    sourceUri: Uri,
    destUri: Uri,
    @ColorInt primaryColor: Int
): UCrop {
    return UCrop.of(sourceUri, destUri)
        .withAspectRatio(1f, 1f)
        .withOptions(UCrop.Options().apply {
            setShowCropFrame(true)
            setShowCropGrid(true)
            setToolbarColor(primaryColor)
            setLogoColor(primaryColor)
            setCompressionFormat(Bitmap.CompressFormat.JPEG)
        })
}

@Composable
private fun rememberPortraitPicker(onPicked: (File) -> Unit): ManagedActivityResultLauncher<PickVisualMediaRequest, Uri?> {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Launch UCropActivity for result (cropped portrait)
    val uCropLauncher = rememberLauncherForActivityResult(UCropContract()) { result ->
        result?.run { // null when RESULT_CANCELED, do nothing
            onSuccess {
                onPicked(context.croppedPortrait)
            }
            onFailure { e ->
                context.toastShort(e.message ?: context.getString(R.string.error_unknown))
            }
        }
    }

    return rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult

        coroutineScope.launch {
            delay(240L) // Wait exit animation of MediaPicker Activity

            // Launch UCropActivity now
            val colorScheme = ThemeUtil.getRawTheme().colorScheme
            val primaryColor = colorScheme.primary.toArgb()
            val out = Uri.fromFile(context.croppedPortrait)
            uCropLauncher.launch(buildUCropOptions(uri, out, primaryColor))
        }
    }
}

@Composable
fun EditProfilePage(
    onBackPressed: () -> Unit,
    viewModel: EditProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val portraitPickerLauncher = rememberPortraitPicker(
        onPicked = { viewModel.onUploadPortrait(it) }
    )

    viewModel.uiEvent.collectUiEventWithLifecycle { event ->
        when (event) {
            is EditProfileEvent.SubmitSuccess -> {
                toastShort(R.string.toast_success)
                onBackPressed()
            }

            is EditProfileEvent.SubmitFail -> toastShort(event.message)

            is EditProfileEvent.UploadPortrait -> toastShort(event.message)
        }
    }

    EditProfileScaffold(
        uiState = uiState,
        onBackPressed = onBackPressed,
        onSubmitProfile = viewModel::onSubmitProfile,
        onUploadPortrait = {
            portraitPickerLauncher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditProfileScaffold(
    uiState: EditProfileState,
    onBackPressed: () -> Unit,
    onSubmitProfile: (EditProfile) -> Unit,
    onUploadPortrait: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    var editProfile: EditProfile? by remember(uiState) { mutableStateOf(null) }
    uiState.edit?.let {
        LaunchedEffect(editProfile == null) {
            editProfile = it // Copy this profile for edit
        }
    }

    MyScaffold(
        topBar = {
            CenterAlignedTopAppBar(
                titleRes = R.string.title_activity_edit_profile,
                navigationIcon = { BackNavigationIcon(onBackPressed = onBackPressed) },
                actions = {
                    val edit = editProfile ?: return@CenterAlignedTopAppBar
                    val allowSubmit = !uiState.isSubmitting && !edit.nickName.isEmpty() && edit != uiState.edit
                    FadedVisibility(visible = allowSubmit) {
                        ActionItem(
                            icon = Icons.Rounded.Save,
                            contentDescription = R.string.button_save_profile,
                            enabled = allowSubmit,
                            onClick = { onSubmitProfile(editProfile!!) }
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        backgroundColor = MaterialTheme.colorScheme.background,
    ) { contentPadding ->
        StateScreen(
            isLoading = uiState.load == LoadStatus.Loading,
            error = (uiState.load as? LoadStatus.Error)?.error,
            screenPadding = contentPadding,
        ) {
            editProfile?.let { profile ->
                Container(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(contentPadding)
                        .imePadding()
                        .imeNestedScroll()
                        .nestedScroll(scrollBehavior.nestedScrollConnection)
                        .verticalScroll(rememberScrollState()),
                ) {
                    EditProfileCard(
                        avatar = uiState.avatarUrl ?: "",
                        name = uiState.name,
                        nickName = profile.nickName,
                        sex = profile.sex,
                        intro = profile.intro,
                        onNickNameChange = {
                            editProfile = profile.copy(nickName = it.trim())
                        },
                        onIntroChange = {
                            editProfile = profile.copy(intro = it)
                        },
                        onSexChange = {
                            editProfile = profile.copy(sex = it)
                        },
                        onUploadPortrait = onUploadPortrait,
                    )
                }
            }
        }
    }
}

@Composable
private fun SexDropdownMenuBox(modifier: Modifier = Modifier, sex: Int, onSexChange: (Int) -> Unit) {
    val context = LocalContext.current
    val options = remember {
        persistentMapOf(
            1 to context.getString(R.string.profile_sex_male),
            2 to context.getString(R.string.profile_sex_female)
        )
    }
    val (expanded, setExpanded) = remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = setExpanded,
        modifier = modifier.fillMaxWidth(),
    ) {
        OutlinedTextField(
            value = options[sex] ?: "?",
            onValueChange = {/* ReadOnly */},
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            readOnly = true,
            label = {
                Text(text = stringResource(id = R.string.profile_sex))
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
        )

        ExposedDropdownMenu(
            modifier = Modifier.heightIn(max = 280.dp),
            expanded = expanded,
            onDismissRequest = { setExpanded(false) },
        ) {
            options.forEach { (option, title) ->
                DropdownMenuItem(
                    text = { Text(title, style = MaterialTheme.typography.bodyLarge) },
                    onClick = {
                        setExpanded(false)
                        if (option != sex) {
                            onSexChange(option)
                        }
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}

@Composable
private fun UserAvatarPicker(modifier: Modifier = Modifier, avatar: String, onPick: () -> Unit) {
    Box(
        modifier = modifier.clickableNoIndication(onClick = onPick)
    ) {
        NetworkImage(
            imageUrl = avatar,
            contentDescription = stringResource(id = R.string.upload_portrait),
            modifier = Modifier
                .matchParentSize()
                .clip(CircleShape)
        )
        // Picker icon with border
        Surface(
            modifier = Modifier
                .size(26.dp)
                .background(color = MaterialTheme.colorScheme.background, shape = CircleShape)
                .padding(1.dp)
                .align(Alignment.BottomEnd),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
        ) {
            Icon(
                imageVector = Icons.Rounded.PhotoCamera,
                contentDescription = null,
                modifier = Modifier
                    .matchParentSize()
                    .padding(4.dp),
            )
        }
    }
}

@Composable
private fun EditProfileCard(
    modifier: Modifier = Modifier,
    avatar: String,
    name: String,
    nickName: String,
    sex: Int,
    intro: String?,
    //birthdayShowStatus: Boolean,
    //birthdayTime: Long,
    onNickNameChange: (String) -> Unit = {},
    onSexChange: (Int) -> Unit = {},
    onIntroChange: (String) -> Unit = {},
    onUploadPortrait: () -> Unit = {},
) {
    val context = LocalContext.current
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        UserAvatarPicker(
            modifier = Modifier
                .padding(vertical = 16.dp)
                .size(96.dp),
            avatar = avatar,
            onPick = onUploadPortrait
        )

        OutlinedTextField(
            value = name,
            onValueChange = {/* ReadOnly */ },
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            label = { Text(text = stringResource(id = R.string.title_username)) },
            singleLine = true,
        )

        OutlinedTextField(
            value = nickName,
            onValueChange = onNickNameChange,
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(text = stringResource(id = R.string.title_nickname))
            },
            singleLine = true,
        )

        SexDropdownMenuBox(sex = sex, onSexChange = onSexChange)

        OutlineCounterTextField(
            value = intro.orEmpty(),
            onValueChange = onIntroChange,
            modifier = Modifier.fillMaxWidth(),
            maxLength = 500,
            onLengthBeyondRestrict = {
                context.toastShort(R.string.toast_intro_length_beyond_restrict)
            },
            label = {
                Text(text = stringResource(id = R.string.title_intro))
            },
            placeholder = { Text(text = stringResource(id = R.string.tip_no_intro)) },
        )
    }
}

@Preview
@Composable
private fun EditProfileCardPreview() = TiebaLiteTheme {
    Surface {
        EditProfileCard(
            avatar = "",
            name = "test",
            nickName = "test",
            sex = 1,
            intro = "test",
        )
    }
}
