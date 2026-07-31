package com.example.moviebacklog.ui.theme

import androidx.lifecycle.ViewModel
import com.example.moviebacklog.core.util.ThemePreferenceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class ThemeViewModel @Inject constructor(
    private val themeRepo: ThemePreferenceRepository
) : ViewModel() {

    private val _isDarkTheme = MutableStateFlow(themeRepo.isDarkTheme())
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    fun setDarkTheme(isDark: Boolean) {
        themeRepo.setDarkTheme(isDark)
        _isDarkTheme.value = isDark
    }
}
