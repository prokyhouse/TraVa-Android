package com.prokodev.trava.data

object TmdbImages {
    private const val BASE = "https://image.tmdb.org/t/p/"

    fun poster(path: String?, size: String = "w342"): String? = path?.let { BASE + size + it }

    fun backdrop(path: String?, size: String = "w1280"): String? = path?.let { BASE + size + it }

    fun profile(path: String?, size: String = "w185"): String? = path?.let { BASE + size + it }
}
