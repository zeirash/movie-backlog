package com.example.moviebacklog.core.navigation

import kotlinx.serialization.Serializable

@Serializable
object Login

@Serializable
object Home

@Serializable
object Search

@Serializable
data class Detail(
    val mediaId: String,
    val isMovie: Boolean
)

@Serializable
data class Episodes(
    val showId: String,
    val showTitle: String,
    val seasonNumber: Int
)

@Serializable
data class StatusList(val status: String)
