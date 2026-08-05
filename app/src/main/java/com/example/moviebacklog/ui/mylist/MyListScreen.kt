package com.example.moviebacklog.ui.mylist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moviebacklog.domain.model.MediaItem
import com.example.moviebacklog.domain.model.SearchResult
import com.example.moviebacklog.domain.model.WatchStatus
import com.example.moviebacklog.ui.common.EmptyScreen
import com.example.moviebacklog.ui.common.LoadingScreen
import com.example.moviebacklog.ui.home.BrowsePosterCard
import com.example.moviebacklog.ui.home.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyListScreen(
    onItemClick: (mediaId: String, isMovie: Boolean) -> Unit,
    onStatusClick: (WatchStatus) -> Unit,
    onAccountClick: () -> Unit,
    onSearchClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val watchlist by viewModel.watchlistItems.collectAsStateWithLifecycle()
    val watching by viewModel.watchingItems.collectAsStateWithLifecycle()
    val watched by viewModel.watchedItems.collectAsStateWithLifecycle()
    val stopped by viewModel.stoppedItems.collectAsStateWithLifecycle()
    val favorites by viewModel.favoriteItems.collectAsStateWithLifecycle()

    val sections = listOf(
        WatchStatus.WATCHLIST to watchlist,
        WatchStatus.WATCHING to watching,
        WatchStatus.WATCHED to watched,
        WatchStatus.STOPPED to stopped,
    ).filter { it.second.isNotEmpty() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My List") },
                actions = {
                    IconButton(onClick = onSearchClick) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                    IconButton(onClick = onAccountClick) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Account")
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            LoadingScreen()
        } else if (sections.isEmpty() && favorites.isEmpty()) {
            EmptyScreen(message = "Your list is empty.\nSearch for something to watch!")
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (favorites.isNotEmpty()) {
                    item {
                        FavoritesSection(items = favorites, onItemClick = onItemClick)
                    }
                }
                items(sections) { (status, items) ->
                    StatusSection(
                        status = status,
                        items = items,
                        onItemClick = onItemClick,
                        onSeeAll = { onStatusClick(status) }
                    )
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun FavoritesSection(
    items: List<MediaItem>,
    onItemClick: (String, Boolean) -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = Color(0xFFE91E63),
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "Favorites",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${items.size}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items.take(10), key = { it.firestoreId }) { item ->
                BrowsePosterCard(
                    item = item.toSearchResult(),
                    onItemClick = onItemClick,
                    showTypeBadge = true
                )
            }
        }
    }
}

@Composable
private fun StatusSection(
    status: WatchStatus,
    items: List<MediaItem>,
    onItemClick: (String, Boolean) -> Unit,
    onSeeAll: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSeeAll() }
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = status.displayName(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${items.size}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items.take(10), key = { it.firestoreId }) { item ->
                BrowsePosterCard(
                    item = item.toSearchResult(),
                    onItemClick = onItemClick,
                    showTypeBadge = true
                )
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

private fun WatchStatus.displayName() = when (this) {
    WatchStatus.WATCHLIST -> "Watchlist"
    WatchStatus.WATCHING -> "Watching"
    WatchStatus.WATCHED -> "Watched"
    WatchStatus.STOPPED -> "Stopped"
}
