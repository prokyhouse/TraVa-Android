package com.prokodev.trava.feature.feed

import androidx.lifecycle.viewModelScope
import com.prokodev.trava.core.mvi.MviViewModel
import com.prokodev.trava.core.resultOf
import com.prokodev.trava.core.toUiError
import com.prokodev.trava.data.CatalogManager
import com.prokodev.trava.domain.FeedType
import kotlinx.coroutines.launch

class FeedViewModel(private val feed: FeedType, private val catalog: CatalogManager) :
    MviViewModel<FeedState, FeedIntent>(FeedState()) {

    init {
        load(1)
    }

    override fun onIntent(intent: FeedIntent) {
        val state = currentState
        if (state.isLoading || state.isLoadingMore || !state.canLoadMore) return
        when (intent) {
            FeedIntent.LoadMore -> if (state.error == null && !state.loadMoreFailed) load(state.page + 1)
            FeedIntent.Retry -> if (state.error != null || state.loadMoreFailed) load(state.page + 1)
        }
    }

    private fun load(page: Int) {
        reduce { copy(isLoading = page == 1, isLoadingMore = page > 1, error = null, loadMoreFailed = false) }
        viewModelScope.launch {
            resultOf { catalog.feed(feed, page) }
                .onSuccess { result ->
                    reduce {
                        copy(
                            items = (items + result.items).distinctBy { it.key },
                            page = page,
                            totalPages = result.totalPages,
                            isLoading = false,
                            isLoadingMore = false,
                        )
                    }
                }
                .onFailure { throwable ->
                    reduce {
                        copy(isLoading = false, isLoadingMore = false, loadMoreFailed = page > 1,
                            error = if (page == 1) throwable.toUiError() else null)
                    }
                }
        }
    }
}
