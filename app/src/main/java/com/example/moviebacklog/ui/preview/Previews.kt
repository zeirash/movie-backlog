package com.example.moviebacklog.ui.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.moviebacklog.domain.model.MediaType
import com.example.moviebacklog.domain.model.WatchStatus
import com.example.moviebacklog.ui.auth.AccountScreen
import com.example.moviebacklog.ui.common.EmptyScreen
import com.example.moviebacklog.ui.common.MediaCard
import com.example.moviebacklog.ui.theme.MovieBacklogTheme

private val homeTabs = listOf("Watchlist", "Watching", "Watched", "Stopped")

// ── MediaCard ─────────────────────────────────

@Preview(showBackground = true, name = "MediaCard – Movie")
@Composable
private fun PreviewMediaCardMovie() {
    MovieBacklogTheme {
        MediaCard(
            title = "Inception",
            posterPath = null,
            mediaType = MediaType.MOVIE,
            year = "2010",
            onClick = {}
        )
    }
}

@Preview(showBackground = true, name = "MediaCard – Series")
@Composable
private fun PreviewMediaCardSeries() {
    MovieBacklogTheme {
        MediaCard(
            title = "Breaking Bad",
            posterPath = null,
            mediaType = MediaType.TV_SERIES,
            year = "2008",
            onClick = {}
        )
    }
}

// ── Home – Empty ──────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, showSystemUi = true, name = "Home – Empty")
@Composable
private fun PreviewHomeEmpty() {
    MovieBacklogTheme {
        var selectedTab by remember { mutableIntStateOf(0) }
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("My List") },
                    actions = {
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.AccountCircle, contentDescription = null)
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = {}) {
                    Icon(Icons.Default.Search, contentDescription = null)
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                TabRow(selectedTabIndex = selectedTab) {
                    homeTabs.forEachIndexed { index, label ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(label) }
                        )
                    }
                }
                EmptyScreen(message = "Nothing in your watchlist yet.\nTap the search button to add some!")
            }
        }
    }
}

// ── Home – With Items ─────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, showSystemUi = true, name = "Home – With Items")
@Composable
private fun PreviewHomeWithItems() {
    MovieBacklogTheme {
        val fakeItems = listOf(
            Triple("Inception", MediaType.MOVIE, "2010"),
            Triple("Breaking Bad", MediaType.TV_SERIES, "2008"),
            Triple("Dune: Part Two", MediaType.MOVIE, "2024"),
            Triple("The Bear", MediaType.TV_SERIES, "2022"),
            Triple("Interstellar", MediaType.MOVIE, "2014"),
            Triple("Severance", MediaType.TV_SERIES, "2022"),
        )
        var selectedTab by remember { mutableIntStateOf(0) }
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("My List") },
                    actions = {
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.AccountCircle, contentDescription = null)
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = {}) {
                    Icon(Icons.Default.Search, contentDescription = null)
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                TabRow(selectedTabIndex = selectedTab) {
                    homeTabs.forEachIndexed { index, label ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(label) }
                        )
                    }
                }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 130.dp),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(fakeItems) { (title, type, year) ->
                        MediaCard(title = title, posterPath = null, mediaType = type, year = year, onClick = {})
                    }
                }
            }
        }
    }
}

// ── Sign In Form ──────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, showSystemUi = true, name = "Sign In")
@Composable
private fun PreviewSignIn() {
    MovieBacklogTheme {
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        Scaffold(
            topBar = { TopAppBar(title = { Text("Account") }) }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Movie,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(16.dp))
                Text("Sign In", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Sync your list across devices",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(32.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(24.dp))
                Button(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                    Text("Sign In")
                }
                TextButton(onClick = {}) {
                    Text("New here? Create an account")
                }
            }
        }
    }
}

// ── Account Screen ────────────────────────────

@Preview(showBackground = true, showSystemUi = true, name = "Account Screen")
@Composable
private fun PreviewAccountScreen() {
    MovieBacklogTheme {
        AccountScreen(email = "user@example.com", onSignOut = {}, onBack = {})
    }
}
