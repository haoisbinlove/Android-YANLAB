package com.yanlab.app.presentation.common.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yanlab.app.data.local.preferences.PreferencesManager
import com.yanlab.app.ui.theme.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ThemeViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _themeMode = MutableStateFlow(ThemeMode.PINK)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _darkMode = MutableStateFlow(false)
    val darkMode: StateFlow<Boolean> = _darkMode.asStateFlow()

    init {
        loadThemePreferences()
    }

    private fun loadThemePreferences() {
        viewModelScope.launch {
            preferencesManager.themeMode.collect { mode ->
                _themeMode.value = when (mode) {
                    "pink" -> ThemeMode.PINK
                    "yellow" -> ThemeMode.YELLOW
                    "blue" -> ThemeMode.BLUE
                    else -> ThemeMode.PINK
                }
            }
        }

        viewModelScope.launch {
            preferencesManager.darkMode.collect { enabled ->
                _darkMode.value = enabled
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            val modeString = when (mode) {
                ThemeMode.PINK -> "pink"
                ThemeMode.YELLOW -> "yellow"
                ThemeMode.BLUE -> "blue"
            }
            preferencesManager.setThemeMode(modeString)
            _themeMode.value = mode
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            val newValue = !_darkMode.value
            preferencesManager.setDarkMode(newValue)
            _darkMode.value = newValue
        }
    }
}