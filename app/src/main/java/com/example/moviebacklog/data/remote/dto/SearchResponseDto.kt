package com.example.moviebacklog.data.remote.dto

import com.example.moviebacklog.domain.model.MediaType
import com.example.moviebacklog.domain.model.SearchResult
import com.google.gson.annotations.SerializedName

data class SearchResponseDto(
    @SerializedName("page") val page: Int,
    @SerializedName("results") val results: List<SearchResultDto>,
    @SerializedName("total_pages") val totalPages: Int,
    @SerializedName("total_results") val totalResults: Int
)

data class SearchResultDto(
    @SerializedName("id") val id: Int,
    @SerializedName("media_type") val mediaType: String,
    @SerializedName("title") val title: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("overview") val overview: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("first_air_date") val firstAirDate: String?
) {
    fun toDomain(): SearchResult? {
        val type = when (mediaType) {
            "movie" -> MediaType.MOVIE
            "tv" -> MediaType.TV_SERIES
            else -> return null
        }
        return SearchResult(
            id = id.toString(),
            type = type,
            title = title ?: name ?: return null,
            posterPath = posterPath,
            overview = overview ?: "",
            year = (releaseDate ?: firstAirDate)?.take(4) ?: ""
        )
    }
}
