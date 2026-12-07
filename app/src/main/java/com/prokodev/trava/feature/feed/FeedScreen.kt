package com.prokodev.trava.feature.feed

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prokodev.trava.R
import com.prokodev.trava.domain.FeedType
import com.prokodev.trava.domain.MediaItem
import com.prokodev.trava.domain.MediaType
import com.prokodev.trava.ui.components.*
import com.prokodev.trava.ui.theme.Space
import com.prokodev.trava.ui.theme.TraVaTheme
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun FeedScreen(feed: FeedType, onOpenMedia: (MediaItem) -> Unit) {
    val language = stringResource(R.string.catalog_language)
    val viewModel: FeedViewModel = koinViewModel(key = "${feed.name}:$language") { parametersOf(feed) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    FeedContent(feed, state, viewModel::onIntent, onOpenMedia)
}

@Composable
private fun FeedContent(
    feed: FeedType,
    state: FeedState,
    onIntent: (FeedIntent) -> Unit,
    onOpenMedia: (MediaItem) -> Unit,
) {
    Scaffold(topBar = { TravaAppBar(stringResource(feed.title)) }) { padding ->
        val modifier = Modifier.padding(padding).consumeWindowInsets(padding).fillMaxSize()
        when {
            state.isLoading || (state.items.isEmpty() && state.isLoadingMore) -> LoadingState(modifier)
            state.error != null -> ErrorState(state.error, { onIntent(FeedIntent.Retry) }, modifier)
            state.items.isEmpty() -> MessageState(
                painterResource(if (feed.mediaType == MediaType.TV) R.drawable.ic_tv else R.drawable.ic_movie),
                stringResource(if (state.loadMoreFailed) R.string.error_load_more else R.string.design_catalog_empty), modifier,
            ) {
                if (state.canLoadMore) {
                    TextButton(onClick = { onIntent(if (state.loadMoreFailed) FeedIntent.Retry else FeedIntent.LoadMore) }) {
                        Text(stringResource(if (state.loadMoreFailed) R.string.action_retry else R.string.next_page))
                    }
                }
            }
            else -> FeedItems(feed, state, onIntent, onOpenMedia, modifier)
        }
    }
}

@Composable
private fun FeedItems(
    feed: FeedType,
    state: FeedState,
    onIntent: (FeedIntent) -> Unit,
    onOpenMedia: (MediaItem) -> Unit,
    modifier: Modifier,
) {
    val gridState = rememberLazyGridState()
    val nearEnd by remember(gridState) {
        derivedStateOf {
            val info = gridState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            last >= 0 && last >= info.totalItemsCount - 4
        }
    }
    LaunchedEffect(nearEnd, state.page) {
        if (nearEnd && state.canLoadMore && !state.loadMoreFailed) onIntent(FeedIntent.LoadMore)
    }

    val showPosters = (feed == FeedType.TOP_MOVIES || feed == FeedType.UPCOMING) && LocalDensity.current.fontScale < 1.6f
    LazyVerticalGrid(
        columns = GridCells.Adaptive(if (showPosters) 148.dp else 360.dp),
        state = gridState,
        contentPadding = PaddingValues(horizontal = catalogMargin(), vertical = Space.margin),
        horizontalArrangement = Arrangement.spacedBy(Space.item),
        verticalArrangement = Arrangement.spacedBy(Space.margin),
        modifier = modifier,
    ) {
        items(state.items, key = { it.key }) { item ->
            if (showPosters) PosterCard(item, { onOpenMedia(item) })
            else MediaListItem(item, { onOpenMedia(item) })
        }
        if (state.isLoadingMore || state.loadMoreFailed) {
            item(key = "pagination", span = { GridItemSpan(maxLineSpan) }) {
                LoadMoreFooter(state.loadMoreFailed, { onIntent(FeedIntent.Retry) })
            }
        }
    }
}

@Preview(name = "Grid · light", locale = "ru", widthDp = 360, heightDp = 720)
@Preview(name = "Grid · wide dark", locale = "ru", widthDp = 840, heightDp = 500, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GridPreview() {
    val movies = listOf(
        MediaItem(1, MediaType.MOVIE, "Человек-паук: Новый день", releaseDate = "2026-07-31"),
        MediaItem(2, MediaType.MOVIE, "Властелин колец: Братство кольца"),
    )
    TraVaTheme { FeedContent(FeedType.TOP_MOVIES, FeedState(movies, isLoading = false), {}, {}) }
}

@Preview(name = "TV list · 130%", locale = "ru", widthDp = 600, heightDp = 700, fontScale = 1.3f)
@Composable
private fun SeriesPreview() {
    val series = MediaItem(1, MediaType.TV, "Властелин колец: Кольца власти", releaseDate = "2022-09-01")
    TraVaTheme { FeedContent(FeedType.POPULAR_TV, FeedState(listOf(series), isLoading = false), {}, {}) }
}
