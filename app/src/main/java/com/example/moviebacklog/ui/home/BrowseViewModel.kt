package com.example.moviebacklog.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviebacklog.domain.model.BrowseSection
import com.example.moviebacklog.domain.repository.MediaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class BrowseUiState {
    object Loading : BrowseUiState()
    data class Success(val sections: List<BrowseSection>) : BrowseUiState()
    data class Error(val message: String) : BrowseUiState()
}

@HiltViewModel
class BrowseViewModel @Inject constructor(
    private val repository: MediaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<BrowseUiState>(BrowseUiState.Loading)
    val uiState: StateFlow<BrowseUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.value = BrowseUiState.Loading
            repository.getBrowseSections()
                .onSuccess { _uiState.value = BrowseUiState.Success(it) }
                .onFailure { _uiState.value = BrowseUiState.Error(it.message ?: "Failed to load") }
        }
    }
}
