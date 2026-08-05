package com.example.moviebacklog.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviebacklog.domain.model.MediaItem
import com.example.moviebacklog.domain.model.WatchStatus
import com.example.moviebacklog.domain.model.AppUser
import com.example.moviebacklog.domain.repository.AuthRepository
import com.example.moviebacklog.domain.usecase.GetUserListUseCase
import com.example.moviebacklog.domain.usecase.RemoveMediaUseCase
import com.example.moviebacklog.domain.usecase.UpdateMediaStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    authRepository: AuthRepository,
    getUserList: GetUserListUseCase,
    private val updateStatus: UpdateMediaStatusUseCase,
    private val removeMedia: RemoveMediaUseCase
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val allItems: StateFlow<List<MediaItem>?> = authRepository.currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else getUserList(user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val isLoading: StateFlow<Boolean> = allItems
        .map { it == null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val watchlistItems: StateFlow<List<MediaItem>> = allItems
        .filterNotNull()
        .map { it.filter { item -> item.status == WatchStatus.WATCHLIST } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchingItems: StateFlow<List<MediaItem>> = allItems
        .filterNotNull()
        .map { it.filter { item -> item.status == WatchStatus.WATCHING } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchedItems: StateFlow<List<MediaItem>> = allItems
        .filterNotNull()
        .map { it.filter { item -> item.status == WatchStatus.WATCHED } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stoppedItems: StateFlow<List<MediaItem>> = allItems
        .filterNotNull()
        .map { it.filter { item -> item.status == WatchStatus.STOPPED } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteItems: StateFlow<List<MediaItem>> = allItems
        .filterNotNull()
        .map { it.filter { item -> item.isFavorite } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun changeStatus(item: MediaItem, newStatus: WatchStatus) {
        viewModelScope.launch { updateStatus(item.copy(status = newStatus)) }
    }

    fun removeItem(item: MediaItem) {
        viewModelScope.launch { removeMedia(item.userId, item.firestoreId) }
    }
}
