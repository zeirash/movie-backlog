package com.example.moviebacklog.domain.repository

import androidx.paging.PagingData
import com.example.moviebacklog.domain.model.BrowseSection
import com.example.moviebacklog.domain.model.Episode
import com.example.moviebacklog.domain.model.MediaDetail
import com.example.moviebacklog.domain.model.MediaItem
import com.example.moviebacklog.domain.model.SearchResult
import com.example.moviebacklog.domain.model.WatchStatus
import kotlinx.coroutines.flow.Flow

interface MediaRepository {

    // --- TMDB ---
    fun searchMedia(query: String): Flow<PagingData<SearchResult>>
    suspend fun getMediaDetail(id: String, isMovie: Boolean): Result<MediaDetail>
    suspend fun getSeasonEpisodes(showId: String, seasonNumber: Int): Result<List<Episode>>
    suspend fun getBrowseSections(): Result<List<BrowseSection>>
    suspend fun getMovieSections(): Result<List<BrowseSection>>
    suspend fun getTvSections(): Result<List<BrowseSection>>

    // --- Firestore: user list ---
    fun getUserItems(userId: String): Flow<List<MediaItem>>
    suspend fun upsertItem(item: MediaItem): Result<Unit>
    suspend fun removeItem(userId: String, firestoreId: String): Result<Unit>

    // --- Firestore: watched episodes ---
    fun getWatchedEpisodes(userId: String, showId: String): Flow<Set<String>>
    suspend fun markEpisodeWatched(userId: String, episode: Episode): Result<Unit>
    suspend fun unmarkEpisodeWatched(userId: String, firestoreId: String): Result<Unit>
}
