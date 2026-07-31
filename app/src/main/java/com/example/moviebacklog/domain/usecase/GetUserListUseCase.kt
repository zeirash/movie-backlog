package com.example.moviebacklog.domain.usecase

import com.example.moviebacklog.domain.model.MediaItem
import com.example.moviebacklog.domain.repository.MediaRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUserListUseCase @Inject constructor(
    private val repository: MediaRepository
) {
    operator fun invoke(userId: String): Flow<List<MediaItem>> =
        repository.getUserItems(userId)
}
