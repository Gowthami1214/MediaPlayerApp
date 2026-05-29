package com.example.mediaplayerapp.domain.repository

import com.example.mediaplayerapp.domain.model.Song
import kotlinx.coroutines.flow.Flow

interface MusicRepository {
    fun getAllSongs(): List<Song>
    
    fun getFavorites(): Flow<List<Song>>
    suspend fun addFavorite(song: Song)
    suspend fun removeFavorite(song: Song)
    fun isFavorite(songId: Long): Flow<Boolean>

    fun getRecentHistory(): Flow<List<Song>>
    suspend fun addToRecent(song: Song)
    suspend fun clearRecentHistory()
}
