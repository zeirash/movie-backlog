package com.example.moviebacklog.data.supabase

import com.example.moviebacklog.data.supabase.model.MediaItemRow
import com.example.moviebacklog.data.supabase.model.WatchedEpisodeRow
import com.example.moviebacklog.data.supabase.model.toRow
import com.example.moviebacklog.domain.model.Episode
import com.example.moviebacklog.domain.model.MediaItem
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseMediaSource @Inject constructor(
    private val supabase: SupabaseClient
) {
    // Emitting Unit triggers a re-fetch in all active getUserItems/getWatchedEpisodes flows.
    private val _refreshTrigger = MutableSharedFlow<Unit>(replay = 1)
        .also { it.tryEmit(Unit) }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun getUserItems(userId: String): Flow<List<MediaItem>> = _refreshTrigger
        .flatMapLatest {
            flow {
                val rows = supabase.from("media_items")
                    .select { filter { eq("user_id", userId) } }
                    .decodeList<MediaItemRow>()
                emit(rows.map { it.toDomain() })
            }
        }

    suspend fun upsertItem(item: MediaItem) {
        supabase.from("media_items").upsert(item.toRow())
        _refreshTrigger.emit(Unit)
    }

    suspend fun removeItem(userId: String, firestoreId: String) {
        supabase.from("media_items").delete {
            filter { eq("firestore_id", firestoreId) }
        }
        _refreshTrigger.emit(Unit)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun getWatchedEpisodes(userId: String, showId: String): Flow<Set<String>> = _refreshTrigger
        .flatMapLatest {
            flow {
                val rows = supabase.from("watched_episodes")
                    .select { filter { eq("show_id", showId) } }
                    .decodeList<WatchedEpisodeRow>()
                emit(rows.map { it.episodeId }.toSet())
            }
        }

    suspend fun markEpisodeWatched(userId: String, episode: Episode) {
        supabase.from("watched_episodes").upsert(
            WatchedEpisodeRow(
                episodeId = episode.firestoreId,
                userId = userId,
                showId = episode.showId,
                seasonNumber = episode.seasonNumber,
                episodeNumber = episode.episodeNumber,
                watchedAt = System.currentTimeMillis()
            )
        )
        _refreshTrigger.emit(Unit)
    }

    suspend fun unmarkEpisodeWatched(userId: String, firestoreId: String) {
        supabase.from("watched_episodes").delete {
            filter { eq("episode_id", firestoreId) }
        }
        _refreshTrigger.emit(Unit)
    }
}
