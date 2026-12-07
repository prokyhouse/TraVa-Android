package com.prokodev.trava.feature.home

import com.prokodev.trava.core.UiError
import com.prokodev.trava.domain.FeedType
import com.prokodev.trava.domain.MediaItem

data class HomeSection(
    val items: List<MediaItem> = emptyList(),
    val loading: Boolean = true,
    val error: UiError? = null,
)

data class HomeState(
    val nowPlaying: HomeSection = HomeSection(),
    val popular: HomeSection = HomeSection(),
    val featured: MediaItem? = null,
)

sealed interface HomeIntent {
    data class Retry(val feed: FeedType) : HomeIntent
}
