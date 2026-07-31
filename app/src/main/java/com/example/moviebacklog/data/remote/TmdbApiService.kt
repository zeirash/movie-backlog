package com.example.moviebacklog.data.remote

import com.example.moviebacklog.data.remote.dto.BrowseResponseDto
import com.example.moviebacklog.data.remote.dto.MovieDetailDto
import com.example.moviebacklog.data.remote.dto.SearchResponseDto
import com.example.moviebacklog.data.remote.dto.SeasonDetailDto
import com.example.moviebacklog.data.remote.dto.TvDetailDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApiService {

    @GET("search/multi")
    suspend fun searchMulti(
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("include_adult") includeAdult: Boolean = false
    ): SearchResponseDto

    @GET("movie/{movie_id}")
    suspend fun getMovieDetail(
        @Path("movie_id") movieId: String
    ): MovieDetailDto

    @GET("tv/{tv_id}")
    suspend fun getTvDetail(
        @Path("tv_id") tvId: String
    ): TvDetailDto

    @GET("tv/{tv_id}/season/{season_number}")
    suspend fun getSeasonDetail(
        @Path("tv_id") tvId: String,
        @Path("season_number") seasonNumber: Int
    ): SeasonDetailDto

    @GET("trending/all/week")
    suspend fun getTrending(): BrowseResponseDto

    @GET("movie/popular")
    suspend fun getPopularMovies(): BrowseResponseDto

    @GET("tv/popular")
    suspend fun getPopularTv(): BrowseResponseDto

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(): BrowseResponseDto

    @GET("tv/top_rated")
    suspend fun getTopRatedTv(): BrowseResponseDto

    @GET("movie/now_playing")
    suspend fun getNowPlayingMovies(): BrowseResponseDto

    @GET("movie/upcoming")
    suspend fun getUpcomingMovies(): BrowseResponseDto

    @GET("tv/on_the_air")
    suspend fun getOnAirTv(): BrowseResponseDto

    @GET("tv/airing_today")
    suspend fun getAiringTodayTv(): BrowseResponseDto
}
