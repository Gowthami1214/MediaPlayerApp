package com.example.mediaplayerapp.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val artist: String,
    val data: String,
    val duration: Long,
    val artworkUri: String?
)

@Entity(tableName = "recent_history")
data class RecentEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val artist: String,
    val data: String,
    val duration: Long,
    val artworkUri: String?,
    val timestamp: Long
)

@Dao
interface MusicDao {
    // Favorites
    @Query("SELECT * FROM favorites")
    fun getFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Delete
    suspend fun deleteFavorite(favorite: FavoriteEntity)

    @Query("SELECT EXISTS(SELECT * FROM favorites WHERE id = :id)")
    fun isFavorite(id: Long): Flow<Boolean>

    // Recent History
    @Query("SELECT * FROM recent_history ORDER BY timestamp DESC LIMIT 30")
    fun getRecentHistory(): Flow<List<RecentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecent(recent: RecentEntity)

    @Query("DELETE FROM recent_history WHERE id = :id")
    suspend fun deleteRecentById(id: Long)

    @Query("DELETE FROM recent_history")
    suspend fun clearHistory()
}
