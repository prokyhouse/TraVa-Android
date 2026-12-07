package com.prokodev.trava.ui.navigation

import com.prokodev.trava.domain.MediaItem
import com.prokodev.trava.domain.MediaType
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute

@Serializable data object PopularRoute

@Serializable data object UpcomingRoute

@Serializable data object TopRoute

@Serializable data object SeriesRoute

@Serializable data object AboutRoute

@Serializable
data class DetailsRoute(
    val id: Long,
    val type: MediaType,
    val title: String,
    val posterPath: String? = null,
    val backdropPath: String? = null,
    val originalTitle: String? = null,
    val releaseDate: String? = null,
    val overview: String = "",
) {
    fun toPreview() = MediaItem(
        id = id, type = type, title = title, posterPath = posterPath, backdropPath = backdropPath,
        originalTitle = originalTitle, releaseDate = releaseDate, overview = overview,
    )

    companion object {
        fun from(item: MediaItem) = DetailsRoute(
            item.id, item.type, item.title, item.posterPath, item.backdropPath, item.originalTitle, item.releaseDate,
            if (item.overview.length <= 600) item.overview else item.overview.take(600).trimEnd() + "…",
        )
    }
}

@Serializable
data class PersonRoute(
    val id: Long,
    val name: String,
    val profilePath: String? = null,
)
