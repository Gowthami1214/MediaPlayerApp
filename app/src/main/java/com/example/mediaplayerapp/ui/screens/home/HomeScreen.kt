package com.example.mediaplayerapp.ui.screens.home

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mediaplayerapp.ui.components.MiniPlayer
import com.example.mediaplayerapp.ui.navigation.Screen
import com.example.mediaplayerapp.ui.screens.favorites.FavoritesTab
import com.example.mediaplayerapp.ui.screens.settings.SettingsTab
import com.example.mediaplayerapp.ui.screens.songs.SongsTab
import com.example.mediaplayerapp.ui.theme.DarkBgStart
import com.example.mediaplayerapp.ui.theme.DarkBgEnd
import com.example.mediaplayerapp.ui.theme.LightBgStart
import com.example.mediaplayerapp.ui.theme.LightBgEnd
import com.example.mediaplayerapp.ui.viewmodel.MusicViewModel
import com.example.mediaplayerapp.ui.viewmodel.SongsUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: MusicViewModel
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }

    // Read UI States from ViewModel
    val songsState by viewModel.songsState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val currentSong by viewModel.currentPlayingSong.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val progress by viewModel.playbackProgress.collectAsState()
    val duration by viewModel.playbackDuration.collectAsState()
    val favoriteSongs by viewModel.favoriteSongs.collectAsState()
    val recentSongs by viewModel.recentSongs.collectAsState()
    
    // Theme selection
    val isDarkModePref by viewModel.isDarkMode.collectAsState()
    val isDarkSystem = isSystemInDarkTheme()
    val isDark = isDarkModePref ?: isDarkSystem

    // Permission handling
    var hasStoragePermission by remember { mutableStateOf(false) }

    val permissionToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.POST_NOTIFICATIONS)
    } else {
        arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.entries.all { it.value }
        hasStoragePermission = granted
        viewModel.loadSongs()
    }

    // Trigger permission request on start
    LaunchedEffect(key1 = true) {
        launcher.launch(permissionToRequest)
    }

    // Background gradient brush
    val backgroundBrush = if (isDark) {
        Brush.verticalGradient(colors = listOf(DarkBgStart, Color(0xFF0F172A)))
    } else {
        Brush.verticalGradient(colors = listOf(LightBgStart, LightBgEnd))
    }

    Scaffold(
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Transparent)
            ) {
                // Mini Player floats above bottom bar if a song is loaded
                AnimatedVisibility(
                    visible = currentSong != null,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    MiniPlayer(
                        currentSong = currentSong,
                        isPlaying = isPlaying,
                        progress = progress,
                        duration = duration,
                        onPlayPauseClick = { viewModel.togglePlayPause() },
                        onNextClick = { viewModel.skipToNext() },
                        onClick = { navController.navigate(Screen.NowPlaying.route) }
                    )
                }

                // Beautiful custom glassmorphic bottom bar
                NavigationBar(
                    containerColor = Color.Transparent,
                    tonalElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(
                            width = 1.dp,
                            color = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .background(
                            brush = Brush.verticalGradient(
                                colors = if (isDark) {
                                    listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.03f))
                                } else {
                                    listOf(Color.Black.copy(alpha = 0.04f), Color.Black.copy(alpha = 0.01f))
                                }
                            )
                        )
                ) {
                    // Home Tab
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            unselectedTextColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        )
                    )

                    // Songs/Library Tab
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.MusicNote, contentDescription = "Songs") },
                        label = { Text("Songs", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.secondary,
                            selectedTextColor = MaterialTheme.colorScheme.secondary,
                            unselectedIconColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            unselectedTextColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            indicatorColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                        )
                    )

                    // Favorites Tab
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.Favorite, contentDescription = "Favorites") },
                        label = { Text("Favorites", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.tertiary,
                            selectedTextColor = MaterialTheme.colorScheme.tertiary,
                            unselectedIconColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            unselectedTextColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            indicatorColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                        )
                    )

                    // Settings Tab
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text("Settings", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            unselectedTextColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        },
        containerColor = Color.Transparent,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> DashboardTab(
                    recentSongs = recentSongs,
                    favoriteSongs = favoriteSongs,
                    allSongs = if (songsState is SongsUiState.Success) (songsState as SongsUiState.Success).songs else emptyList(),
                    onSongClick = { song, list -> viewModel.playSong(song, list) },
                    onNavigateToTab = { selectedTab = it }
                )
                1 -> SongsTab(
                    uiState = songsState,
                    searchQuery = searchQuery,
                    currentPlayingSong = currentSong,
                    isPlaying = isPlaying,
                    onSearchQueryChange = { viewModel.searchSongs(it) },
                    onSongClick = { song, list -> viewModel.playSong(song, list) },
                    onFavoriteToggle = { viewModel.toggleFavorite(it) }
                )
                2 -> FavoritesTab(
                    favoriteSongs = favoriteSongs,
                    currentPlayingSong = currentSong,
                    isPlaying = isPlaying,
                    onSongClick = { song, list -> viewModel.playSong(song, list) },
                    onFavoriteToggle = { viewModel.toggleFavorite(it) }
                )
                3 -> SettingsTab(
                    isDarkMode = isDark,
                    onDarkModeToggle = { viewModel.toggleDarkMode(it) }
                )
            }
        }
    }
}
