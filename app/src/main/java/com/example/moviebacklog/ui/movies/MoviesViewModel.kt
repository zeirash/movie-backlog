package com.example.moviebacklog.ui.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviebacklog.domain.repository.MediaRepository
import com.example.moviebacklog.ui.home.BrowseUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MoviesViewModel @Inject constructor(
    private val repository: MediaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<BrowseUiState>(BrowseUiState.Loading)
    val uiState: StateFlow<BrowseUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.value = BrowseUiState.Loading
            repository.getMovieSections()
                .onSuccess { _uiState.value = BrowseUiState.Success(it) }
                .onFailure { _uiState.value = BrowseUiState.Error(it.message ?: "Failed to load") }
        }
    }
}
