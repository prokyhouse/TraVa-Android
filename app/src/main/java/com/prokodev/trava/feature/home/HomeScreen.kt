package com.prokodev.trava.feature.home

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prokodev.trava.R
import com.prokodev.trava.core.UiError
import com.prokodev.trava.domain.FeedType
import com.prokodev.trava.domain.MediaItem
import com.prokodev.trava.domain.MediaType
import com.prokodev.trava.ui.components.*
import com.prokodev.trava.ui.theme.Space
import com.prokodev.trava.ui.theme.TraVaTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    onOpenMedia: (MediaItem) -> Unit,
    onOpenPopular: () -> Unit,
    onAbout: () -> Unit,
) {
    val language = stringResource(R.string.catalog_language)
    val viewModel: HomeViewModel = koinViewModel(key = language)
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeContent(state, viewModel::onIntent, onOpenMedia, onOpenPopular, onAbout)
}

@Composable
private fun HomeContent(
    state: HomeState,
    onIntent: (HomeIntent) -> Unit,
    onOpenMedia: (MediaItem) -> Unit,
    onOpenPopular: () -> Unit,
    onAbout: () -> Unit,
) {
    Scaffold(
        topBar = {
            TravaAppBar(
                title = stringResource(R.string.app_name),
                leading = { Image(painterResource(R.drawable.logo_circle), null, Modifier.size(32.dp)) },
                actions = {
                    IconButton(onClick = onAbout) {
                        Icon(Icons.Outlined.Info, stringResource(R.string.action_about))
                    }
                },
            )
        },
    ) { padding ->
        val margin = catalogMargin()
        LazyColumn(
            modifier = Modifier.padding(padding).consumeWindowInsets(padding).fillMaxSize(),
            contentPadding = PaddingValues(top = Space.small, bottom = Space.section),
            verticalArrangement = Arrangement.spacedBy(Space.section),
        ) {
            item(key = "nowPlaying") {
                HomeShelf(FeedType.NOW_PLAYING, state.nowPlaying, onIntent, onOpenMedia)
            }
            state.featured?.let { item ->
                item(key = "featured") {
                    Box(Modifier.fillMaxWidth().padding(horizontal = margin), contentAlignment = Alignment.CenterStart) {
                        FeaturedMediaCard(item, { onOpenMedia(item) }, Modifier.widthIn(max = 760.dp))
                    }
                }
            }
            item(key = "popular") {
                HomeShelf(FeedType.POPULAR_MOVIES, state.popular, onIntent, onOpenMedia, onOpenPopular)
            }
        }
    }
}

@Composable
private fun HomeShelf(
    feed: FeedType,
    section: HomeSection,
    onIntent: (HomeIntent) -> Unit,
    onOpenMedia: (MediaItem) -> Unit,
    onSeeAll: (() -> Unit)? = null,
) {
    Column {
        SectionHeader(stringResource(feed.title), onSeeAll = onSeeAll)
        when {
            section.loading -> LoadingState(Modifier.fillMaxWidth().height(96.dp))
            section.error != null -> InlineRetry(
                stringResource(section.error.message), { onIntent(HomeIntent.Retry(feed)) },
                Modifier.padding(horizontal = catalogMargin()),
            )
            section.items.isEmpty() -> Text(
                stringResource(R.string.design_catalog_empty),
                Modifier.padding(horizontal = catalogMargin(), vertical = Space.small),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            else -> MediaRow(section.items, onOpenMedia)
        }
    }
}

@Preview(name = "Home", locale = "ru", widthDp = 360, heightDp = 780)
@Preview(name = "Home · dark", locale = "en", widthDp = 412, heightDp = 850, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomePreview() {
    val featured = MediaItem(1, MediaType.MOVIE, "Человек-паук: Новый день", releaseDate = "2026-07-31")
    val movies = listOf(featured, MediaItem(2, MediaType.MOVIE, "Властелин колец: Братство кольца"))
    TraVaTheme {
        HomeContent(HomeState(HomeSection(movies, false), HomeSection(movies, false), featured), {}, {}, {}, {})
    }
}

@Preview(name = "Partial failure · large text", locale = "ru", widthDp = 360, heightDp = 720, fontScale = 2f)
@Composable
private fun HomePartialPreview() {
    TraVaTheme {
        HomeContent(
            HomeState(nowPlaying = HomeSection(loading = false, error = UiError.NETWORK),
                popular = HomeSection(loading = false)), {}, {}, {}, {},
        )
    }
}
