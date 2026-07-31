package com.example.moviebacklog.domain.usecase

import com.example.moviebacklog.domain.repository.MediaRepository
import javax.inject.Inject

class RemoveMediaUseCase @Inject constructor(
    private val repository: MediaRepository
) {
    suspend operator fun invoke(userId: String, firestoreId: String): Result<Unit> =
        repository.removeItem(userId, firestoreId)
}
