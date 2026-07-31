package com.example.moviebacklog.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.moviebacklog.core.util.Constants
import com.example.moviebacklog.domain.model.BrowseSection
import com.example.moviebacklog.domain.model.MediaType
import com.example.moviebacklog.domain.model.SearchResult
import com.example.moviebacklog.ui.common.ErrorScreen
import com.example.moviebacklog.ui.common.LoadingScreen
import com.example.moviebacklog.ui.common.MediaTypeBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    onItemClick: (mediaId: String, isMovie: Boolean) -> Unit,
    onSearchClick: () -> Unit,
    viewModel: BrowseViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Discover") },
                actions = {
                    IconButton(onClick = onSearchClick) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                }
            )
        }
    ) { padding ->
        BrowseBody(
            uiState = uiState,
            onItemClick = onItemClick,
            onRetry = viewModel::load,
            contentPadding = padding
        )
    }
}

@Composable
internal fun BrowseBody(
    uiState: BrowseUiState,
    onItemClick: (String, Boolean) -> Unit,
    onRetry: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    when (uiState) {
        is BrowseUiState.Loading -> LoadingScreen()
        is BrowseUiState.Error -> ErrorScreen(message = uiState.message, onRetry = onRetry)
        is BrowseUiState.Success -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.sections) { section ->
                    BrowseSectionRow(section = section, onItemClick = onItemClick)
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun BrowseSectionRow(
    section: BrowseSection,
    onItemClick: (String, Boolean) -> Unit
) {
    Column {
        Text(
            text = section.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 6.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(section.items, key = { it.id }) { item ->
                BrowsePosterCard(item = item, onItemClick = onItemClick)
            }
        }
    }
}

@Composable
internal fun BrowsePosterCard(
    item: SearchResult,
    onItemClick: (String, Boolean) -> Unit,
    showTypeBadge: Boolean = false
) {
    Column(
        modifier = Modifier
            .width(110.dp)
            .clickable { onItemClick(item.id, item.type == MediaType.MOVIE) }
    ) {
        Box {
            AsyncImage(
                model = Constants.posterUrl(item.posterPath),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(8.dp))
            )
            if (showTypeBadge) {
                MediaTypeBadge(
                    type = item.type,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
