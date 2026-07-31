package com.example.moviebacklog.data.supabase.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WatchedEpisodeRow(
    @SerialName("episode_id") val episodeId: String,
    @SerialName("user_id") val userId: String,
    @SerialName("show_id") val showId: String,
    @SerialName("season_number") val seasonNumber: Int,
    @SerialName("episode_number") val episodeNumber: Int,
    @SerialName("watched_at") val watchedAt: Long
)
