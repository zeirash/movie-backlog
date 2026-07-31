package com.example.moviebacklog.data.remote.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.moviebacklog.data.remote.TmdbApiService
import com.example.moviebacklog.domain.model.SearchResult

class SearchPagingSource(
    private val api: TmdbApiService,
    private val query: String
) : PagingSource<Int, SearchResult>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, SearchResult> {
        if (query.isBlank()) return LoadResult.Page(emptyList(), null, null)
        val page = params.key ?: 1
        return try {
            val response = api.searchMulti(query, page)
            val items = response.results.mapNotNull { it.toDomain() }
            LoadResult.Page(
                data = items,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (page >= response.totalPages) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, SearchResult>): Int? =
        state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
        }
}
