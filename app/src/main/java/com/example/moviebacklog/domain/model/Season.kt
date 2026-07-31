package com.example.moviebacklog.domain.model

data class Season(
    val seasonNumber: Int,
    val name: String,
    val episodeCount: Int,
    val posterPath: String?
)
