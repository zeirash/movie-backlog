package com.example.moviebacklog.domain.model

data class Episode(
    val showId: String,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val name: String,
    val overview: String,
    val stillPath: String?,
    val airDate: String?,
    val runtime: Int?,
    val isWatched: Boolean = false
) {
    /** Firestore document ID: e.g. "67890_S2E5" */
    val firestoreId: String get() = "${showId}_S${seasonNumber}E${episodeNumber}"
}
