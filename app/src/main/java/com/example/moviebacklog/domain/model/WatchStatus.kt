package com.example.moviebacklog.domain.model

enum class WatchStatus {
    WATCHLIST,
    WATCHING,
    WATCHED,
    STOPPED;

    fun displayName(): String = when (this) {
        WATCHLIST -> "Watchlist"
        WATCHING -> "Watching"
        WATCHED -> "Watched"
        STOPPED -> "Stopped"
    }
}
