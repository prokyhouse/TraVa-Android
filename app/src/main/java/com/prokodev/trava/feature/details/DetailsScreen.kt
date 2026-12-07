package com.prokodev.trava.feature.details

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prokodev.trava.R
import com.prokodev.trava.data.TmdbImages
import com.prokodev.trava.domain.MediaDetails
import com.prokodev.trava.domain.MediaItem
import com.prokodev.trava.domain.MediaType
import com.prokodev.trava.ui.components.*
import com.prokodev.trava.ui.mediaTypeLabel
import com.prokodev.trava.ui.navigation.DetailsRoute
import com.prokodev.trava.ui.theme.Space
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun DetailsScreen(
    route: DetailsRoute,
    onBack: () -> Unit,
    onOpenMedia: (MediaItem) -> Unit,
    onOpenPerson: (id: Long, name: String, profilePath: String?) -> Unit,
) {
    val viewModel: DetailsViewModel = koinViewModel(key = stringResource(R.string.catalog_language)) { parametersOf(route.toPreview()) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    DetailsContent(state, viewModel::onIntent, onBack, onOpenMedia, onOpenPerson)
}

@Composable
internal fun DetailsContent(
    state: DetailsState,
    onIntent: (DetailsIntent) -> Unit,
    onBack: () -> Unit,
    onOpenMedia: (MediaItem) -> Unit,
    onOpenPerson: (Long, String, String?) -> Unit,
) {
    val list = rememberLazyListState()
    val titleScrolledAway by remember(list) { derivedStateOf { list.firstVisibleItemIndex > 0 } }
    val item = state.item
    val details = state.details
    val margin = catalogMargin()
    Scaffold(
        topBar = { TravaAppBar(if (titleScrolledAway) item.title else mediaTypeLabel(item.type), onBack, titleMaxLines = 1) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                state = list, modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = Space.large),
                verticalArrangement = Arrangement.spacedBy(Space.section),
            ) {
                item(key = "header") { DetailHeader(item, details) }
                if (state.error != null) {
                    item(key = "error") { ErrorState(state.error, { onIntent(DetailsIntent.Retry) }, Modifier.fillMaxWidth()) }
                } else if (state.isLoading) {
                    item(key = "loading") { LoadingState(Modifier.fillMaxWidth()) }
                }
                if (details != null || item.overview.isNotBlank()) {
                    item(key = "overview") {
                        Column {
                            SectionHeader(stringResource(
                                if (item.type == MediaType.MOVIE) R.string.details_overview_movie else R.string.details_overview_tv,
                            ))
                            if (item.overview.isBlank()) MetadataGroup(stringResource(R.string.details_no_overview), Modifier.padding(horizontal = margin))
                            else ExpandableText(item.overview, Modifier.padding(horizontal = margin))
                        }
                    }
                }
                if (details?.hasIncompleteSections == true && !state.isLoading && state.error == null) {
                    item(key = "partial-error") {
                        InlineRetry(stringResource(R.string.design_section_error), { onIntent(DetailsIntent.Retry) })
                    }
                }
                if (details != null && details.cast.isNotEmpty()) {
                    item(key = "cast") {
                        Column {
                            SectionHeader(stringResource(R.string.details_cast))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(Space.item),
                                contentPadding = PaddingValues(horizontal = margin),
                            ) {
                                items(details.cast, key = { it.id }) { member ->
                                    CastCard(member) { onOpenPerson(member.id, member.name, member.profilePath) }
                                }
                            }
                        }
                    }
                }
                if (details != null && details.recommendations.isNotEmpty()) {
                    item(key = "recommendations") {
                        Column {
                            SectionHeader(stringResource(R.string.details_recommendations))
                            MediaRow(details.recommendations, onOpenMedia)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailHeader(item: MediaItem, details: MediaDetails?) {
    val margin = catalogMargin()
    val window = LocalWindowInfo.current.containerSize
    val imageCap = with(LocalDensity.current) { (window.height.toDp() * 0.36f).coerceAtMost(300.dp) }
    Column(Modifier.fillMaxWidth().padding(horizontal = margin), verticalArrangement = Arrangement.spacedBy(Space.small)) {
        if (item.backdropPath != null) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                TmdbImage(
                    TmdbImages.backdrop(item.backdropPath), null,
                    Modifier.fillMaxWidth().height((maxWidth * 9f / 16f).coerceAtMost(imageCap)).clip(MaterialTheme.shapes.large),
                )
            }
        } else if (item.posterPath != null) {
            PosterImage(item, Modifier.width((imageCap * 2f / 3f).coerceAtMost(128.dp)))
        }
        Text(item.title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
        item.originalTitle?.takeIf { it.isNotBlank() && !it.equals(item.title, ignoreCase = true) }?.let { MetadataGroup(it) }
        val metadata = listOfNotNull(item.year) + details?.genres.orEmpty()
        if (metadata.isNotEmpty()) MetadataGroup(metadata.joinToString(" · "))
        when {
            details?.voteCount == 0 -> MetadataGroup(stringResource(R.string.design_no_votes))
            item.rating != null -> RatingBadge(item.rating)
            details != null -> MetadataGroup(stringResource(R.string.design_score_unavailable))
        }
    }
}

