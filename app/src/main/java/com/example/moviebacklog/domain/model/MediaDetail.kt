package com.example.moviebacklog.domain.model

data class MediaDetail(
    val id: String,
    val type: MediaType,
    val title: String,
    val posterPath: String?,
    val backdropPath: String?,
    val overview: String,
    val year: String,
    val genres: List<String>,
    val voteAverage: Double,
    val runtime: Int?,          // minutes (movies only)
    val seasons: List<Season>,  // TV only, empty for movies
    val seriesStatus: SeriesStatus? = null  // TV only
)

enum class SeriesStatus {
    RETURNING, ENDED, CANCELED;

    fun displayName() = when (this) {
        RETURNING -> "Ongoing"
        ENDED -> "Ended"
        CANCELED -> "Canceled"
    }
}
