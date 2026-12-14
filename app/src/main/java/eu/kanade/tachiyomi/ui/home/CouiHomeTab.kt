package eu.kanade.tachiyomi.ui.home

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.result.LocalResultEventBus
import coil3.compose.AsyncImage
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import com.itos.coui.effect.couiGlassPanel
import com.itos.coui.icons.CouiIcons
import eu.kanade.tachiyomi.source.Source
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import mihon.app.di.appGraph
import mihon.core.navigation.GlobalSearchRoute
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute
import mihon.domain.manga.model.toDomainManga
import tachiyomi.domain.manga.model.Manga
import tachiyomi.domain.manga.model.MangaStatus
import tachiyomi.domain.manga.model.asMangaCover
import tachiyomi.source.local.isLocal
import java.util.Locale

private val HomeBackground = Color(0xFF0B0B10)
private val GlassFill = Color.White.copy(alpha = 0.16f)
private val GlassBorder = Color.White.copy(alpha = 0.28f)

/**
 * COUI home tab: full-bleed hero carousel fed by the selected installed source's
 * popular listing (MangaDex first when present), falling back to library
 * favorites, then to a placeholder that jumps to extension management.
 */
@Composable
fun CouiHomeTab() {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val resultEventBus = LocalResultEventBus.current
    val graph = remember(context) { context.appGraph }

    var sources by remember { mutableStateOf<List<Source>>(emptyList()) }
    var sourcesLoaded by remember { mutableStateOf(false) }
    var selectedSourceId by rememberSaveable { mutableStateOf<Long?>(null) }
    var useLibrary by rememberSaveable { mutableStateOf(false) }
    var items by remember { mutableStateOf<List<Manga>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var notice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val online = runCatching { graph.sourceManager.getOnlineSources() }
            .getOrDefault(emptyList())
            .filterNot { it.isLocal() }
            .sortedWith(
                compareByDescending<Source> { it.name.contains("MangaDex", ignoreCase = true) }
                    .thenBy { it.name.lowercase() },
            )
        sources = online
        if (selectedSourceId == null && online.isNotEmpty()) {
            selectedSourceId = online.first().id
        }
        sourcesLoaded = true
    }

    LaunchedEffect(sourcesLoaded, selectedSourceId, useLibrary) {
        if (!sourcesLoaded) return@LaunchedEffect
        loading = true
        notice = null
        val source = sources.firstOrNull { it.id == selectedSourceId }
        items = if (!useLibrary && source != null) {
            runCatching {
                withContext(Dispatchers.IO) {
                    val page = source.getPopularManga(1)
                    graph.networkToLocalManga(page.mangas.map { it.toDomainManga(source.id) })
                }
            }.getOrElse {
                notice = "图源热门加载失败，已显示书架收藏"
                runCatching { graph.getFavorites.await() }.getOrDefault(emptyList())
            }
        } else {
            runCatching { graph.getFavorites.await() }.getOrDefault(emptyList())
        }
        loading = false
    }

    val selectedSource = sources.firstOrNull { it.id == selectedSourceId }
    val capsuleLabel = when {
        useLibrary -> "书架"
        selectedSource != null -> selectedSource.name
        else -> "漫画源"
    }
    val fromSource = !useLibrary && selectedSource != null && notice == null
    val openManga: (Manga) -> Unit = { manga ->
        navigator.push(MangaRoute(manga.id, fromSource))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(HomeBackground, Color(0xFF16121F), HomeBackground),
                ),
            ),
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                HeroCarousel(
                    items = items.take(8),
                    loading = loading,
                    capsuleLabel = capsuleLabel,
                    sources = sources,
                    onSelectSource = { source ->
                        useLibrary = false
                        selectedSourceId = source.id
                    },
                    onSelectLibrary = { useLibrary = true },
                    onInstallExtensions = {
                        resultEventBus.sendResult<TabEvent>(TabEvent.Browse(toExtensions = true))
                    },
                    onSearch = { navigator.push(GlobalSearchRoute()) },
                    onOpenManga = openManga,
                )
            }
            if (notice != null) {
                item {
                    Text(
                        text = notice.orEmpty(),
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    )
                }
            }
            if (items.isNotEmpty()) {
                item {
                    HotRow(
                        title = "热门",
                        items = items.take(20),
                        onOpenManga = openManga,
                        onMore = {
                            resultEventBus.sendResult<TabEvent>(TabEvent.Browse(toExtensions = false))
                        },
                    )
                }
                if (items.size > 8) {
                    item {
                        HotRow(
                            title = "为你推荐",
                            items = items.drop(8).take(20),
                            onOpenManga = openManga,
                            onMore = {
                                resultEventBus.sendResult<TabEvent>(
                                    TabEvent.Browse(toExtensions = false),
                                )
                            },
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(120.dp)) }
        }

        if (loading && items.isEmpty()) {
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

@Composable
private fun HeroCarousel(
    items: List<Manga>,
    loading: Boolean,
    capsuleLabel: String,
    sources: List<Source>,
    onSelectSource: (Source) -> Unit,
    onSelectLibrary: () -> Unit,
    onInstallExtensions: () -> Unit,
    onSearch: () -> Unit,
    onOpenManga: (Manga) -> Unit,
) {
    val backdrop = rememberCouiBackdrop()
    val pagerState = rememberPagerState(pageCount = { items.size.coerceAtLeast(1) })

    LaunchedEffect(items.size, pagerState.currentPage) {
        if (items.size > 1) {
            delay(5_000)
            pagerState.animateScrollToPage((pagerState.currentPage + 1) % items.size)
        }
    }

    val heroHeight = (LocalConfiguration.current.screenHeightDp * 0.72f)
        .coerceIn(560f, 760f).dp
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heroHeight),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .couiBackdrop(backdrop)
                .background(HomeBackground),
        ) {
            if (items.isEmpty()) {
                HeroPlaceholder(
                    loading = loading,
                    onInstallExtensions = onInstallExtensions,
                    onSelectLibrary = onSelectLibrary,
                )
            } else {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    HeroPage(
                        manga = items[page],
                        onClick = { onOpenManga(items[page]) },
                    )
                }
            }
        }

        HeroTopBar(
            backdrop = backdrop,
            capsuleLabel = capsuleLabel,
            sources = sources,
            onSelectSource = onSelectSource,
            onSelectLibrary = onSelectLibrary,
            onInstallExtensions = onInstallExtensions,
            onSearch = onSearch,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        if (items.size > 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 22.dp),
            ) {
                items.indices.forEach { index ->
                    val selected = index == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .width(if (selected) 18.dp else 7.dp)
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) Color.White else Color.White.copy(alpha = 0.4f),
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroPage(
    manga: Manga,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onClick),
    ) {
        AsyncImage(
            model = manga.banner ?: manga.asMangaCover(),
            contentDescription = manga.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.35f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.25f),
                            HomeBackground,
                        ),
                        startY = 0f,
                        endY = Float.POSITIVE_INFINITY,
                    ),
                ),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .padding(bottom = 52.dp),
        ) {
            Text(
                text = manga.title,
                color = Color.White,
                fontSize = 32.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val meta = buildList {
                manga.rating?.score?.takeIf { it > 0 }?.let { score ->
                    add(String.format(Locale.US, "%.1f", score / 10.0))
                }
                statusLabel(manga.status)?.let(::add)
                manga.author?.takeIf { it.isNotBlank() }?.let(::add)
            }
            if (meta.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = meta.joinToString("  ·  "),
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            manga.description?.takeIf { it.isNotBlank() }?.let { description ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = description,
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun HeroPlaceholder(
    loading: Boolean,
    onInstallExtensions: () -> Unit,
    onSelectLibrary: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF2A2138), HomeBackground),
                ),
            ),
    ) {
        if (!loading) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 32.dp),
            ) {
                Text(
                    text = "漫画",
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "还没有可用的漫画源。安装扩展图源（例如 MangaDex）后，热门漫画会显示在这里；也可以自行导入扩展 APK。",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(onClick = onInstallExtensions) {
                    Text(text = "去安装扩展")
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(onClick = onSelectLibrary) {
                    Text(text = "查看书架", color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun HeroTopBar(
    backdrop: CouiBackdrop,
    capsuleLabel: String,
    sources: List<Source>,
    onSelectSource: (Source) -> Unit,
    onSelectLibrary: () -> Unit,
    onInstallExtensions: () -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
    ) {
        Box {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .glassSurface(backdrop)
                    .clip(CircleShape)
                    .clickable { menuExpanded = true }
                    .padding(horizontal = 16.dp, vertical = 11.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF5C5C)),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = capsuleLabel,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = CouiIcons.Outlined.Popup,
                    contentDescription = "切换图源",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
            ) {
                sources.forEach { source ->
                    DropdownMenuItem(
                        text = { Text(text = source.name) },
                        onClick = {
                            menuExpanded = false
                            onSelectSource(source)
                        },
                    )
                }
                DropdownMenuItem(
                    text = { Text(text = "书架收藏") },
                    onClick = {
                        menuExpanded = false
                        onSelectLibrary()
                    },
                )
                DropdownMenuItem(
                    text = { Text(text = "安装 / 导入扩展图源") },
                    onClick = {
                        menuExpanded = false
                        onInstallExtensions()
                    },
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        GlassIconButton(
            backdrop = backdrop,
            onClick = onSearch,
        ) {
            Icon(
                imageVector = CouiIcons.Outlined.Search,
                contentDescription = "搜索",
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        GlassIconButton(
            backdrop = backdrop,
            onClick = onInstallExtensions,
        ) {
            Icon(
                imageVector = CouiIcons.Outlined.More,
                contentDescription = "扩展图源",
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun GlassIconButton(
    backdrop: CouiBackdrop,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(44.dp)
            .glassSurface(backdrop)
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        content()
    }
}

/** Real COUI glass on API 34+, translucent fill below it. */
@Composable
private fun Modifier.glassSurface(backdrop: CouiBackdrop): Modifier {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        couiGlassPanel(backdrop = backdrop, dark = true)
    } else {
        background(GlassFill, CircleShape)
            .border(1.dp, GlassBorder, CircleShape)
    }
}

@Composable
private fun HotRow(
    title: String,
    items: List<Manga>,
    onOpenManga: (Manga) -> Unit,
    onMore: () -> Unit,
) {
    Column(modifier = Modifier.padding(top = 24.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "更多 >",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp,
                modifier = Modifier.clickable(onClick = onMore),
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
        ) {
            items(items, key = { it.id }) { manga ->
                Column(
                    modifier = Modifier
                        .width(128.dp)
                        .clickable { onOpenManga(manga) },
                ) {
                    AsyncImage(
                        model = manga.asMangaCover(),
                        contentDescription = manga.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.08f)),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = manga.title,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private fun statusLabel(status: MangaStatus): String? {
    return when (status) {
        MangaStatus.Ongoing -> "连载中"
        MangaStatus.Completed -> "已完结"
        MangaStatus.PublishingFinished -> "已完结"
        MangaStatus.OnHiatus -> "休刊中"
        MangaStatus.Cancelled -> "已取消"
        MangaStatus.Licensed -> "已授权"
        MangaStatus.Dropped -> "已弃坑"
        MangaStatus.Upcoming -> "即将推出"
        MangaStatus.Unknown -> null
    }
}
