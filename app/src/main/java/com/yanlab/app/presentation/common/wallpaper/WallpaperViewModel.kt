package com.yanlab.app.presentation.common.wallpaper

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yanlab.app.R
import com.yanlab.app.data.local.preferences.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class WallpaperViewModel @Inject constructor(
    preferencesManager: PreferencesManager
) : ViewModel() {

    val wallpaperResId: StateFlow<Int?> =
        preferencesManager.entertainmentSelectedWallpaperResId
            .map { resId -> resId?.takeIf { it != 0 } ?: R.drawable.wallpaper_01 }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = R.drawable.wallpaper_01
            )
}
