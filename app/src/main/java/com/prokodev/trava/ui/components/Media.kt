package com.prokodev.trava.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.prokodev.trava.R
import com.prokodev.trava.data.TmdbImages
import com.prokodev.trava.domain.CastMember
import com.prokodev.trava.domain.MediaItem
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.os.ConfigurationCompat
import java.text.NumberFormat
import com.prokodev.trava.ui.theme.Space

@Composable
internal fun catalogMargin(): Dp {
    val window = LocalWindowInfo.current.containerSize
    return if (with(LocalDensity.current) { window.width.toDp() } >= 600.dp) Space.section else Space.margin
}

@Composable
internal fun catalogPosterWidth(): Dp = if (LocalDensity.current.fontScale >= 1.5f) 168.dp else 142.dp

@Composable
fun TmdbImage(
    url: String?, contentDescription: String?, modifier: Modifier = Modifier,
    placeholder: Painter? = null, contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center,
) {
    Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh), contentAlignment = Alignment.Center) {
        if (placeholder != null) {
            Icon(placeholder, null, modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (url != null) {
            AsyncImage(
                model = url, contentDescription = contentDescription, alignment = alignment,
                contentScale = contentScale, modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
internal fun PosterImage(item: MediaItem, modifier: Modifier = Modifier) {
    TmdbImage(
        url = TmdbImages.poster(item.posterPath), contentDescription = null,
        placeholder = painterResource(R.drawable.ic_movie),
        modifier = modifier.aspectRatio(2f / 3f).clip(MaterialTheme.shapes.medium),
    )
}

@Composable
fun PosterCard(
    item: MediaItem, onClick: () -> Unit, modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick, modifier = modifier, shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow, contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column {
            PosterImage(item, Modifier.fillMaxWidth())
            Column(
                Modifier.fillMaxWidth().padding(horizontal = Space.item, vertical = Space.small),
                verticalArrangement = Arrangement.spacedBy(Space.tight),
            ) {
                Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                item.year?.let { MetadataGroup(it) }
            }
        }
    }
}

@Composable
internal fun MediaListItem(item: MediaItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick, modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow, contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(Modifier.padding(Space.small), horizontalArrangement = Arrangement.spacedBy(Space.item)) {
            PosterImage(item, Modifier.width(80.dp))
            Column(Modifier.weight(1f).padding(vertical = Space.tight), verticalArrangement = Arrangement.spacedBy(Space.tight)) {
                Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                item.year?.let { MetadataGroup(it) }
                if (item.overview.isNotBlank()) {
                    Text(
                        item.overview, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
internal fun FeaturedMediaCard(item: MediaItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick, modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column {
            if (item.backdropPath != null) {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    TmdbImage(
                        TmdbImages.backdrop(item.backdropPath), null,
                        Modifier.fillMaxWidth().height((maxWidth * 0.48f).coerceAtMost(248.dp)),
                    )
                }
            }
            Column(Modifier.padding(Space.margin), verticalArrangement = Arrangement.spacedBy(Space.tight)) {
                Text(
                    stringResource(R.string.home_featured), color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.labelLarge, modifier = Modifier.semantics { heading() },
                )
                Text(item.title, style = MaterialTheme.typography.headlineSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                item.year?.let { MetadataGroup(it) }
                if (item.overview.isNotBlank()) {
                    Text(item.overview, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
internal fun CastCard(member: CastMember, onClick: () -> Unit) {
    Column(
        Modifier.width(catalogPosterWidth() - Space.section).clickable(role = Role.Button, onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(Space.tight),
    ) {
        TmdbImage(
            TmdbImages.profile(member.profilePath), null,
            Modifier.fillMaxWidth().aspectRatio(2f / 3f).clip(MaterialTheme.shapes.medium),
            placeholder = rememberVectorPainter(Icons.Filled.Person), alignment = Alignment.TopCenter,
        )
        Text(member.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        member.character?.takeIf { it.isNotBlank() }?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
internal fun MetadataGroup(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
fun RatingBadge(rating: Double, modifier: Modifier = Modifier) {
    val locale = ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: java.util.Locale.getDefault()
    val formatted = NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = 1
        maximumFractionDigits = 1
    }.format(rating)
    Surface(modifier = modifier, shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer) {
        Text(stringResource(R.string.design_rating, formatted),
            Modifier.padding(horizontal = Space.small, vertical = Space.tight), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, startPadding: Dp = catalogMargin(), onSeeAll: (() -> Unit)? = null) {
    Row(
        modifier.fillMaxWidth().padding(start = startPadding, end = catalogMargin()).heightIn(min = Space.touch),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.small),
    ) {
        Text(title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        if (onSeeAll != null) {
            TextButton(onClick = onSeeAll) {
                Text(stringResource(R.string.action_see_all))
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun MediaRow(items: List<MediaItem>, onItemClick: (MediaItem) -> Unit, modifier: Modifier = Modifier, cardWidth: Dp = catalogPosterWidth()) {
    LazyRow(contentPadding = PaddingValues(horizontal = catalogMargin()),
        horizontalArrangement = Arrangement.spacedBy(Space.item), modifier = modifier) {
        items(items, key = { it.key }) { item ->
            PosterCard(item, { onItemClick(item) }, Modifier.width(cardWidth))
        }
    }
}

@Composable
internal fun ExpandableText(text: String, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable(text) { mutableStateOf(false) }
    var overflows by remember(text) { mutableStateOf(false) }
    Column(modifier) {
        Text(text, style = MaterialTheme.typography.bodyLarge,
            maxLines = if (expanded) Int.MAX_VALUE else 4, overflow = TextOverflow.Ellipsis,
            onTextLayout = { if (!expanded) overflows = it.hasVisualOverflow })
        if (expanded || overflows) {
            TextButton(onClick = { expanded = !expanded }) {
                Text(stringResource(if (expanded) R.string.show_less else R.string.show_more))
            }
        }
    }
}

@Composable
internal fun TravaAppBar(
    title: String, onBack: (() -> Unit)? = null, leading: (@Composable () -> Unit)? = null,
    titleMaxLines: Int = Int.MAX_VALUE, actions: @Composable RowScope.() -> Unit = {},
) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, contentColor = MaterialTheme.colorScheme.onSurface) {
        Row(
            Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .heightIn(min = 56.dp).padding(start = if (onBack != null) Space.tight else catalogMargin(), end = Space.small),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.small),
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back)) }
            }
            leading?.invoke()
            Text(title, Modifier.weight(1f).padding(vertical = Space.small).semantics { heading() },
                style = MaterialTheme.typography.headlineSmall, maxLines = titleMaxLines, overflow = TextOverflow.Ellipsis)
            actions()
        }
    }
}
