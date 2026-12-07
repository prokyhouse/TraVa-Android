package com.prokodev.trava.feature.home

import androidx.lifecycle.viewModelScope
import com.prokodev.trava.core.mvi.MviViewModel
import com.prokodev.trava.core.resultOf
import com.prokodev.trava.core.toUiError
import com.prokodev.trava.data.CatalogManager
import com.prokodev.trava.domain.FeedType
import kotlinx.coroutines.launch

class HomeViewModel(private val catalog: CatalogManager) :
    MviViewModel<HomeState, HomeIntent>(HomeState()) {

    init {
        load(FeedType.NOW_PLAYING)
        load(FeedType.POPULAR_MOVIES)
    }

    override fun onIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.Retry -> {
                val section = if (intent.feed == FeedType.NOW_PLAYING) currentState.nowPlaying else currentState.popular
                if (!section.loading && section.error != null) load(intent.feed)
            }
        }
    }

    private fun load(feed: FeedType) {
        val isNowPlaying = feed == FeedType.NOW_PLAYING
        reduce {
            if (isNowPlaying) copy(nowPlaying = HomeSection()) else copy(popular = HomeSection())
        }
        viewModelScope.launch {
            val section = resultOf { catalog.feed(feed, page = 1).items }
                .fold(
                    onSuccess = { HomeSection(items = it.distinctBy { item -> item.key }, loading = false) },
                    onFailure = { HomeSection(loading = false, error = it.toUiError()) },
                )
            val recommendation = if (isNowPlaying) null else section.items.randomOrNull()
            reduce {
                if (isNowPlaying) copy(nowPlaying = section) else copy(popular = section, featured = recommendation)
            }
        }
    }
}
