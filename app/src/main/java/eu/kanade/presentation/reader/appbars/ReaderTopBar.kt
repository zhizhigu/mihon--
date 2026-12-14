package eu.kanade.presentation.reader.appbars

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.DropdownMenu
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.ArrowBack
import mihon.icons.materialsymbols.rounded.Bookmark
import mihon.icons.materialsymbols.rounded.MoreVert
import mihon.icons.materialsymbols.roundedfilled.Bookmark
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun ReaderTopBar(
    mangaTitle: String?,
    chapterTitle: String?,
    navigateUp: () -> Unit,
    bookmarked: Boolean,
    onToggleBookmarked: () -> Unit,
    onOpenInWebView: (() -> Unit)?,
    onOpenInBrowser: (() -> Unit)?,
    onShare: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    var overflowExpanded by remember { mutableStateOf(false) }
    val hasOverflowActions = onOpenInWebView != null || onOpenInBrowser != null || onShare != null

    TopAppBar(
        modifier = modifier,
        title = {
            Column {
                mangaTitle?.let {
                    Text(
                        text = it,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                chapterTitle?.let {
                    Text(
                        text = it,
                        color = Color.White.copy(alpha = 0.75f),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.basicMarquee(repeatDelayMillis = 2_000),
                    )
                }
            }
        },
        navigationIcon = {
            ReaderGlassIconButton(
                icon = MaterialSymbols.AutoMirroredRounded.ArrowBack,
                contentDescription = stringResource(MR.strings.action_bar_up_description),
                onClick = navigateUp,
            )
        },
        actions = {
            ReaderGlassIconButton(
                icon = if (bookmarked) {
                    MaterialSymbols.RoundedFilled.Bookmark
                } else {
                    MaterialSymbols.Rounded.Bookmark
                },
                contentDescription = stringResource(
                    if (bookmarked) {
                        MR.strings.action_remove_bookmark
                    } else {
                        MR.strings.action_bookmark
                    },
                ),
                onClick = onToggleBookmarked,
            )
            if (hasOverflowActions) {
                Box {
                    ReaderGlassIconButton(
                        icon = MaterialSymbols.Rounded.MoreVert,
                        contentDescription = stringResource(MR.strings.action_menu_overflow_description),
                        onClick = { overflowExpanded = !overflowExpanded },
                    )
                    DropdownMenu(
                        expanded = overflowExpanded,
                        onDismissRequest = { overflowExpanded = false },
                    ) {
                        onOpenInWebView?.let { onClick ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(MR.strings.action_open_in_web_view),
                                        fontWeight = FontWeight.Normal,
                                    )
                                },
                                onClick = {
                                    overflowExpanded = false
                                    onClick()
                                },
                            )
                        }
                        onOpenInBrowser?.let { onClick ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(MR.strings.action_open_in_browser),
                                        fontWeight = FontWeight.Normal,
                                    )
                                },
                                onClick = {
                                    overflowExpanded = false
                                    onClick()
                                },
                            )
                        }
                        onShare?.let { onClick ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(MR.strings.action_share),
                                        fontWeight = FontWeight.Normal,
                                    )
                                },
                                onClick = {
                                    overflowExpanded = false
                                    onClick()
                                },
                            )
                        }
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor = Color.White,
        ),
    )
}

// Translucent circle button over the page; COUI glass needs API 34 and a backdrop source.
@Composable
internal fun ReaderGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .padding(horizontal = 3.dp)
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
        )
    }
}
