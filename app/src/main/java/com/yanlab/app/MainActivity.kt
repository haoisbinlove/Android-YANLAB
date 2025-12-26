package com.yanlab.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yanlab.app.data.local.preferences.PreferencesManager
import com.yanlab.app.presentation.common.theme.ThemeViewModel
import com.yanlab.app.presentation.common.wallpaper.WallpaperViewModel
import com.yanlab.app.presentation.navigation.NavigationGraph
import com.yanlab.app.presentation.navigation.Route
import com.yanlab.app.presentation.navigation.YANBottomNavigation
import com.yanlab.app.presentation.navigation.bottomNavItems
import com.yanlab.app.ui.theme.YANLABTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import timber.log.Timber

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val themeViewModel: ThemeViewModel by viewModels()
    private val wallpaperViewModel: WallpaperViewModel by viewModels()

    @Inject
    lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Timber.d("MainActivity Created")

        val startDestination = resolveStartDestination()

        enableEdgeToEdge()
        setContent {
            val themeMode by themeViewModel.themeMode.collectAsState()
            val darkMode by themeViewModel.darkMode.collectAsState()
            val wallpaperResId by wallpaperViewModel.wallpaperResId.collectAsState()
            val navController = rememberNavController()

            YANLABTheme(
                darkTheme = darkMode,
                themeMode = themeMode
            ) {
                val currentBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = currentBackStackEntry?.destination
                val showBottomBar = bottomNavItems.any { it.route == currentDestination?.route }

                Box(modifier = Modifier.fillMaxSize()) {
                    wallpaperResId?.let { resId ->
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
                            )
                    )

                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = Color.Transparent
                    ) {
                        Scaffold(
                            containerColor = Color.Transparent,
                            contentColor = MaterialTheme.colorScheme.onBackground,
                            bottomBar = {
                                if (showBottomBar) {
                                    YANBottomNavigation(
                                        currentDestination = currentDestination,
                                        onNavigate = { route ->
                                            navController.navigate(route) {
                                                popUpTo(navController.graph.startDestinationId) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                }
                            }
                        ) { innerPadding ->
                            NavigationGraph(
                                navController = navController,
                                modifier = Modifier.padding(innerPadding),
                                startDestination = startDestination,
                                wallpaperResId = wallpaperResId
                            )
                        }
                    }
                }
            }
        }
    }

    private fun resolveStartDestination(): String = runBlocking {
        val token = preferencesManager.authToken.first()
        if (token.isNullOrBlank()) return@runBlocking Route.Login.route

        val now = System.currentTimeMillis()
        val savedAt = preferencesManager.authTokenSavedAt.first()
        val effectiveSavedAt = if (savedAt <= 0L) {
            preferencesManager.setAuthTokenSavedAt(now)
            now
        } else {
            savedAt
        }

        val expired = now - effectiveSavedAt > AUTH_VALIDITY_MILLIS
        if (expired) {
            preferencesManager.clearAuthToken()
            Route.Login.route
        } else {
            Route.Study.route
        }
    }

    private companion object {
        private const val AUTH_VALIDITY_MILLIS = 30L * 24 * 60 * 60 * 1000
    }
}
