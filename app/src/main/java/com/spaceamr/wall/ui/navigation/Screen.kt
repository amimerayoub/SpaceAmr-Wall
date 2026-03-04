package com.spaceamr.wall.ui.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Home : Screen("home")
    data object Categories : Screen("categories")
    data object CategoryDetail : Screen("category/{categoryName}") {
        fun createRoute(categoryName: String) = "category/$categoryName"
    }
    data object Preview : Screen("preview/{wallpaperId}") {
        fun createRoute(wallpaperId: String) = "preview/$wallpaperId"
    }
    data object Favorites : Screen("favorites")
    data object Settings : Screen("settings")
    data object PrivacyPolicy : Screen("privacy_policy")
    data object TermsOfUse : Screen("terms_of_use")
    data object ContactUs : Screen("contact_us")
    data object SocialLinks : Screen("social_links")
}
