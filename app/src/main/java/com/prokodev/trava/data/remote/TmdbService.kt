package com.prokodev.trava.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbService {

    @GET("movie/{list}")
    suspend fun movieList(
        @Path("list") list: String,
        @Query("page") page: Int,
        @Query("region") region: String? = null,
    ): MediaPageDto

    @GET("tv/{list}")
    suspend fun tvList(
        @Path("list") list: String,
        @Query("page") page: Int,
    ): MediaPageDto

    @GET("movie/{id}")
    suspend fun movieDetails(
        @Path("id") id: Long,
        @Query("append_to_response") append: String = "credits,recommendations",
    ): DetailsDto

    @GET("tv/{id}")
    suspend fun tvDetails(
        @Path("id") id: Long,
        @Query("append_to_response") append: String = "credits,recommendations",
    ): DetailsDto

    @GET("person/{id}")
    suspend fun person(@Path("id") id: Long): PersonDto

    companion object {
        const val BASE_URL = "https://api.themoviedb.org/3/"
    }
}

@Serializable
data class MediaPageDto(
    val page: Int = 1,
    val results: List<MediaDto>,
    @SerialName("total_pages") val totalPages: Int = 1,
)

@Serializable
data class MediaDto(
    val id: Long,
    val title: String? = null,
    val name: String? = null,
    @SerialName("original_title") val originalTitle: String? = null,
    @SerialName("original_name") val originalName: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    val overview: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("first_air_date") val firstAirDate: String? = null,
    @SerialName("vote_average") val voteAverage: Double? = null,
    @SerialName("vote_count") val voteCount: Int? = null,
    @SerialName("media_type") val mediaType: String? = null,
)

@Serializable
data class DetailsDto(
    val id: Long,
    val title: String? = null,
    val name: String? = null,
    @SerialName("original_title") val originalTitle: String? = null,
    @SerialName("original_name") val originalName: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    val overview: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("first_air_date") val firstAirDate: String? = null,
    @SerialName("vote_average") val voteAverage: Double? = null,
    @SerialName("vote_count") val voteCount: Int? = null,
    val genres: List<GenreDto> = emptyList(),
    val credits: CreditsDto? = null,
    val recommendations: RecommendationsDto? = null,
)

@Serializable
data class GenreDto(val id: Int, val name: String)

@Serializable
data class CreditsDto(val cast: List<CastDto>? = null)

@Serializable
data class RecommendationsDto(val results: List<MediaDto>? = null)

@Serializable
data class CastDto(
    val id: Long,
    val name: String,
    val character: String? = null,
    @SerialName("profile_path") val profilePath: String? = null,
)

@Serializable
data class PersonDto(
    val id: Long,
    val name: String,
    val birthday: String? = null,
    @SerialName("place_of_birth") val placeOfBirth: String? = null,
    @SerialName("profile_path") val profilePath: String? = null,
    val popularity: Double? = null,
)
