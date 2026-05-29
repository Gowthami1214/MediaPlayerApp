package com.example.mediaplayerapp.data.repository

import com.example.mediaplayerapp.data.local.contentresolver.MediaStoreScanner
import com.example.mediaplayerapp.data.local.db.FavoriteEntity
import com.example.mediaplayerapp.data.local.db.MusicDao
import com.example.mediaplayerapp.data.local.db.RecentEntity
import com.example.mediaplayerapp.domain.model.Song
import com.example.mediaplayerapp.domain.repository.MusicRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class MusicRepositoryImpl(
    private val musicDao: MusicDao,
    private val mediaStoreScanner: MediaStoreScanner
) : MusicRepository {

    private var cachedSongs = emptyList<Song>()

    override fun getAllSongs(): List<Song> {
        // Query local storage (or get fallback dummy list if empty)
        val songs = mediaStoreScanner.scanAudioFiles()
        cachedSongs = songs
        return songs
    }

    override fun getFavorites(): Flow<List<Song>> {
        return musicDao.getFavorites().map { favoriteEntities ->
            favoriteEntities.map { entity ->
                Song(
                    id = entity.id,
                    title = entity.title,
                    artist = entity.artist,
                    data = entity.data,
                    duration = entity.duration,
                    artworkUri = entity.artworkUri,
                    isFavorite = true
                )
            }
        }
    }

    override suspend fun addFavorite(song: Song) {
        musicDao.insertFavorite(
            FavoriteEntity(
                id = song.id,
                title = song.title,
                artist = song.artist,
                data = song.data,
                duration = song.duration,
                artworkUri = song.artworkUri
            )
        )
    }

    override suspend fun removeFavorite(song: Song) {
        musicDao.deleteFavorite(
            FavoriteEntity(
                id = song.id,
                title = song.title,
                artist = song.artist,
                data = song.data,
                duration = song.duration,
                artworkUri = song.artworkUri
            )
        )
    }

    override fun isFavorite(songId: Long): Flow<Boolean> {
        return musicDao.isFavorite(songId)
    }

    override fun getRecentHistory(): Flow<List<Song>> {
        // Combine recent history with favorites flow to resolve `isFavorite` state dynamically
        return combine(
            musicDao.getRecentHistory(),
            musicDao.getFavorites()
        ) { recents, favorites ->
            val favoriteIds = favorites.map { it.id }.toSet()
            recents.map { entity ->
                Song(
                    id = entity.id,
                    title = entity.title,
                    artist = entity.artist,
                    data = entity.data,
                    duration = entity.duration,
                    artworkUri = entity.artworkUri,
                    isFavorite = favoriteIds.contains(entity.id)
                )
            }
        }
    }

    override suspend fun addToRecent(song: Song) {
        // Remove existing from history if present, to bubble it up
        musicDao.deleteRecentById(song.id)
        musicDao.insertRecent(
            RecentEntity(
                id = song.id,
                title = song.title,
                artist = song.artist,
                data = song.data,
                duration = song.duration,
                artworkUri = song.artworkUri,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    override suspend fun clearRecentHistory() {
        musicDao.clearHistory()
    }
}
