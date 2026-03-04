package com.spaceamr.wall.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.spaceamr.wall.ui.screens.CategoriesScreen
import com.spaceamr.wall.ui.screens.CategoryDetailScreen
import com.spaceamr.wall.ui.screens.ContactUsScreen
import com.spaceamr.wall.ui.screens.FavoritesScreen
import com.spaceamr.wall.ui.screens.HomeScreen
import com.spaceamr.wall.ui.screens.PrivacyPolicyScreen
import com.spaceamr.wall.ui.screens.SettingsScreen
import com.spaceamr.wall.ui.screens.SocialLinksScreen
import com.spaceamr.wall.ui.screens.SplashScreen
import com.spaceamr.wall.ui.screens.TermsOfUseScreen
import com.spaceamr.wall.ui.screens.WallpaperPreviewScreen
import com.spaceamr.wall.ui.viewmodel.HomeViewModel

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = { fadeIn(tween(300)) },
        exitTransition = { fadeOut(tween(300)) },
        popEnterTransition = { fadeIn(tween(300)) },
        popExitTransition = { fadeOut(tween(300)) }
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onWallpaperClick = { wallpaperId ->
                    navController.navigate(Screen.Preview.createRoute(wallpaperId))
                }
            )
        }

        composable(Screen.Categories.route) {
            CategoriesScreen(
                onCategoryClick = { categoryName ->
                    navController.navigate(Screen.CategoryDetail.createRoute(categoryName))
                }
            )
        }

        composable(
            route = Screen.CategoryDetail.route,
            arguments = listOf(navArgument("categoryName") { type = NavType.StringType }),
            enterTransition = { slideInHorizontally(tween(300)) { it } + fadeIn(tween(300)) },
            popExitTransition = { slideOutHorizontally(tween(300)) { it } + fadeOut(tween(300)) }
        ) { backStackEntry ->
            val categoryName = backStackEntry.arguments?.getString("categoryName") ?: ""
            CategoryDetailScreen(
                categoryName = categoryName,
                onWallpaperClick = { wallpaperId ->
                    navController.navigate(Screen.Preview.createRoute(wallpaperId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Preview.route,
            arguments = listOf(navArgument("wallpaperId") { type = NavType.StringType }),
            enterTransition = { fadeIn(tween(400)) },
            exitTransition = { fadeOut(tween(400)) },
            popEnterTransition = { fadeIn(tween(400)) },
            popExitTransition = { fadeOut(tween(400)) }
        ) { backStackEntry ->
            val wallpaperId = backStackEntry.arguments?.getString("wallpaperId") ?: ""
            val homeViewModel: HomeViewModel = hiltViewModel()
            val wallpaper = remember(wallpaperId) {
                homeViewModel.getAllCategories()
                    .flatMap { it.wallpapers }
                    .find { it.id == wallpaperId }
            }

            wallpaper?.let {
                WallpaperPreviewScreen(
                    wallpaper = it,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.Favorites.route) {
            FavoritesScreen(
                onWallpaperClick = { wallpaperId ->
                    navController.navigate(Screen.Preview.createRoute(wallpaperId))
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateToPrivacyPolicy = {
                    navController.navigate(Screen.PrivacyPolicy.route)
                },
                onNavigateToTermsOfUse = {
                    navController.navigate(Screen.TermsOfUse.route)
                },
                onNavigateToContactUs = {
                    navController.navigate(Screen.ContactUs.route)
                },
                onNavigateToSocialLinks = {
                    navController.navigate(Screen.SocialLinks.route)
                }
            )
        }

        composable(
            route = Screen.PrivacyPolicy.route,
            enterTransition = { slideInHorizontally(tween(300)) { it } + fadeIn(tween(300)) },
            popExitTransition = { slideOutHorizontally(tween(300)) { it } + fadeOut(tween(300)) }
        ) {
            PrivacyPolicyScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = Screen.TermsOfUse.route,
            enterTransition = { slideInHorizontally(tween(300)) { it } + fadeIn(tween(300)) },
            popExitTransition = { slideOutHorizontally(tween(300)) { it } + fadeOut(tween(300)) }
        ) {
            TermsOfUseScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = Screen.ContactUs.route,
            enterTransition = { slideInHorizontally(tween(300)) { it } + fadeIn(tween(300)) },
            popExitTransition = { slideOutHorizontally(tween(300)) { it } + fadeOut(tween(300)) }
        ) {
            ContactUsScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = Screen.SocialLinks.route,
            enterTransition = { slideInHorizontally(tween(300)) { it } + fadeIn(tween(300)) },
            popExitTransition = { slideOutHorizontally(tween(300)) { it } + fadeOut(tween(300)) }
        ) {
            SocialLinksScreen(onBack = { navController.popBackStack() })
        }
    }
}

