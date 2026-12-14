package eu.kanade.presentation.manga.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AppBarTitle
import eu.kanade.presentation.components.DownloadDropdownMenu
import eu.kanade.presentation.components.DropdownMenu
import eu.kanade.presentation.manga.DownloadAction
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.ArrowBack
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.FilterList
import mihon.icons.materialsymbols.rounded.FlipToBack
import mihon.icons.materialsymbols.rounded.MoreVert
import mihon.icons.materialsymbols.rounded.SelectAll
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.theme.active

@Composable
fun MangaToolbar(
    title: String,
    hasFilters: Boolean,
    navigateUp: () -> Unit,
    onClickFilter: () -> Unit,
    onClickShare: (() -> Unit)?,
    onClickDownload: ((DownloadAction) -> Unit)?,
    onClickEditCategory: (() -> Unit)?,
    onClickRefresh: () -> Unit,
    onClickMigrate: (() -> Unit)?,
    onClickEditNotes: () -> Unit,

    // For action mode
    actionModeCounter: Int,
    onCancelActionMode: () -> Unit,
    onSelectAll: () -> Unit,
    onInvertSelection: () -> Unit,

    titleAlphaProvider: () -> Float,
    backgroundAlphaProvider: () -> Float,
    modifier: Modifier = Modifier,
) {
    val isActionMode = actionModeCounter > 0
    var downloadExpanded by remember { mutableStateOf(false) }
    var overflowExpanded by remember { mutableStateOf(false) }

    TopAppBar(
        modifier = modifier,
        title = {
            if (isActionMode) {
                AppBarTitle(actionModeCounter.toString())
            } else {
                AppBarTitle(title, modifier = Modifier.alpha(titleAlphaProvider()))
            }
        },
        navigationIcon = {
            if (isActionMode) {
                GlassIconButton(
                    icon = MaterialSymbols.Rounded.Close,
                    contentDescription = stringResource(MR.strings.action_cancel),
                    onClick = onCancelActionMode,
                )
            } else {
                GlassIconButton(
                    icon = MaterialSymbols.AutoMirroredRounded.ArrowBack,
                    contentDescription = stringResource(MR.strings.action_bar_up_description),
                    onClick = navigateUp,
                )
            }
        },
        actions = {
            if (isActionMode) {
                GlassIconButton(
                    icon = MaterialSymbols.Rounded.SelectAll,
                    contentDescription = stringResource(MR.strings.action_select_all),
                    onClick = onSelectAll,
                )
                GlassIconButton(
                    icon = MaterialSymbols.Rounded.FlipToBack,
                    contentDescription = stringResource(MR.strings.action_select_inverse),
                    onClick = onInvertSelection,
                )
            } else {
                if (onClickDownload != null) {
                    Box {
                        GlassIconButton(
                            icon = MaterialSymbols.Rounded.Download,
                            contentDescription = stringResource(MR.strings.manga_download),
                            onClick = { downloadExpanded = !downloadExpanded },
                        )
                        DownloadDropdownMenu(
                            expanded = downloadExpanded,
                            onDismissRequest = { downloadExpanded = false },
                            onDownloadClicked = onClickDownload,
                        )
                    }
                }
                GlassIconButton(
                    icon = MaterialSymbols.Rounded.FilterList,
                    contentDescription = stringResource(MR.strings.action_filter),
                    tint = if (hasFilters) {
                        MaterialTheme.colorScheme.active
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    onClick = onClickFilter,
                )
                Box {
                    GlassIconButton(
                        icon = MaterialSymbols.Rounded.MoreVert,
                        contentDescription = stringResource(MR.strings.action_menu_overflow_description),
                        onClick = { overflowExpanded = !overflowExpanded },
                    )
                    DropdownMenu(
                        expanded = overflowExpanded,
                        onDismissRequest = { overflowExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(MR.strings.action_webview_refresh),
                                    fontWeight = FontWeight.Normal,
                                )
                            },
                            onClick = {
                                overflowExpanded = false
                                onClickRefresh()
                            },
                        )
                        if (onClickEditCategory != null) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(MR.strings.action_edit_categories),
                                        fontWeight = FontWeight.Normal,
                                    )
                                },
                                onClick = {
                                    overflowExpanded = false
                                    onClickEditCategory()
                                },
                            )
                        }
                        if (onClickMigrate != null) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(MR.strings.action_migrate),
                                        fontWeight = FontWeight.Normal,
                                    )
                                },
                                onClick = {
                                    overflowExpanded = false
                                    onClickMigrate()
                                },
                            )
                        }
                        if (onClickShare != null) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(MR.strings.action_share),
                                        fontWeight = FontWeight.Normal,
                                    )
                                },
                                onClick = {
                                    overflowExpanded = false
                                    onClickShare()
                                },
                            )
                        }
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(MR.strings.action_notes),
                                    fontWeight = FontWeight.Normal,
                                )
                            },
                            onClick = {
                                overflowExpanded = false
                                onClickEditNotes()
                            },
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme
                .surfaceColorAtElevation(3.dp)
                .copy(alpha = if (isActionMode) 1f else backgroundAlphaProvider()),
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurface,
        ),
    )
}

// Translucent circle button over the immersive header; COUI glass needs API 34 and a backdrop source.
@Composable
private fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.onSurface,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .padding(horizontal = 3.dp)
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f), CircleShape),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
        )
    }
}
