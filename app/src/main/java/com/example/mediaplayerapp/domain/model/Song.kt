package com.example.mediaplayerapp.domain.model

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val data: String,
    val duration: Long,
    val artworkUri: String?,
    val isFavorite: Boolean = false
)
