package com.prokodev.trava.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prokodev.trava.core.UiError
import com.prokodev.trava.domain.*
import com.prokodev.trava.feature.details.DetailsContent
import com.prokodev.trava.feature.details.DetailsState
import com.prokodev.trava.feature.person.PersonContent
import com.prokodev.trava.feature.person.PersonState
import com.prokodev.trava.ui.navigation.PersonRoute
import com.prokodev.trava.ui.theme.Space
import com.prokodev.trava.ui.theme.TraVaTheme

private val movie = MediaItem(1, MediaType.MOVIE, "Человек-паук: Новый день",
    originalTitle = "Spider-Man: Brand New Day", overview = "Демонстрационный синопсис. ".repeat(15))
private val series = MediaItem(2, MediaType.TV, "Властелин колец: Кольца власти", voteCount = 0)
private val cast = CastMember(3, "Роберт Дауни мл.", "Персонаж с длинным именем", null)

@Preview(name = "Cards · 360", group = "Components", locale = "ru", widthDp = 360, showBackground = true)
@Preview(name = "Cards · 130% · dark", group = "Components", locale = "ru", widthDp = 412, fontScale = 1.3f,
    uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Poster year · 200%", group = "Components", locale = "ru", widthDp = 360, fontScale = 2f)
@Composable
private fun CardsPreview() {
    TraVaTheme {
        Surface {
            Column(Modifier.fillMaxWidth().padding(Space.margin), verticalArrangement = Arrangement.spacedBy(Space.item)) {
                FeaturedMediaCard(movie, {})
                Row(horizontalArrangement = Arrangement.spacedBy(Space.item)) {
                    PosterCard(series.copy(releaseDate = "2022-09-01"), {}, Modifier.width(catalogPosterWidth()))
                    CastCard(cast) {}
                }
                MediaListItem(movie, {})
                RatingBadge(0.0)
            }
        }
    }
}

@Preview(name = "Movie · 360", group = "Details", locale = "ru", widthDp = 360, heightDp = 780)
@Preview(name = "Movie · 600 · 130%", group = "Details", locale = "ru", widthDp = 600, heightDp = 800, fontScale = 1.3f)
@Preview(name = "Movie · landscape · dark", group = "Details", locale = "en", widthDp = 840, heightDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MovieDetailsPreview() {
    val details = MediaDetails(movie, listOf("Приключения", "Фантастика"), listOf(cast), listOf(series))
    TraVaTheme { DetailsContent(DetailsState(movie, details, isLoading = false), {}, {}, {}, { _, _, _ -> }) }
}

@Preview(name = "Series · missing section · 200%", group = "Details", locale = "ru",
    widthDp = 412, heightDp = 860, fontScale = 2f, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PartialDetailsPreview() {
    val details = MediaDetails(series, emptyList(), emptyList(), emptyList(), hasIncompleteSections = true)
    TraVaTheme { DetailsContent(DetailsState(series, details, isLoading = false), {}, {}, {}, { _, _, _ -> }) }
}

@Preview(name = "Actor · 412 · 100%", group = "People", locale = "ru", widthDp = 412, heightDp = 780)
@Preview(name = "Long name · 200% · light", group = "People", locale = "ru", widthDp = 360, heightDp = 780, fontScale = 2f)
@Preview(name = "Long name · 200% · dark", group = "People", locale = "ru", widthDp = 600, heightDp = 800, fontScale = 2f,
    uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PersonPreview() {
    val name = "Александр Константинович Александров-Константинов"
    val person = Person(4, name, birthday = null, placeOfBirth = null, profilePath = null, popularity = 16.403)
    TraVaTheme { PersonContent(PersonState(person, isLoading = false), PersonRoute(person.id, name), {}, {}) }
}

@Preview(name = "Loading", group = "Data states", widthDp = 360, heightDp = 180)
@Composable
private fun LoadingPreview() {
    TraVaTheme { Surface { LoadingState(Modifier.fillMaxSize()) } }
}

@Preview(name = "Network error · 200% · landscape", group = "Data states", locale = "ru",
    widthDp = 600, heightDp = 320, fontScale = 2f)
@Composable
private fun ErrorPreview() {
    TraVaTheme { Surface { ErrorState(UiError.NETWORK, {}, Modifier.fillMaxSize()) } }
}

