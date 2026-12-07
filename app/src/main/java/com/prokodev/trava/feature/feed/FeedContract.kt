package com.prokodev.trava.feature.feed

import com.prokodev.trava.core.UiError
import com.prokodev.trava.domain.MediaItem

data class FeedState(
    val items: List<MediaItem> = emptyList(),
    val page: Int = 0,
    val totalPages: Int = 1,
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val error: UiError? = null,
    val loadMoreFailed: Boolean = false,
) {
    val canLoadMore: Boolean get() = page < totalPages
}

sealed interface FeedIntent {
    data object Retry : FeedIntent
    data object LoadMore : FeedIntent
}
