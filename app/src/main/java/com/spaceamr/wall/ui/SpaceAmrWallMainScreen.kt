package com.spaceamr.wall.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.spaceamr.wall.ui.components.GlassBottomBar
import com.spaceamr.wall.ui.navigation.NavGraph
import com.spaceamr.wall.ui.navigation.Screen

@Composable
fun SpaceAmrWallMainScreen(
    deepLinkWallpaperId: String? = null
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Home.route

    // Handle deep-link from notification
    LaunchedEffect(deepLinkWallpaperId) {
        if (!deepLinkWallpaperId.isNullOrBlank()) {
            // Navigate to wallpaper preview after a small delay for NavHost to initialize
            navController.navigate(Screen.Preview.createRoute(deepLinkWallpaperId)) {
                popUpTo(Screen.Home.route) { inclusive = false }
                launchSingleTop = true
            }
        }
    }

    // Hide bottom bar on preview and category detail screens
    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Categories.route,
        Screen.Favorites.route,
        Screen.Settings.route
    )

    Box(modifier = Modifier.fillMaxSize()) {
        NavGraph(navController = navController)

        if (showBottomBar) {
            GlassBottomBar(
                currentRoute = currentRoute,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
