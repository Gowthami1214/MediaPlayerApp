package com.example.mediaplayerapp.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object AllSongs : Screen("all_songs")
    object NowPlaying : Screen("now_playing")
    object Favorites : Screen("favorites")
    object Settings : Screen("settings")
}
