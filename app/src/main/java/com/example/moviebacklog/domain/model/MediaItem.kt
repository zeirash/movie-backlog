package com.example.moviebacklog.domain.model

data class MediaItem(
    val id: String = "",
    val type: MediaType = MediaType.MOVIE,
    val title: String = "",
    val posterPath: String? = null,
    val backdropPath: String? = null,
    val overview: String = "",
    val year: String = "",
    val status: WatchStatus = WatchStatus.WATCHLIST,
    val isFavorite: Boolean = false,
    val addedAt: Long = System.currentTimeMillis(),
    val userId: String = ""
) {
    /** Firestore document ID: e.g. "12345_MOVIE" */
    val firestoreId: String get() = "${id}_${type.name}"
}
