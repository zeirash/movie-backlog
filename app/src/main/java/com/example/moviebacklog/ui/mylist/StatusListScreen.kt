package com.example.moviebacklog.ui.mylist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moviebacklog.domain.model.MediaItem
import com.example.moviebacklog.domain.model.SearchResult
import com.example.moviebacklog.domain.model.WatchStatus
import com.example.moviebacklog.ui.common.EmptyScreen
import com.example.moviebacklog.ui.home.BrowsePosterCard
import com.example.moviebacklog.ui.home.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusListScreen(
    status: WatchStatus,
    onItemClick: (mediaId: String, isMovie: Boolean) -> Unit,
    onBackClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val items by when (status) {
        WatchStatus.WATCHLIST -> viewModel.watchlistItems
        WatchStatus.WATCHING -> viewModel.watchingItems
        WatchStatus.WATCHED -> viewModel.watchedItems
        WatchStatus.STOPPED -> viewModel.stoppedItems
    }.collectAsStateWithLifecycle()

    val title = when (status) {
        WatchStatus.WATCHLIST -> "Watchlist"
        WatchStatus.WATCHING -> "Watching"
        WatchStatus.WATCHED -> "Watched"
        WatchStatus.STOPPED -> "Stopped"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (items.isEmpty()) {
            EmptyScreen(message = "Nothing here yet.")
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 110.dp),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = padding.calculateTopPadding() + 8.dp,
                    bottom = 12.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items, key = { it.firestoreId }) { item ->
                    BrowsePosterCard(
                        item = item.toSearchResult(),
                        onItemClick = onItemClick,
                        showTypeBadge = true
                    )
                }
            }
        }
    }
}

private fun MediaItem.toSearchResult() = SearchResult(
    id = id,
    type = type,
    title = title,
    posterPath = posterPath,
    overview = overview,
    year = year
)
