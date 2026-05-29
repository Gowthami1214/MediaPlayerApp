package com.example.mediaplayerapp.ui.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.mediaplayerapp.data.local.preferences.DataStoreManager
import com.example.mediaplayerapp.domain.model.Song
import com.example.mediaplayerapp.domain.repository.MusicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MusicViewModel @Inject constructor(
    private val repository: MusicRepository,
    private val dataStoreManager: DataStoreManager,
    private val player: ExoPlayer
) : ViewModel() {

    // Theme Preference
    val isDarkMode: StateFlow<Boolean?> = dataStoreManager.isDarkMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Songs List State
    private val _songsState = MutableStateFlow<SongsUiState>(SongsUiState.Loading)
    val songsState: StateFlow<SongsUiState> = _songsState.asStateFlow()

    private var originalSongsList = emptyList<Song>()
    
    // Search and Filtering State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Playlist Queue
    private var currentPlaylist = emptyList<Song>()

    // Current Playing Song State
    private val _currentPlayingSong = MutableStateFlow<Song?>(null)
    val currentPlayingSong: StateFlow<Song?> = _currentPlayingSong.asStateFlow()

    // Favorites & History from DB
    val favoriteSongs: StateFlow<List<Song>> = repository.getFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentSongs: StateFlow<List<Song>> = repository.getRecentHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Player Playback States
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playbackProgress = MutableStateFlow(0L)
    val playbackProgress: StateFlow<Long> = _playbackProgress.asStateFlow()

    private val _playbackDuration = MutableStateFlow(0L)
    val playbackDuration: StateFlow<Long> = _playbackDuration.asStateFlow()

    private val _shuffleEnabled = MutableStateFlow(false)
    val shuffleEnabled: StateFlow<Boolean> = _shuffleEnabled.asStateFlow()

    private val _repeatMode = MutableStateFlow(0) // 0 = Off, 1 = One, 2 = All
    val repeatMode: StateFlow<Int> = _repeatMode.asStateFlow()

    private var progressCollectorJob: Job? = null

    init {
        setupPlayerListener()
        loadPreferences()
        loadSongs()
    }

    private fun setupPlayerListener() {
        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                super.onPlaybackStateChanged(playbackState)
                when (playbackState) {
                    Player.STATE_READY -> {
                        _playbackDuration.value = player.duration.coerceAtLeast(0L)
                        updateCurrentSongFromMediaItem(player.currentMediaItem)
                    }
                    Player.STATE_ENDED -> {
                        // Media3 auto handles next in playlist based on repeat mode
                    }
                    else -> {}
                }
            }

            override fun onIsPlayingChanged(isPlayingChanged: Boolean) {
                super.onIsPlayingChanged(isPlayingChanged)
                _isPlaying.value = isPlayingChanged
                if (isPlayingChanged) {
                    startProgressCollector()
                } else {
                    stopProgressCollector()
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                super.onMediaItemTransition(mediaItem, reason)
                updateCurrentSongFromMediaItem(mediaItem)
            }
        })
    }

    private fun updateCurrentSongFromMediaItem(mediaItem: MediaItem?) {
        val mediaId = mediaItem?.mediaId?.toLongOrNull() ?: return
        val matchingSong = originalSongsList.find { it.id == mediaId } 
            ?: currentPlaylist.find { it.id == mediaId }
            ?: return
        
        if (_currentPlayingSong.value?.id != matchingSong.id) {
            _currentPlayingSong.value = matchingSong
            // Save to recent history in database
            viewModelScope.launch {
                repository.addToRecent(matchingSong)
            }
        }
    }

    private fun loadPreferences() {
        viewModelScope.launch {
            dataStoreManager.shuffleEnabled.collectLatest { enabled ->
                _shuffleEnabled.value = enabled
                player.shuffleModeEnabled = enabled
            }
        }
        viewModelScope.launch {
            dataStoreManager.repeatMode.collectLatest { mode ->
                _repeatMode.value = mode
                player.repeatMode = when (mode) {
                    1 -> Player.REPEAT_MODE_ONE
                    2 -> Player.REPEAT_MODE_ALL
                    else -> Player.REPEAT_MODE_OFF
                }
            }
        }
    }

    fun loadSongs() {
        _songsState.value = SongsUiState.Loading
        viewModelScope.launch {
            try {
                // Scans media store or falls back to dummy streams
                val songs = repository.getAllSongs()
                originalSongsList = songs
                _songsState.value = SongsUiState.Success(songs)
            } catch (e: Exception) {
                _songsState.value = SongsUiState.Error("Failed to query audio storage: ${e.localizedMessage}")
            }
        }
    }

    fun searchSongs(query: String) {
        _searchQuery.value = query
        val currentState = _songsState.value
        if (currentState is SongsUiState.Success) {
            val filtered = if (query.trim().isEmpty()) {
                originalSongsList
            } else {
                originalSongsList.filter {
                    it.title.contains(query, ignoreCase = true) ||
                    it.artist.contains(query, ignoreCase = true)
                }
            }
            _songsState.value = SongsUiState.Success(filtered, query)
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            dataStoreManager.setDarkMode(enabled)
        }
    }

    // Playback Operations
    fun playSong(song: Song, playlist: List<Song>) {
        currentPlaylist = playlist.ifEmpty { listOf(song) }
        
        // Populate media items in ExoPlayer
        player.clearMediaItems()
        val mediaItems = currentPlaylist.map { playlistSong ->
            MediaItem.Builder()
                .setMediaId(playlistSong.id.toString())
                .setUri(playlistSong.data)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(playlistSong.title)
                        .setArtist(playlistSong.artist)
                        .setArtworkUri(playlistSong.artworkUri?.let { Uri.parse(it) })
                        .build()
                )
                .build()
        }
        player.addMediaItems(mediaItems)

        // Find track index
        val targetIndex = currentPlaylist.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
        player.seekTo(targetIndex, 0L)
        player.prepare()
        player.play()
        
        _currentPlayingSong.value = song
        
        viewModelScope.launch {
            repository.addToRecent(song)
        }
    }

    fun togglePlayPause() {
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_IDLE) {
                player.prepare()
            }
            player.play()
        }
    }

    fun skipToNext() {
        if (player.hasNextMediaItem()) {
            player.seekToNext()
        } else if (_repeatMode.value == 2 && currentPlaylist.isNotEmpty()) {
            // Repeat all, wrap around to first index
            player.seekTo(0, 0L)
        }
    }

    fun skipToPrevious() {
        if (player.hasPreviousMediaItem()) {
            player.seekToPrevious()
        }
    }

    fun seekTo(position: Long) {
        player.seekTo(position)
        _playbackProgress.value = position
    }

    fun toggleShuffle() {
        viewModelScope.launch {
            val nextShuffle = !_shuffleEnabled.value
            dataStoreManager.setShuffleEnabled(nextShuffle)
        }
    }

    fun toggleRepeat() {
        viewModelScope.launch {
            val nextMode = (_repeatMode.value + 1) % 3
            dataStoreManager.setRepeatMode(nextMode)
        }
    }

    fun toggleFavorite(song: Song) {
        viewModelScope.launch {
            val favorites = favoriteSongs.value
            val isFav = favorites.any { it.id == song.id }
            if (isFav) {
                repository.removeFavorite(song)
            } else {
                repository.addFavorite(song)
            }
            
            // Sync with current playing song state if needed
            if (_currentPlayingSong.value?.id == song.id) {
                _currentPlayingSong.value = _currentPlayingSong.value?.copy(isFavorite = !isFav)
            }
            
            // Sync with ui list state
            val currentState = _songsState.value
            if (currentState is SongsUiState.Success) {
                val updatedList = currentState.songs.map {
                    if (it.id == song.id) it.copy(isFavorite = !isFav) else it
                }
                _songsState.value = SongsUiState.Success(updatedList, currentState.query)
            }
        }
    }

    private fun startProgressCollector() {
        stopProgressCollector()
        progressCollectorJob = viewModelScope.launch {
            while (true) {
                _playbackProgress.value = player.currentPosition
                delay(500)
            }
        }
    }

    private fun stopProgressCollector() {
        progressCollectorJob?.cancel()
        progressCollectorJob = null
    }

    override fun onCleared() {
        stopProgressCollector()
        super.onCleared()
    }
}

sealed interface SongsUiState {
    object Loading : SongsUiState
    data class Success(val songs: List<Song>, val query: String = "") : SongsUiState
    data class Error(val message: String) : SongsUiState
}
