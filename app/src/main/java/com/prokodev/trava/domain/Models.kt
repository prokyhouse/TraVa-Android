package com.prokodev.trava.domain

import androidx.annotation.Keep
import androidx.annotation.StringRes
import com.prokodev.trava.R
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Keep
@Serializable
enum class MediaType { MOVIE, TV }

@Serializable
data class MediaItem(
    val id: Long,
    val type: MediaType,
    val title: String,
    val originalTitle: String? = null,
    val posterPath: String? = null,
    val backdropPath: String? = null,
    val overview: String = "",
    val releaseDate: String? = null,
    val rating: Double? = null,
    val voteCount: Int? = null,
) {
    val key: String get() = "${type.name}:$id"

    val year: String? get() = releaseDate?.take(4)?.takeIf { it.length == 4 && it.all(Char::isDigit) }
}

data class MediaDetails(
    val item: MediaItem,
    val genres: List<String>,
    val cast: List<CastMember>,
    val recommendations: List<MediaItem>,
    val hasIncompleteSections: Boolean = false,
) {
    val voteCount: Int? get() = item.voteCount
}

data class CastMember(
    val id: Long,
    val name: String,
    val character: String?,
    val profilePath: String?,
)

data class Person(
    val id: Long,
    val name: String,
    val birthday: LocalDate?,
    val placeOfBirth: String?,
    val profilePath: String?,
    val popularity: Double?,
)

data class Page(
    val items: List<MediaItem>,
    val page: Int,
    val totalPages: Int,
)

enum class FeedType(
    val mediaType: MediaType,
    val path: String,
    @StringRes val title: Int,
    @StringRes val shortTitle: Int,
) {
    POPULAR_MOVIES(MediaType.MOVIE, "popular", R.string.feed_popular_movies, R.string.tab_popular),
    NOW_PLAYING(MediaType.MOVIE, "now_playing", R.string.feed_now_playing, R.string.tab_now_playing),
    UPCOMING(MediaType.MOVIE, "upcoming", R.string.feed_upcoming, R.string.tab_upcoming),
    TOP_MOVIES(MediaType.MOVIE, "top_rated", R.string.feed_top_movies, R.string.tab_top_rated),
    POPULAR_TV(MediaType.TV, "popular", R.string.feed_popular_tv, R.string.tab_popular),
}
