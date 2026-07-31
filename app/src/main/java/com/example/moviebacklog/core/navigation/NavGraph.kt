package com.example.moviebacklog.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.moviebacklog.domain.model.WatchStatus
import com.example.moviebacklog.ui.auth.LoginScreen
import com.example.moviebacklog.ui.detail.DetailScreen
import com.example.moviebacklog.ui.episodes.EpisodesScreen
import com.example.moviebacklog.ui.main.MainScreen
import com.example.moviebacklog.ui.mylist.StatusListScreen
import com.example.moviebacklog.ui.search.SearchScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit
) {
    NavHost(navController = navController, startDestination = Home) {

        composable<Home> {
            MainScreen(
                onNavigateToSearch = { navController.navigate(Search) },
                onNavigateToLogin = { navController.navigate(Login) },
                onItemClick = { mediaId, isMovie ->
                    navController.navigate(Detail(mediaId = mediaId, isMovie = isMovie))
                },
                onStatusClick = { status ->
                    navController.navigate(StatusList(status.name))
                }
            )
        }

        composable<Login> {
            LoginScreen(
                onBack = { navController.popBackStack() },
                isDarkTheme = isDarkTheme,
                onToggleDarkTheme = onToggleDarkTheme,
                onItemClick = { mediaId, isMovie ->
                    navController.navigate(Detail(mediaId = mediaId, isMovie = isMovie))
                }
            )
        }

        composable<Search> {
            SearchScreen(
                onItemClick = { mediaId, isMovie ->
                    navController.navigate(Detail(mediaId = mediaId, isMovie = isMovie))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<Detail> { backStackEntry ->
            val route = backStackEntry.toRoute<Detail>()
            DetailScreen(
                mediaId = route.mediaId,
                isMovie = route.isMovie,
                onBackClick = { navController.popBackStack() },
                onSeasonClick = { showId, showTitle, seasonNumber ->
                    navController.navigate(Episodes(showId, showTitle, seasonNumber))
                },
                onNavigateToLogin = { navController.navigate(Login) }
            )
        }

        composable<Episodes> { backStackEntry ->
            val route = backStackEntry.toRoute<Episodes>()
            EpisodesScreen(
                showId = route.showId,
                showTitle = route.showTitle,
                seasonNumber = route.seasonNumber,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<StatusList> { backStackEntry ->
            val route = backStackEntry.toRoute<StatusList>()
            StatusListScreen(
                status = WatchStatus.valueOf(route.status),
                onItemClick = { mediaId, isMovie ->
                    navController.navigate(Detail(mediaId = mediaId, isMovie = isMovie))
                },
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
