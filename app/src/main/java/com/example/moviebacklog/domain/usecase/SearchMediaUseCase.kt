package com.example.moviebacklog.domain.usecase

import androidx.paging.PagingData
import com.example.moviebacklog.domain.model.SearchResult
import com.example.moviebacklog.domain.repository.MediaRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchMediaUseCase @Inject constructor(
    private val repository: MediaRepository
) {
    operator fun invoke(query: String): Flow<PagingData<SearchResult>> =
        repository.searchMedia(query)
}
