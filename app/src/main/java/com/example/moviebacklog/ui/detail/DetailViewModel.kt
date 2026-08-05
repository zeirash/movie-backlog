package com.example.moviebacklog.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviebacklog.domain.model.MediaDetail
import com.example.moviebacklog.domain.model.MediaItem
import com.example.moviebacklog.domain.model.MediaType
import com.example.moviebacklog.domain.model.SeriesStatus
import com.example.moviebacklog.domain.model.WatchStatus
import com.example.moviebacklog.domain.repository.AuthRepository
import com.example.moviebacklog.domain.usecase.GetEpisodesUseCase
import com.example.moviebacklog.domain.usecase.GetMediaDetailUseCase
import com.example.moviebacklog.domain.usecase.GetUserListUseCase
import com.example.moviebacklog.domain.usecase.MarkEpisodeWatchedUseCase
import com.example.moviebacklog.domain.usecase.RemoveMediaUseCase
import com.example.moviebacklog.domain.usecase.UpdateMediaStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class DetailUiState {
    object Loading : DetailUiState()
    data class Success(val detail: MediaDetail) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val getDetail: GetMediaDetailUseCase,
    private val updateStatus: UpdateMediaStatusUseCase,
    private val removeMedia: RemoveMediaUseCase,
    private val getUserList: GetUserListUseCase,
    private val getEpisodes: GetEpisodesUseCase,
    private val markEpisodeWatched: MarkEpisodeWatchedUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private val _loginRequired = MutableSharedFlow<Unit>()
    val loginRequired: SharedFlow<Unit> = _loginRequired.asSharedFlow()

    private val _mediaId = MutableStateFlow("")
    private var isMovie: Boolean = true

    // Keep mediaId as plain var too for non-flow usages
    private var mediaId: String = ""

    @OptIn(ExperimentalCoroutinesApi::class)
    val savedItem: StateFlow<MediaItem?> = authRepository.currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else getUserList(user.id)
        }
        .map { items ->
            val type = if (isMovie) "MOVIE" else "TV_SERIES"
            items.firstOrNull { it.id == mediaId && it.type.name == type }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val watchedEpisodeIds: StateFlow<Set<String>> = combine(
        authRepository.currentUser, _mediaId
    ) { user, id -> Pair(user, id) }
        .flatMapLatest { (user, id) ->
            if (user == null || id.isEmpty() || isMovie) flowOf(emptySet())
            else markEpisodeWatched.getWatchedEpisodes(user.id, id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    fun load(id: String, movie: Boolean) {
        mediaId = id
        _mediaId.value = id
        isMovie = movie
        viewModelScope.launch {
            _uiState.value = DetailUiState.Loading
            getDetail(id, movie)
                .onSuccess { _uiState.value = DetailUiState.Success(it) }
                .onFailure { _uiState.value = DetailUiState.Error(it.message ?: "Failed to load") }
        }
    }

    fun addOrUpdateStatus(status: WatchStatus) {
        val detail = (uiState.value as? DetailUiState.Success)?.detail ?: return
        val userId = authRepository.getCurrentUser()?.id ?: run {
            viewModelScope.launch { _loginRequired.emit(Unit) }
            return
        }
        viewModelScope.launch {
            val item = savedItem.value?.copy(status = status) ?: MediaItem(
                id = detail.id,
                type = if (isMovie) MediaType.MOVIE else MediaType.TV_SERIES,
                title = detail.title,
                posterPath = detail.posterPath,
                backdropPath = detail.backdropPath,
                overview = detail.overview,
                year = detail.year,
                status = status,
                userId = userId
            )
            updateStatus(item)
        }
    }

    fun toggleFavorite() {
        val userId = authRepository.getCurrentUser()?.id ?: run {
            viewModelScope.launch { _loginRequired.emit(Unit) }
            return
        }
        val item = savedItem.value ?: return
        viewModelScope.launch { updateStatus(item.copy(isFavorite = !item.isFavorite)) }
    }

    fun removeFromList() {
        val userId = authRepository.getCurrentUser()?.id ?: run {
            viewModelScope.launch { _loginRequired.emit(Unit) }
            return
        }
        val item = savedItem.value ?: return
        viewModelScope.launch { removeMedia(userId, item.firestoreId) }
    }

    fun toggleSeason(seasonNumber: Int, isFullyWatched: Boolean) {
        val userId = authRepository.getCurrentUser()?.id ?: run {
            viewModelScope.launch { _loginRequired.emit(Unit) }
            return
        }
        viewModelScope.launch {
            getEpisodes(mediaId, seasonNumber).onSuccess { episodes ->
                if (isFullyWatched) {
                    episodes.map { async { markEpisodeWatched.unmarkWatched(userId, it.firestoreId) } }.awaitAll()
                } else {
                    episodes.map { async { markEpisodeWatched.markWatched(userId, it) } }.awaitAll()
                    ensureSeriesWatching(userId)
                    checkAndMarkSeriesCompleted(userId)
                }
            }
        }
    }

    private suspend fun checkAndMarkSeriesCompleted(userId: String) {
        val detail = (uiState.value as? DetailUiState.Success)?.detail ?: return
        if (detail.seriesStatus != SeriesStatus.ENDED) return
        val item = getUserList(userId).first()
            .firstOrNull { it.id == mediaId && it.type == MediaType.TV_SERIES } ?: return
        if (item.status == WatchStatus.WATCHED) return
        val totalEpisodes = detail.seasons.sumOf { it.episodeCount }
        if (totalEpisodes == 0) return
        val watchedCount = markEpisodeWatched.getWatchedEpisodes(userId, mediaId).first().size
        if (watchedCount >= totalEpisodes) {
            updateStatus(item.copy(status = WatchStatus.WATCHED))
        }
    }

    private suspend fun ensureSeriesWatching(userId: String) {
        val detail = (uiState.value as? DetailUiState.Success)?.detail ?: return
        val existing = getUserList(userId).first()
        val item = existing.firstOrNull { it.id == mediaId && it.type == MediaType.TV_SERIES }
        when {
            item == null -> updateStatus(
                MediaItem(
                    id = detail.id,
                    type = MediaType.TV_SERIES,
                    title = detail.title,
                    posterPath = detail.posterPath,
                    backdropPath = detail.backdropPath,
                    overview = detail.overview,
                    year = detail.year,
                    status = WatchStatus.WATCHING,
                    userId = userId
                )
            )
            item.status == WatchStatus.WATCHLIST -> updateStatus(item.copy(status = WatchStatus.WATCHING))
        }
    }
}
