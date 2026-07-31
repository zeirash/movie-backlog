package com.example.moviebacklog.domain.usecase

import com.example.moviebacklog.domain.model.MediaItem
import com.example.moviebacklog.domain.repository.MediaRepository
import javax.inject.Inject

class UpdateMediaStatusUseCase @Inject constructor(
    private val repository: MediaRepository
) {
    suspend operator fun invoke(item: MediaItem): Result<Unit> =
        repository.upsertItem(item)
}
