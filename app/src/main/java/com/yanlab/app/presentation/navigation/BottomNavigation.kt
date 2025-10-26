package com.yanlab.app.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Study : BottomNavItem(
        route = Route.Study.route,
        title = "学习",
        icon = Icons.Default.School
    )

    object Plan : BottomNavItem(
        route = Route.Plan.route,
        title = "规划",
        icon = Icons.Default.CalendarToday
    )

    object Fun : BottomNavItem(
        route = Route.Fun.route,
        title = "娱乐",
        icon = Icons.Default.SportsEsports
    )

    object AI : BottomNavItem(
        route = Route.AI.route,
        title = "AI助手",
        icon = Icons.Default.SmartToy
    )

    object Settings : BottomNavItem(
        route = Route.Settings.route,
        title = "设置",
        icon = Icons.Default.Settings
    )
}

val bottomNavItems = listOf(
    BottomNavItem.Study,
    BottomNavItem.Plan,
    BottomNavItem.Fun,
    BottomNavItem.AI,
    BottomNavItem.Settings
)

@Composable
fun YANBottomNavigation(
    currentDestination: NavDestination?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentDestination?.hierarchy?.any {
                it.route == item.route
            } == true

            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.route) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title
                    )
                },
                label = {
                    Text(text = item.title)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}