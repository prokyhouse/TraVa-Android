package com.prokodev.trava.feature.details

import com.prokodev.trava.core.UiError
import com.prokodev.trava.domain.MediaDetails
import com.prokodev.trava.domain.MediaItem

data class DetailsState(
    val preview: MediaItem,
    val details: MediaDetails? = null,
    val isLoading: Boolean = true,
    val error: UiError? = null,
) {
    val item: MediaItem get() = details?.item ?: preview
}

sealed interface DetailsIntent {
    data object Retry : DetailsIntent
}
