package com.example.moviebacklog.ui.episodes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviebacklog.domain.model.Episode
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
import com.example.moviebacklog.domain.usecase.UpdateMediaStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class EpisodesUiState {
    object Loading : EpisodesUiState()
    data class Success(val episodes: List<Episode>) : EpisodesUiState()
    data class Error(val message: String) : EpisodesUiState()
}

@HiltViewModel
class EpisodesViewModel @Inject constructor(
    private val getEpisodes: GetEpisodesUseCase,
    private val getMediaDetail: GetMediaDetailUseCase,
    private val markEpisodeWatched: MarkEpisodeWatchedUseCase,
    private val getUserList: GetUserListUseCase,
    private val updateStatus: UpdateMediaStatusUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<EpisodesUiState>(EpisodesUiState.Loading)
    val uiState: StateFlow<EpisodesUiState> = _uiState.asStateFlow()

    private var showId: String = ""
    private var showTitle: String = ""
    private var cachedDetail: MediaDetail? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    val watchedEpisodeIds: StateFlow<Set<String>> = authRepository.currentUser
        .flatMapLatest { user ->
            if (user == null || showId.isEmpty()) flowOf(emptySet())
            else markEpisodeWatched.getWatchedEpisodes(user.id, showId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    fun load(tvShowId: String, tvShowTitle: String, seasonNumber: Int) {
        showId = tvShowId
        showTitle = tvShowTitle
        viewModelScope.launch {
            _uiState.value = EpisodesUiState.Loading
            getEpisodes(tvShowId, seasonNumber)
                .onSuccess { _uiState.value = EpisodesUiState.Success(it) }
                .onFailure { _uiState.value = EpisodesUiState.Error(it.message ?: "Failed to load") }
            // Fetch and cache series detail for completion check (only once)
            if (cachedDetail == null) {
                getMediaDetail(tvShowId, isMovie = false).onSuccess { cachedDetail = it }
            }
        }
    }

    fun toggleEpisode(episode: Episode, isCurrentlyWatched: Boolean) {
        val userId = authRepository.getCurrentUser()?.id ?: return
        viewModelScope.launch {
            if (isCurrentlyWatched) {
                markEpisodeWatched.unmarkWatched(userId, episode.firestoreId)
            } else {
                markEpisodeWatched.markWatched(userId, episode)
                ensureSeriesWatching(userId)
                checkAndMarkSeriesCompleted(userId)
            }
        }
    }

    private suspend fun checkAndMarkSeriesCompleted(userId: String) {
        val detail = cachedDetail ?: return
        if (detail.seriesStatus != SeriesStatus.ENDED) return
        val item = getUserList(userId).first()
            .firstOrNull { it.id == showId && it.type == MediaType.TV_SERIES } ?: return
        if (item.status == WatchStatus.WATCHED) return
        val totalEpisodes = detail.seasons.sumOf { it.episodeCount }
        if (totalEpisodes == 0) return
        val watchedCount = markEpisodeWatched.getWatchedEpisodes(userId, showId).first().size
        if (watchedCount >= totalEpisodes) {
            updateStatus(item.copy(status = WatchStatus.WATCHED))
        }
    }

    private suspend fun ensureSeriesWatching(userId: String) {
        val existing = getUserList(userId).first()
        val item = existing.firstOrNull { it.id == showId && it.type == MediaType.TV_SERIES }
        when {
            item == null -> updateStatus(
                MediaItem(
                    id = showId,
                    type = MediaType.TV_SERIES,
                    title = showTitle,
                    posterPath = null,
                    backdropPath = null,
                    overview = "",
                    year = "",
                    status = WatchStatus.WATCHING,
                    userId = userId
                )
            )
            item.status == WatchStatus.WATCHLIST -> updateStatus(item.copy(status = WatchStatus.WATCHING))
        }
    }
}
