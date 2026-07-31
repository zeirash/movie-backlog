package com.example.moviebacklog.domain.usecase

import com.example.moviebacklog.domain.model.MediaDetail
import com.example.moviebacklog.domain.repository.MediaRepository
import javax.inject.Inject

class GetMediaDetailUseCase @Inject constructor(
    private val repository: MediaRepository
) {
    suspend operator fun invoke(id: String, isMovie: Boolean): Result<MediaDetail> =
        repository.getMediaDetail(id, isMovie)
}
