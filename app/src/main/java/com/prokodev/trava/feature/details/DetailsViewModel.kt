package com.prokodev.trava.feature.details

import androidx.lifecycle.viewModelScope
import com.prokodev.trava.core.mvi.MviViewModel
import com.prokodev.trava.core.resultOf
import com.prokodev.trava.core.toUiError
import com.prokodev.trava.data.CatalogManager
import com.prokodev.trava.domain.MediaItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class DetailsViewModel(
    preview: MediaItem,
    private val catalog: CatalogManager,
) : MviViewModel<DetailsState, DetailsIntent>(DetailsState(preview)) {

    private var request: Job? = null

    init {
        load()
    }

    override fun onIntent(intent: DetailsIntent) {
        when (intent) {
            DetailsIntent.Retry -> load()
        }
    }

    private fun load() {
        if (request?.isActive == true) return
        val preview = currentState.preview
        reduce { copy(isLoading = true, error = null) }
        request = viewModelScope.launch {
            resultOf { catalog.details(preview.id, preview.type) }
                .onSuccess { result ->
                    reduce {
                        val fetched = result.item
                        val item = fetched.copy(
                            title = fetched.title.ifBlank { preview.title },
                            posterPath = fetched.posterPath ?: preview.posterPath,
                            backdropPath = fetched.backdropPath ?: preview.backdropPath,
                            overview = fetched.overview.ifBlank { preview.overview },
                        )
                        copy(details = result.copy(item = item), isLoading = false, error = null)
                    }
                }
                .onFailure { error -> reduce { copy(isLoading = false, error = error.toUiError()) } }
        }
    }
}
