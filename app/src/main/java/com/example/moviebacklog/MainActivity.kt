package com.example.moviebacklog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.example.moviebacklog.core.navigation.NavGraph
import com.example.moviebacklog.ui.theme.MovieBacklogTheme
import com.example.moviebacklog.ui.theme.ThemeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val themeViewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkTheme by themeViewModel.isDarkTheme.collectAsStateWithLifecycle()
            MovieBacklogTheme(darkTheme = isDarkTheme) {
                NavGraph(
                    navController = rememberNavController(),
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = themeViewModel::setDarkTheme
                )
            }
        }
    }
}
