package com.example.moviebacklog.core.util

object Constants {
    const val TMDB_BASE_URL = "https://api.themoviedb.org/3/"
    const val TMDB_IMAGE_BASE_URL = "https://image.tmdb.org/t/p/"
    const val POSTER_SIZE = "w500"
    const val BACKDROP_SIZE = "original"
    const val STILL_SIZE = "w300"

    fun posterUrl(path: String?): String? =
        path?.let { "$TMDB_IMAGE_BASE_URL$POSTER_SIZE$it" }

    fun backdropUrl(path: String?): String? =
        path?.let { "$TMDB_IMAGE_BASE_URL$BACKDROP_SIZE$it" }

    fun stillUrl(path: String?): String? =
        path?.let { "$TMDB_IMAGE_BASE_URL$STILL_SIZE$it" }
}
