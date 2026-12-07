package com.prokodev.trava.data.remote

import android.content.Context
import com.prokodev.trava.BuildConfig
import com.prokodev.trava.R
import okhttp3.Interceptor
import okhttp3.Response

class TmdbInterceptor(private val context: Context) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url.newBuilder()
            .addQueryParameter("api_key", BuildConfig.TMDB_API_KEY)
            .apply {
                if (request.url.queryParameter("language") == null) {
                    addQueryParameter("language", context.getString(R.string.catalog_language))
                }
            }
            .build()
        return chain.proceed(request.newBuilder().url(url).build())
    }
}
