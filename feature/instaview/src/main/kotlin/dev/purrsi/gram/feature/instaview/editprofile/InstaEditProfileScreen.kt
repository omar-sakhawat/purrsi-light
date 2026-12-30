package dev.purrsi.gram.feature.instaview.editprofile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.repository.ProfileRepository
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.R
import dev.purrsi.gram.feature.instaview.icon.InstaBackIcon
import dev.purrsi.gram.feature.instaview.icon.InstaCheckIcon
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

/** How much of the row the gray label takes. */
private const val LABEL_WIDTH_FRACTION = 0.28f

/** The edit-profile page's fields, as the messenger has them and where the account's real link stands. */
data class InstaEditProfileUi(
    val name: String = "",
    val username: String = "",
    val bio: String = "",
    val link: String = "",
    val saved: Boolean = false,
)

/**
 * The edit-profile page's worker (owner Track-6, mock `ui-previews/instaview-editprofile.svg`): the account's real
 * editable profile, saved through [ProfileRepository] — name, username and bio, and a real photo upload. The link row
 * shows the account's real link (the messenger's own); the mock's email and gender rows are dropped — the messenger
 * has no such fields to really edit (owner rule ②).
 */
@HiltViewModel
class InstaEditProfileViewModel
    @Inject
    constructor(
        private val profiles: ProfileRepository,
    ) : ViewModel() {
        private val _ui = mutableStateOf(InstaEditProfileUi())

        /** The page's fields. */
        val ui: MutableState<InstaEditProfileUi> = _ui

        /** Loads the account's editable fields and its real link. */
        fun open() {
            viewModelScope.launch {
                val profile = (profiles.editableProfile() as? Outcome.Success)?.value
                val link = (profiles.profileLink() as? Outcome.Success)?.value?.url.orEmpty()
                val name =
                    listOfNotNull(profile?.firstName, profile?.lastName?.takeIf { it.isNotEmpty() })
                        .joinToString(" ")
                _ui.value =
                    InstaEditProfileUi(
                        name = name,
                        username = profile?.username.orEmpty(),
                        bio = profile?.bio.orEmpty(),
                        link = link,
                    )
            }
        }

        /** What the name field holds. */
        fun setName(name: String) {
            _ui.value = _ui.value.copy(name = name, saved = false)
        }

        /** What the username field holds. */
        fun setUsername(username: String) {
            _ui.value = _ui.value.copy(username = username, saved = false)
        }

        /** What the bio field holds. */
        fun setBio(bio: String) {
            _ui.value = _ui.value.copy(bio = bio, saved = false)
        }

        /** Saves the fields where the messenger takes them: name (split), username and bio. */
        fun save() {
            val state = _ui.value
            viewModelScope.launch {
                val parts = state.name.trim().split(" ", limit = 2)
                profiles.setName(parts.firstOrNull().orEmpty(), parts.getOrNull(1).orEmpty())
                profiles.setUsername(state.username.trim().removePrefix("@"))
                profiles.setBio(state.bio.trim())
                _ui.value = _ui.value.copy(saved = true)
            }
        }

        /** Uploads the picked photo as the account's profile photo, for real. */
        fun savePhoto(path: String) {
            viewModelScope.launch {
                profiles.setProfilePhoto(path) { }
                _ui.value = _ui.value.copy(saved = true)
            }
        }
    }

/**
 * The edit-profile page: the mock's fields over the real profile, a real photo picker on «تغییر عکس نمایه», and the
 * check in the bar really saves (the messenger's own name, username and bio).
 */
@Composable
internal fun InstaEditProfileScreen(
    onBack: () -> Unit,
    viewModel: InstaEditProfileViewModel = hiltViewModel(),
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    val ui by viewModel.ui
    LaunchedEffect(Unit) { viewModel.open() }
    val picker = rememberPhotoPicker(viewModel::savePhoto)
    Column(
        Modifier
            .fillMaxSize()
            .background(colors.page)
            .verticalScroll(rememberScrollState()),
    ) {
        EditProfileBar(onBack = onBack, saved = ui.saved, onSave = viewModel::save)
        Column(
            Modifier.fillMaxWidth().padding(vertical = dim.large),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Avatar(photo = null, name = ui.name, id = 0L, size = dim.profileAvatar)
            Text(
                stringResource(R.string.insta_change_photo),
                color = colors.blue,
                style = MaterialTheme.typography.labelLarge,
                modifier =
                    Modifier
                        .clickable {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }.padding(top = dim.medium),
            )
        }
        EditField(
            label = stringResource(R.string.insta_name),
            value = ui.name,
            onValue = viewModel::setName,
        )
        EditField(
            label = stringResource(R.string.insta_username),
            value = ui.username,
            onValue = viewModel::setUsername,
        )
        EditField(
            label = stringResource(R.string.insta_bio),
            value = ui.bio,
            onValue = viewModel::setBio,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = dim.large, vertical = dim.mediumPlus),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.insta_link),
                color = colors.secondary,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.fillMaxWidth(LABEL_WIDTH_FRACTION),
            )
            Text(ui.link, color = colors.text, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

/** One labeled field of the edit-profile page: the gray label at the start (right), the editable text beside it. */
@Composable
@Suppress("DEPRECATION") // TODO: migrate to TextFieldState with explicit external-state synchronization.
private fun EditField(
    label: String,
    value: String,
    onValue: (String) -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = dim.large, vertical = dim.mediumPlus),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            color = colors.secondary,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.fillMaxWidth(LABEL_WIDTH_FRACTION),
        )
        BasicTextField(
            value = value,
            onValueChange = onValue,
            modifier = Modifier.weight(1f),
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.text),
            singleLine = label != stringResource(R.string.insta_bio),
            cursorBrush = SolidColor(colors.text),
        )
    }
}

/** The page's top bar: back at the start, the title, and the check that saves at the end. */
@Composable
private fun EditProfileBar(
    onBack: () -> Unit,
    saved: Boolean,
    onSave: () -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(dim.large),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dim.medium),
    ) {
        InstaBackIcon(color = colors.text, modifier = Modifier.clickable(onClick = onBack))
        Text(
            stringResource(R.string.insta_edit_profile),
            color = colors.text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.weight(1f))
        InstaCheckIcon(
            color = if (saved) colors.secondary else colors.blue,
            modifier =
                Modifier.clickable {
                    onSave()
                },
        )
    }
}

/** The photo picker of «تغییر عکس نمایه»: copies the picked image into the cache and hands its path to [onPicked]. */
@Composable
private fun rememberPhotoPicker(onPicked: (String) -> Unit): ActivityResultLauncher<PickVisualMediaRequest> {
    val context = LocalContext.current
    return rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val copy = File(context.cacheDir, "purrsi_profile_photo.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                copy.outputStream().use { output -> input.copyTo(output) }
            }
            onPicked(copy.absolutePath)
        }
    }
}
