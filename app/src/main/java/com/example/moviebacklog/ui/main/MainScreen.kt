package com.example.moviebacklog.ui.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.moviebacklog.domain.model.WatchStatus
import com.example.moviebacklog.ui.home.DiscoverScreen
import com.example.moviebacklog.ui.movies.MoviesScreen
import com.example.moviebacklog.ui.mylist.MyListScreen
import com.example.moviebacklog.ui.tvshows.TvShowsScreen

private data class NavItem(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
)

private val navItems = listOf(
    NavItem("Discover", Icons.Outlined.Explore, Icons.Filled.Explore),
    NavItem("Movies", Icons.Outlined.Movie, Icons.Filled.Movie),
    NavItem("TV Shows", Icons.Outlined.Tv, Icons.Filled.Tv),
    NavItem("My List", Icons.Outlined.BookmarkBorder, Icons.Filled.Bookmarks),
)

@Composable
fun MainScreen(
    onNavigateToSearch: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onItemClick: (mediaId: String, isMovie: Boolean) -> Unit,
    onStatusClick: (WatchStatus) -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                imageVector = if (selectedTab == index) item.selectedIcon else item.icon,
                                contentDescription = item.label
                            )
                        },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding),
            label = "tab"
        ) { tab ->
            when (tab) {
                0 -> DiscoverScreen(onItemClick = onItemClick, onSearchClick = onNavigateToSearch)
                1 -> MoviesScreen(onItemClick = onItemClick, onSearchClick = onNavigateToSearch)
                2 -> TvShowsScreen(onItemClick = onItemClick, onSearchClick = onNavigateToSearch)
                3 -> MyListScreen(
                    onItemClick = onItemClick,
                    onStatusClick = onStatusClick,
                    onAccountClick = onNavigateToLogin,
                    onSearchClick = onNavigateToSearch
                )
            }
        }
    }
}
