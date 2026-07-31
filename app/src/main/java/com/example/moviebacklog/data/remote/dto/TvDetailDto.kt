package com.example.moviebacklog.data.remote.dto

import com.example.moviebacklog.domain.model.MediaDetail
import com.example.moviebacklog.domain.model.MediaType
import com.example.moviebacklog.domain.model.Season
import com.example.moviebacklog.domain.model.SeriesStatus
import com.google.gson.annotations.SerializedName

data class TvDetailDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("overview") val overview: String?,
    @SerializedName("first_air_date") val firstAirDate: String?,
    @SerializedName("genres") val genres: List<GenreDto>?,
    @SerializedName("vote_average") val voteAverage: Double?,
    @SerializedName("seasons") val seasons: List<SeasonDto>?,
    @SerializedName("status") val status: String?
) {
    fun toDomain() = MediaDetail(
        id = id.toString(),
        type = MediaType.TV_SERIES,
        title = name,
        posterPath = posterPath,
        backdropPath = backdropPath,
        overview = overview ?: "",
        year = firstAirDate?.take(4) ?: "",
        genres = genres?.map { it.name } ?: emptyList(),
        voteAverage = voteAverage ?: 0.0,
        runtime = null,
        seasons = seasons
            ?.filter { it.seasonNumber > 0 }
            ?.map { it.toDomain() }
            ?: emptyList(),
        seriesStatus = when (status) {
            "Returning Series", "In Production", "Planned" -> SeriesStatus.RETURNING
            "Ended" -> SeriesStatus.ENDED
            "Canceled" -> SeriesStatus.CANCELED
            else -> null
        }
    )
}

data class SeasonDto(
    @SerializedName("season_number") val seasonNumber: Int,
    @SerializedName("name") val name: String?,
    @SerializedName("episode_count") val episodeCount: Int?,
    @SerializedName("poster_path") val posterPath: String?
) {
    fun toDomain() = Season(
        seasonNumber = seasonNumber,
        name = name ?: "Season $seasonNumber",
        episodeCount = episodeCount ?: 0,
        posterPath = posterPath
    )
}
