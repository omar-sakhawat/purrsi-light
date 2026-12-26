package dev.purrsi.gram.feature.chat.ui.kept

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.domain.model.KeptDeletedMessage
import dev.purrsi.gram.core.domain.model.KeptMedia
import dev.purrsi.gram.core.ui.file.ExternalFileResult
import dev.purrsi.gram.core.ui.file.viewTdlibFile
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.chat.R
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import dev.purrsi.gram.core.ui.R as UiR

/** Seconds to milliseconds, for the kept moment's date. */
private const val MILLIS_PER_SECOND = 1000L

/** The kept deleted messages page, with its view model. */
@Composable
internal fun KeptDeletedRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KeptDeletedViewModel = hiltViewModel(),
) {
    val deleted by viewModel.deleted.collectAsStateWithLifecycle()
    val keptMedia by viewModel.keptMedia.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    KeptDeletedScreen(
        deleted = deleted,
        keptMedia = keptMedia,
        onClearAll = viewModel::clearAll,
        onOpenMedia = { media ->
            val chooser = resources.getString(R.string.content_open_with)
            val mime = if (media.isVideo) "video/mp4" else "image/jpeg"
            val result = with(context) { viewTdlibFile(media.path, mime, chooser) }
            val notice =
                when (result) {
                    ExternalFileResult.Started -> ""
                    ExternalFileResult.NoApp -> resources.getString(R.string.content_no_app_for_file)
                    ExternalFileResult.Unavailable -> resources.getString(R.string.content_file_unavailable)
                }
            if (notice.isNotEmpty()) scope.launch { snackbarHostState.showSnackbar(notice) }
        },
        onBack = onBack,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )
}

/**
 * The kept deleted messages page: what this phone kept ([deleted] and the view-once [keptMedia] it kept a copy of,
 * the owner's 2026-12-24 order), forgetting it all ([onClearAll]), a kept copy opened in another app
 * ([onOpenMedia]), [onBack].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun KeptDeletedScreen(
    deleted: ImmutableList<KeptDeletedMessage>,
    keptMedia: ImmutableList<KeptMedia>,
    onClearAll: () -> Unit,
    onOpenMedia: (KeptMedia) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val isEmpty = deleted.isEmpty() && keptMedia.isEmpty()
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.kept_deleted_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(UiR.drawable.ic_arrow_back), stringResource(R.string.kept_deleted_back))
                    }
                },
                actions = {
                    if (!isEmpty) {
                        TextButton(onClick = onClearAll) { Text(stringResource(R.string.kept_deleted_clear)) }
                    }
                },
            )
        },
    ) { padding ->
        if (isEmpty) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.kept_deleted_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(MaterialTheme.spacing.extraExtraLarge),
                )
            }
        } else {
            KeptDeletedList(
                deleted = deleted,
                keptMedia = keptMedia,
                onOpenMedia = onOpenMedia,
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
            )
        }
    }
}

/** The kept deleted messages, then the section of kept view-once media (the owner's 2026-12-24 order). */
@Composable
private fun KeptDeletedList(
    deleted: ImmutableList<KeptDeletedMessage>,
    keptMedia: ImmutableList<KeptMedia>,
    onOpenMedia: (KeptMedia) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier) {
        items(deleted, key = { "${it.chatId}_${it.messageId}" }) { message ->
            KeptDeletedRow(message)
        }
        if (keptMedia.isNotEmpty()) {
            item(key = "kept_media_header") {
                Text(
                    text = stringResource(R.string.kept_media_section),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = MaterialTheme.spacing.large,
                                vertical = MaterialTheme.spacing.medium,
                            ),
                )
            }
        }
        items(keptMedia, key = { "media_${it.chatId}_${it.messageId}" }) { media ->
            KeptMediaRow(media, onClick = { onOpenMedia(media) })
        }
    }
}

/** One kept view-once photo or video: who sent it, what it is, and when this phone kept its copy. */
@Composable
private fun KeptMediaRow(
    media: KeptMedia,
    onClick: () -> Unit,
) {
    val kind = stringResource(if (media.isVideo) R.string.kept_media_video else R.string.kept_media_photo)
    val sender = media.sender.ifBlank { stringResource(R.string.kept_deleted_unknown_sender) }
    val keptAt =
        DateFormat
            .getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
            .format(Date(media.keptAt * MILLIS_PER_SECOND))
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.medium),
    ) {
        Text(text = sender, style = MaterialTheme.typography.titleSmall)
        Text(
            text = stringResource(R.string.kept_media_line, kind, keptAt),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** One kept deleted message: who sent it and what it said when this phone last saw it. */
@Composable
private fun KeptDeletedRow(message: KeptDeletedMessage) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.spacing.large, vertical = MaterialTheme.spacing.medium),
    ) {
        Text(
            text = message.sender.ifBlank { stringResource(R.string.kept_deleted_unknown_sender) },
            style = MaterialTheme.typography.titleSmall,
        )
        Text(text = message.text, style = MaterialTheme.typography.bodyMedium)
    }
}
