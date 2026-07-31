package com.example.moviebacklog.data.remote.dto

import com.example.moviebacklog.domain.model.Episode
import com.google.gson.annotations.SerializedName

data class SeasonDetailDto(
    @SerializedName("season_number") val seasonNumber: Int,
    @SerializedName("name") val name: String?,
    @SerializedName("episodes") val episodes: List<EpisodeDto>?
)

data class EpisodeDto(
    @SerializedName("episode_number") val episodeNumber: Int,
    @SerializedName("name") val name: String?,
    @SerializedName("overview") val overview: String?,
    @SerializedName("air_date") val airDate: String?,
    @SerializedName("still_path") val stillPath: String?,
    @SerializedName("runtime") val runtime: Int?
) {
    fun toDomain(showId: String, seasonNumber: Int) = Episode(
        showId = showId,
        seasonNumber = seasonNumber,
        episodeNumber = episodeNumber,
        name = name ?: "Episode $episodeNumber",
        overview = overview ?: "",
        stillPath = stillPath,
        airDate = airDate,
        runtime = runtime
    )
}
