package com.prokodev.trava.data

import com.prokodev.trava.data.remote.CastDto
import com.prokodev.trava.data.remote.DetailsDto
import com.prokodev.trava.data.remote.MediaDto
import com.prokodev.trava.data.remote.TmdbService
import com.prokodev.trava.domain.CastMember
import com.prokodev.trava.domain.FeedType
import com.prokodev.trava.domain.MediaDetails
import com.prokodev.trava.domain.MediaItem
import com.prokodev.trava.domain.MediaType
import com.prokodev.trava.domain.Page
import com.prokodev.trava.domain.Person
import java.time.LocalDate
import java.time.format.DateTimeParseException

class CatalogManager(private val service: TmdbService) {

    suspend fun feed(feed: FeedType, page: Int): Page {
        val dto = when (feed.mediaType) {
            MediaType.MOVIE -> service.movieList(feed.path, page, region = REGION.takeIf { feed.isRegional })
            MediaType.TV -> service.tvList(feed.path, page)
        }
        return Page(
            items = dto.results.mapNotNull { it.toMediaItem(feed.mediaType) }.distinctBy { it.key },
            page = page,
            totalPages = dto.totalPages.coerceAtMost(MAX_PAGES),
        )
    }

    suspend fun details(id: Long, type: MediaType): MediaDetails {
        val dto = when (type) {
            MediaType.MOVIE -> service.movieDetails(id)
            MediaType.TV -> service.tvDetails(id)
        }
        return dto.toDetails(type)
    }

    suspend fun person(id: Long): Person {
        val dto = service.person(id)
        return Person(
            id = dto.id,
            name = dto.name,
            birthday = dto.birthday.toLocalDate(),
            placeOfBirth = dto.placeOfBirth?.takeIf { it.isNotBlank() },
            profilePath = dto.profilePath,
            popularity = dto.popularity,
        )
    }

    private val FeedType.isRegional: Boolean
        get() = this == FeedType.NOW_PLAYING || this == FeedType.UPCOMING

    private companion object {
        const val REGION = "US"
        const val MAX_PAGES = 500
    }
}

internal fun MediaDto.toMediaItem(fallbackType: MediaType): MediaItem? {
    val type = when (mediaType) {
        null -> fallbackType
        "movie" -> MediaType.MOVIE
        "tv" -> MediaType.TV
        else -> return null
    }
    val isMovie = type == MediaType.MOVIE
    val original = if (isMovie) originalTitle else originalName
    val displayTitle = (if (isMovie) title else name)?.takeIf { it.isNotBlank() }
        ?: original?.takeIf { it.isNotBlank() } ?: return null
    return MediaItem(
        id = id,
        type = type,
        title = displayTitle,
        originalTitle = original,
        posterPath = posterPath,
        backdropPath = backdropPath,
        overview = overview.orEmpty(),
        releaseDate = (if (isMovie) releaseDate else firstAirDate)?.takeIf { it.isNotBlank() },
        rating = validRating(voteAverage, voteCount),
        voteCount = voteCount,
    )
}

internal fun DetailsDto.toDetails(type: MediaType): MediaDetails {
    val isMovie = type == MediaType.MOVIE
    val item = MediaItem(
        id = id,
        type = type,
        title = (if (isMovie) title else name)?.takeIf { it.isNotBlank() }
            ?: (if (isMovie) originalTitle else originalName).orEmpty(),
        originalTitle = if (isMovie) originalTitle else originalName,
        posterPath = posterPath,
        backdropPath = backdropPath,
        overview = overview.orEmpty(),
        releaseDate = (if (isMovie) releaseDate else firstAirDate)?.takeIf { it.isNotBlank() },
        rating = validRating(voteAverage, voteCount),
        voteCount = voteCount,
    )
    return MediaDetails(
        item = item,
        genres = genres.map { it.name }.filter { it.isNotBlank() },
        cast = credits?.cast.orEmpty().filter { it.name.isNotBlank() }.distinctBy { it.id }.map(CastDto::toCastMember),
        hasIncompleteSections = credits?.cast == null || recommendations?.results == null,
        recommendations = recommendations?.results.orEmpty()
            .mapNotNull { it.toMediaItem(fallbackType = type) }
            .distinctBy { it.key },
    )
}

private fun CastDto.toCastMember() = CastMember(
    id = id,
    name = name,
    character = character?.takeIf { it.isNotBlank() },
    profilePath = profilePath,
)

private fun String?.toLocalDate(): LocalDate? {
    if (isNullOrBlank()) return null
    return try {
        LocalDate.parse(this)
    } catch (_: DateTimeParseException) {
        null
    }
}

private fun validRating(average: Double?, count: Int?): Double? =
    average?.takeIf { it in 0.0..10.0 && count != 0 && (it != 0.0 || count != null) }
