package com.prokodev.trava.feature.person

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.DpSize
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prokodev.trava.R
import com.prokodev.trava.data.TmdbImages
import com.prokodev.trava.ui.components.*
import com.prokodev.trava.ui.navigation.PersonRoute
import com.prokodev.trava.ui.theme.Space
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import java.text.DateFormat
import java.text.NumberFormat
import java.time.ZoneOffset
import java.util.Date
import java.util.TimeZone
import androidx.core.os.ConfigurationCompat

@Composable
fun PersonScreen(route: PersonRoute, onBack: () -> Unit) {
    val viewModel: PersonViewModel = koinViewModel(key = stringResource(R.string.catalog_language)) { parametersOf(route.id) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    PersonContent(state, route, { viewModel.onIntent(PersonIntent.Retry) }, onBack)
}

@Composable
internal fun PersonContent(state: PersonState, route: PersonRoute, onRetry: () -> Unit, onBack: () -> Unit) {
    val config = LocalConfiguration.current
    val window = LocalWindowInfo.current.containerSize
    val windowSize = with(LocalDensity.current) { DpSize(window.width.toDp(), window.height.toDp()) }
    val locale = ConfigurationCompat.getLocales(config)[0] ?: java.util.Locale.getDefault()
    val person = state.person
    val unavailable = stringResource(R.string.design_unavailable)
    val margin = catalogMargin()
    Scaffold(
        topBar = { TravaAppBar(stringResource(R.string.design_person), onBack) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth(),
                contentPadding = PaddingValues(start = margin, end = margin, top = Space.small, bottom = Space.large),
                verticalArrangement = Arrangement.spacedBy(Space.section),
            ) {
                item(key = "header") {
                    val name = person?.name ?: route.name
                    val photo: @Composable () -> Unit = {
                        val width = if (windowSize.height < 450.dp) 80.dp else 112.dp
                        TmdbImage(
                            TmdbImages.profile(person?.profilePath ?: route.profilePath), null,
                            Modifier.width(width).aspectRatio(2f / 3f).clip(MaterialTheme.shapes.medium),
                            placeholder = rememberVectorPainter(Icons.Filled.Person), alignment = Alignment.TopCenter,
                        )
                    }
                    val title: @Composable () -> Unit = {
                        Text(name, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
                    }
                    if (config.fontScale >= 1.5 && windowSize.width < 600.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(Space.item)) { photo(); title() }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(Space.margin), verticalAlignment = Alignment.CenterVertically) {
                            photo()
                            title()
                        }
                    }
                }
                if (person != null) {
                    item(key = "birthday") {
                        val birthday = person.birthday?.let { day ->
                            val formatter = DateFormat.getDateInstance(DateFormat.LONG, locale)
                            formatter.timeZone = TimeZone.getTimeZone("UTC")
                            formatter.format(Date(day.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()))
                        }
                        PersonField(stringResource(R.string.person_born), birthday ?: unavailable)
                    }
                    item(key = "birthplace") {
                        PersonField(stringResource(R.string.person_place_of_birth), person.placeOfBirth ?: unavailable)
                    }
                    person.popularity?.let { popularity ->
                        item(key = "popularity") {
                            PersonField(stringResource(R.string.design_popularity),
                                NumberFormat.getNumberInstance(locale).format(popularity),
                                stringResource(R.string.design_popularity_note))
                        }
                    }
                }
                if (state.error != null) {
                    item(key = "error") { ErrorState(state.error, onRetry, Modifier.fillMaxWidth()) }
                } else if (state.isLoading) {
                    item(key = "loading") { LoadingState(Modifier.fillMaxWidth()) }
                }
            }
        }
    }
}

@Composable
private fun PersonField(label: String, value: String, note: String? = null) {
    Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(Space.tight)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
        if (note != null) MetadataGroup(note)
    }
}

