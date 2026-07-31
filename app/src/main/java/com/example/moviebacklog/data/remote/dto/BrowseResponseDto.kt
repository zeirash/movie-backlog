package com.example.moviebacklog.data.remote.dto

import com.example.moviebacklog.domain.model.MediaType
import com.example.moviebacklog.domain.model.SearchResult
import com.google.gson.annotations.SerializedName

data class BrowseResponseDto(
    @SerializedName("results") val results: List<BrowseItemDto>
)

data class BrowseItemDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("first_air_date") val firstAirDate: String?,
    @SerializedName("media_type") val mediaType: String? = null
) {
    fun toDomain(fallbackType: MediaType): SearchResult? {
        val type = when (mediaType) {
            "movie" -> MediaType.MOVIE
            "tv" -> MediaType.TV_SERIES
            null -> fallbackType
            else -> return null // "person" etc.
        }
        return SearchResult(
            id = id.toString(),
            type = type,
            title = title ?: name ?: return null,
            posterPath = posterPath,
            overview = "",
            year = (releaseDate ?: firstAirDate)?.take(4) ?: ""
        )
    }
}
