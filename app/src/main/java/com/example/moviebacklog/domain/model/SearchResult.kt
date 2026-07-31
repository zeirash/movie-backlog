package com.example.moviebacklog.domain.model

data class SearchResult(
    val id: String,
    val type: MediaType,
    val title: String,
    val posterPath: String?,
    val overview: String,
    val year: String
)
