package com.example.moviebacklog.domain.usecase

import com.example.moviebacklog.domain.model.Episode
import com.example.moviebacklog.domain.repository.MediaRepository
import javax.inject.Inject

class GetEpisodesUseCase @Inject constructor(
    private val repository: MediaRepository
) {
    suspend operator fun invoke(showId: String, seasonNumber: Int): Result<List<Episode>> =
        repository.getSeasonEpisodes(showId, seasonNumber)
}
