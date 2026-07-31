package com.example.moviebacklog.data.remote.dto

import com.example.moviebacklog.domain.model.MediaDetail
import com.example.moviebacklog.domain.model.MediaType
import com.google.gson.annotations.SerializedName

data class MovieDetailDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("overview") val overview: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("genres") val genres: List<GenreDto>?,
    @SerializedName("runtime") val runtime: Int?,
    @SerializedName("vote_average") val voteAverage: Double?
) {
    fun toDomain() = MediaDetail(
        id = id.toString(),
        type = MediaType.MOVIE,
        title = title,
        posterPath = posterPath,
        backdropPath = backdropPath,
        overview = overview ?: "",
        year = releaseDate?.take(4) ?: "",
        genres = genres?.map { it.name } ?: emptyList(),
        voteAverage = voteAverage ?: 0.0,
        runtime = runtime,
        seasons = emptyList()
    )
}

data class GenreDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String
)
