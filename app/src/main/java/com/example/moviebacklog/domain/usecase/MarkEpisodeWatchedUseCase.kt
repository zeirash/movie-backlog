package com.example.moviebacklog.domain.usecase

import com.example.moviebacklog.domain.model.Episode
import com.example.moviebacklog.domain.repository.MediaRepository
import javax.inject.Inject

class MarkEpisodeWatchedUseCase @Inject constructor(
    private val repository: MediaRepository
) {
    suspend fun markWatched(userId: String, episode: Episode): Result<Unit> =
        repository.markEpisodeWatched(userId, episode)

    suspend fun unmarkWatched(userId: String, firestoreId: String): Result<Unit> =
        repository.unmarkEpisodeWatched(userId, firestoreId)

    fun getWatchedEpisodes(userId: String, showId: String) =
        repository.getWatchedEpisodes(userId, showId)
}
