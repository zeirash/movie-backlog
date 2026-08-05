package com.example.moviebacklog.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.moviebacklog.core.util.Constants
import com.example.moviebacklog.domain.model.MediaType
import com.example.moviebacklog.domain.model.SeriesStatus
import com.example.moviebacklog.domain.model.WatchStatus
import com.example.moviebacklog.ui.common.ErrorScreen
import com.example.moviebacklog.ui.common.LoadingScreen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(
    mediaId: String,
    isMovie: Boolean,
    onBackClick: () -> Unit,
    onSeasonClick: (showId: String, showTitle: String, seasonNumber: Int) -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    LaunchedEffect(mediaId, isMovie) { viewModel.load(mediaId, isMovie) }
    LaunchedEffect(Unit) {
        viewModel.loginRequired.collect { onNavigateToLogin() }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val savedItem by viewModel.savedItem.collectAsStateWithLifecycle()
    val watchedEpisodeIds by viewModel.watchedEpisodeIds.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is DetailUiState.Loading -> LoadingScreen()
            is DetailUiState.Error -> ErrorScreen(state.message)
            is DetailUiState.Success -> {
                val detail = state.detail
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    item {
                        // Backdrop
                        Box {
                            AsyncImage(
                                model = Constants.backdropUrl(detail.backdropPath),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                            )
                        }
                    }
                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Title + year
                            Text(
                                text = detail.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = detail.year,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (detail.voteAverage > 0) {
                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = Color(0xFFFFC107)
                                    )
                                    Text(
                                        text = "%.1f".format(detail.voteAverage),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                detail.runtime?.let {
                                    Text(
                                        text = "${it}m",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                detail.seriesStatus?.let { seriesStatus ->
                                    val badgeColor = when (seriesStatus) {
                                        SeriesStatus.RETURNING -> Color(0xFF2E7D32)
                                        SeriesStatus.ENDED -> Color(0xFF37474F)
                                        SeriesStatus.CANCELED -> Color(0xFFB71C1C)
                                    }
                                    Text(
                                        text = seriesStatus.displayName(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(badgeColor.copy(alpha = 0.85f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            if (detail.type == MediaType.MOVIE) {
                                val isWatchlist = savedItem?.status == WatchStatus.WATCHLIST
                                val isWatched = savedItem?.status == WatchStatus.WATCHED
                                val isFavorite = savedItem?.isFavorite == true
                                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                                    MovieActionButton(
                                        icon = Icons.Default.Bookmark,
                                        activeIcon = Icons.Filled.Bookmark,
                                        label = "Watchlist",
                                        active = isWatchlist,
                                        activeColor = MaterialTheme.colorScheme.primary,
                                        onClick = {
                                            if (isWatchlist) viewModel.removeFromList()
                                            else viewModel.addOrUpdateStatus(WatchStatus.WATCHLIST)
                                        }
                                    )
                                    MovieActionButton(
                                        icon = Icons.Outlined.CheckCircle,
                                        activeIcon = Icons.Filled.CheckCircle,
                                        label = "Watched",
                                        active = isWatched,
                                        activeColor = Color(0xFF4CAF50),
                                        onClick = {
                                            if (isWatched) viewModel.removeFromList()
                                            else viewModel.addOrUpdateStatus(WatchStatus.WATCHED)
                                        }
                                    )
                                    if (savedItem != null) {
                                        MovieActionButton(
                                            icon = Icons.Outlined.FavoriteBorder,
                                            activeIcon = Icons.Filled.Favorite,
                                            label = "Favorite",
                                            active = isFavorite,
                                            activeColor = Color(0xFFE91E63),
                                            onClick = { viewModel.toggleFavorite() }
                                        )
                                    }
                                }
                            } else {
                                // Series: Watchlist / Watched / Stopped + read-only Watching chip
                                val isFavorite = savedItem?.isFavorite == true
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    if (savedItem?.status == WatchStatus.WATCHING) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(Color(0xFF1565C0).copy(alpha = 0.12f))
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.PlayCircle,
                                                contentDescription = null,
                                                tint = Color(0xFF1565C0),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Watching",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(0xFF1565C0)
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                                        MovieActionButton(
                                            icon = Icons.Default.Bookmark,
                                            activeIcon = Icons.Filled.Bookmark,
                                            label = "Watchlist",
                                            active = savedItem?.status == WatchStatus.WATCHLIST,
                                            activeColor = MaterialTheme.colorScheme.primary,
                                            onClick = {
                                                if (savedItem?.status == WatchStatus.WATCHLIST) viewModel.removeFromList()
                                                else viewModel.addOrUpdateStatus(WatchStatus.WATCHLIST)
                                            }
                                        )
                                        MovieActionButton(
                                            icon = Icons.Outlined.CheckCircle,
                                            activeIcon = Icons.Filled.CheckCircle,
                                            label = "Watched",
                                            active = savedItem?.status == WatchStatus.WATCHED,
                                            activeColor = Color(0xFF4CAF50),
                                            onClick = {
                                                if (savedItem?.status == WatchStatus.WATCHED) viewModel.removeFromList()
                                                else viewModel.addOrUpdateStatus(WatchStatus.WATCHED)
                                            }
                                        )
                                        MovieActionButton(
                                            icon = Icons.Outlined.Cancel,
                                            activeIcon = Icons.Filled.Cancel,
                                            label = "Stopped",
                                            active = savedItem?.status == WatchStatus.STOPPED,
                                            activeColor = Color(0xFFB71C1C),
                                            onClick = {
                                                if (savedItem?.status == WatchStatus.STOPPED) viewModel.removeFromList()
                                                else viewModel.addOrUpdateStatus(WatchStatus.STOPPED)
                                            }
                                        )
                                        if (savedItem != null) {
                                            MovieActionButton(
                                                icon = Icons.Outlined.FavoriteBorder,
                                                activeIcon = Icons.Filled.Favorite,
                                                label = "Favorite",
                                                active = isFavorite,
                                                activeColor = Color(0xFFE91E63),
                                                onClick = { viewModel.toggleFavorite() }
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Genres
                            if (detail.genres.isNotEmpty()) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    detail.genres.forEach { genre ->
                                        AssistChip(onClick = {}, label = { Text(genre) })
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            // Overview
                            if (detail.overview.isNotBlank()) {
                                Text(
                                    text = "Overview",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = detail.overview,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Seasons (TV only)
                            if (detail.type == MediaType.TV_SERIES && detail.seasons.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(20.dp))
                                Text(
                                    text = "Seasons",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Season list (TV only)
                    if (detail.type == MediaType.TV_SERIES) {
                        items(detail.seasons) { season ->
                            val watchedInSeason = watchedEpisodeIds.count {
                                it.startsWith("${detail.id}_S${season.seasonNumber}E")
                            }
                            val isFullyWatched = season.episodeCount > 0 &&
                                watchedInSeason >= season.episodeCount
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                onClick = {
                                    onSeasonClick(detail.id, detail.title, season.seasonNumber)
                                },
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                ListItem(
                                    headlineContent = { Text(season.name) },
                                    supportingContent = {
                                        Text(
                                            if (watchedInSeason > 0)
                                                "$watchedInSeason / ${season.episodeCount} episodes"
                                            else "${season.episodeCount} episodes"
                                        )
                                    },
                                    leadingContent = {
                                        AsyncImage(
                                            model = Constants.posterUrl(season.posterPath),
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                        )
                                    },
                                    trailingContent = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            IconButton(onClick = {
                                                viewModel.toggleSeason(season.seasonNumber, isFullyWatched)
                                            }) {
                                                Icon(
                                                    imageVector = if (isFullyWatched) Icons.Filled.CheckCircle
                                                                  else Icons.Outlined.CheckCircle,
                                                    contentDescription = if (isFullyWatched) "Unmark season" else "Mark season watched",
                                                    tint = if (isFullyWatched) Color(0xFF4CAF50)
                                                           else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Icon(Icons.Default.ChevronRight, contentDescription = null)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun MovieActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    activeIcon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    activeColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        FilledTonalIconButton(
            onClick = onClick,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = if (active) activeColor.copy(alpha = 0.15f)
                                 else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (active) activeColor
                               else MaterialTheme.colorScheme.onSurfaceVariant
            )
        ) {
            Icon(
                imageVector = if (active) activeIcon else icon,
                contentDescription = label
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
