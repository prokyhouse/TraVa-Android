package com.prokodev.trava.di

import com.prokodev.trava.data.CatalogManager
import com.prokodev.trava.data.remote.TmdbService
import com.prokodev.trava.data.remote.TmdbInterceptor
import com.prokodev.trava.domain.FeedType
import com.prokodev.trava.domain.MediaItem
import com.prokodev.trava.feature.details.DetailsViewModel
import com.prokodev.trava.feature.feed.FeedViewModel
import com.prokodev.trava.feature.home.HomeViewModel
import com.prokodev.trava.feature.person.PersonViewModel
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

val appModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
            explicitNulls = false
            coerceInputValues = true
        }
    }

    single {
        OkHttpClient.Builder()
            .addInterceptor(TmdbInterceptor(androidContext()))
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    single<TmdbService> {
        Retrofit.Builder()
            .baseUrl(TmdbService.BASE_URL)
            .client(get())
            .addConverterFactory(get<Json>().asConverterFactory("application/json".toMediaType()))
            .build()
            .create(TmdbService::class.java)
    }

    single { CatalogManager(get()) }

    viewModelOf(::HomeViewModel)
    viewModel { (feed: FeedType) -> FeedViewModel(feed, get()) }
    viewModel { (preview: MediaItem) -> DetailsViewModel(preview, get()) }
    viewModel { (personId: Long) -> PersonViewModel(personId, get()) }
}
