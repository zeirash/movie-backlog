package com.example.moviebacklog.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.moviebacklog.data.supabase.SupabaseMediaSource
import com.example.moviebacklog.data.remote.TmdbApiService
import com.example.moviebacklog.data.remote.paging.SearchPagingSource
import com.example.moviebacklog.domain.model.BrowseSection
import com.example.moviebacklog.domain.model.Episode
import com.example.moviebacklog.domain.model.MediaDetail
import com.example.moviebacklog.domain.model.MediaItem
import com.example.moviebacklog.domain.model.MediaType
import com.example.moviebacklog.domain.model.SearchResult
import com.example.moviebacklog.domain.repository.MediaRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class MediaRepositoryImpl @Inject constructor(
    private val tmdbApi: TmdbApiService,
    private val supabaseSource: SupabaseMediaSource
) : MediaRepository {

    override fun searchMedia(query: String): Flow<PagingData<SearchResult>> =
        Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = { SearchPagingSource(tmdbApi, query) }
        ).flow

    override suspend fun getMediaDetail(id: String, isMovie: Boolean): Result<MediaDetail> =
        runCatching {
            if (isMovie) tmdbApi.getMovieDetail(id).toDomain()
            else tmdbApi.getTvDetail(id).toDomain()
        }

    override suspend fun getSeasonEpisodes(showId: String, seasonNumber: Int): Result<List<Episode>> =
        runCatching {
            tmdbApi.getSeasonDetail(showId, seasonNumber).episodes
                ?.map { it.toDomain(showId, seasonNumber) }
                ?: emptyList()
        }

    override suspend fun getBrowseSections(): Result<List<BrowseSection>> = runCatching {
        coroutineScope {
            val trending = async { tmdbApi.getTrending() }
            val popularMovies = async { tmdbApi.getPopularMovies() }
            val popularTv = async { tmdbApi.getPopularTv() }
            val topRatedMovies = async { tmdbApi.getTopRatedMovies() }
            val topRatedTv = async { tmdbApi.getTopRatedTv() }
            listOf(
                BrowseSection("Trending This Week",
                    trending.await().results.mapNotNull { it.toDomain(MediaType.MOVIE) }),
                BrowseSection("Popular Movies",
                    popularMovies.await().results.mapNotNull { it.toDomain(MediaType.MOVIE) }),
                BrowseSection("Popular TV Shows",
                    popularTv.await().results.mapNotNull { it.toDomain(MediaType.TV_SERIES) }),
                BrowseSection("Top Rated Movies",
                    topRatedMovies.await().results.mapNotNull { it.toDomain(MediaType.MOVIE) }),
                BrowseSection("Top Rated TV Shows",
                    topRatedTv.await().results.mapNotNull { it.toDomain(MediaType.TV_SERIES) }),
            )
        }
    }

    override suspend fun getMovieSections(): Result<List<BrowseSection>> = runCatching {
        coroutineScope {
            val popular = async { tmdbApi.getPopularMovies() }
            val topRated = async { tmdbApi.getTopRatedMovies() }
            val nowPlaying = async { tmdbApi.getNowPlayingMovies() }
            val upcoming = async { tmdbApi.getUpcomingMovies() }
            listOf(
                BrowseSection("Popular", popular.await().results.mapNotNull { it.toDomain(MediaType.MOVIE) }),
                BrowseSection("Top Rated", topRated.await().results.mapNotNull { it.toDomain(MediaType.MOVIE) }),
                BrowseSection("Now Playing", nowPlaying.await().results.mapNotNull { it.toDomain(MediaType.MOVIE) }),
                BrowseSection("Upcoming", upcoming.await().results.mapNotNull { it.toDomain(MediaType.MOVIE) }),
            )
        }
    }

    override suspend fun getTvSections(): Result<List<BrowseSection>> = runCatching {
        coroutineScope {
            val popular = async { tmdbApi.getPopularTv() }
            val topRated = async { tmdbApi.getTopRatedTv() }
            val onAir = async { tmdbApi.getOnAirTv() }
            val airingToday = async { tmdbApi.getAiringTodayTv() }
            listOf(
                BrowseSection("Popular", popular.await().results.mapNotNull { it.toDomain(MediaType.TV_SERIES) }),
                BrowseSection("Top Rated", topRated.await().results.mapNotNull { it.toDomain(MediaType.TV_SERIES) }),
                BrowseSection("On Air", onAir.await().results.mapNotNull { it.toDomain(MediaType.TV_SERIES) }),
                BrowseSection("Airing Today", airingToday.await().results.mapNotNull { it.toDomain(MediaType.TV_SERIES) }),
            )
        }
    }

    override fun getUserItems(userId: String): Flow<List<MediaItem>> =
        supabaseSource.getUserItems(userId)

    override suspend fun upsertItem(item: MediaItem): Result<Unit> =
        runCatching { supabaseSource.upsertItem(item) }

    override suspend fun removeItem(userId: String, firestoreId: String): Result<Unit> =
        runCatching { supabaseSource.removeItem(userId, firestoreId) }

    override fun getWatchedEpisodes(userId: String, showId: String): Flow<Set<String>> =
        supabaseSource.getWatchedEpisodes(userId, showId)

    override suspend fun markEpisodeWatched(userId: String, episode: Episode): Result<Unit> =
        runCatching { supabaseSource.markEpisodeWatched(userId, episode) }

    override suspend fun unmarkEpisodeWatched(userId: String, firestoreId: String): Result<Unit> =
        runCatching { supabaseSource.unmarkEpisodeWatched(userId, firestoreId) }
}
