package com.example.moviebacklog.ui.tvshows

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moviebacklog.ui.home.BrowseBody

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TvShowsScreen(
    onItemClick: (mediaId: String, isMovie: Boolean) -> Unit,
    onSearchClick: () -> Unit,
    viewModel: TvShowsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TV Shows") },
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
