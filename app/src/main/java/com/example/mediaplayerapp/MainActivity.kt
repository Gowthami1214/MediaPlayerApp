package com.example.mediaplayerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mediaplayerapp.ui.navigation.Screen
import com.example.mediaplayerapp.ui.screens.home.HomeScreen
import com.example.mediaplayerapp.ui.screens.player.NowPlayingScreen
import com.example.mediaplayerapp.ui.screens.splash.SplashScreen
import com.example.mediaplayerapp.ui.theme.MediaPlayerAppTheme
import com.example.mediaplayerapp.ui.viewmodel.MusicViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val musicViewModel: MusicViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()
        
        setContent {
            MediaPlayerAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Splash.route
                    ) {
                        // Splash Screen
                        composable(route = Screen.Splash.route) {
                            SplashScreen(navController = navController)
                        }

                        // Home Shell Screen (Dashboard + Songs + Favorites + Settings)
                        composable(
                            route = Screen.Home.route,
                            enterTransition = {
                                slideIntoContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Left,
                                    animationSpec = tween(400)
                                )
                            },
                            exitTransition = {
                                slideOutOfContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Right,
                                    animationSpec = tween(400)
                                )
                            }
                        ) {
                            HomeScreen(navController = navController, viewModel = musicViewModel)
                        }

                        // Detailed Now Playing Player Screen (Slide up sheet style)
                        composable(
                            route = Screen.NowPlaying.route,
                            enterTransition = {
                                slideIntoContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Up,
                                    animationSpec = tween(450)
                                )
                            },
                            exitTransition = {
                                slideOutOfContainer(
                                    AnimatedContentTransitionScope.SlideDirection.Down,
                                    animationSpec = tween(450)
                                )
                            }
                        ) {
                            NowPlayingScreen(navController = navController, viewModel = musicViewModel)
                        }
                    }
                }
            }
        }
    }
}