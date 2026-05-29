package com.example.mediaplayerapp.data.local.contentresolver

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import com.example.mediaplayerapp.domain.model.Song

class MediaStoreScanner(private val context: Context) {

    fun scanAudioFiles(): List<Song> {
        val songsList = mutableListOf<Song>()
        val uri: Uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID
        )

        // Select only music files
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

        try {
            context.contentResolver.query(
                uri,
                projection,
                selection,
                null,
                sortOrder
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
                val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val title = cursor.getString(titleColumn) ?: "Unknown Song"
                    val artist = cursor.getString(artistColumn) ?: "Unknown Artist"
                    val data = cursor.getString(dataColumn) ?: ""
                    val duration = cursor.getLong(durationColumn)
                    val albumId = cursor.getLong(albumIdColumn)

                    // Get artwork URI
                    val artworkUri = ContentUris.withAppendedId(
                        Uri.parse("content://media/external/audio/albumart"),
                        albumId
                    ).toString()

                    // Only add if path exists
                    if (data.isNotEmpty()) {
                        songsList.add(
                            Song(
                                id = id,
                                title = title,
                                artist = artist,
                                data = data,
                                duration = duration,
                                artworkUri = artworkUri
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("MediaStoreScanner", "Error scanning media files", e)
        }

        if (songsList.isEmpty()) {
            Log.d("MediaStoreScanner", "No local songs found, generating high-quality online stream dummy list.")
            return getDummySongs()
        }

        return songsList
    }

    private fun getDummySongs(): List<Song> {
        return listOf(
            Song(
                id = -1L,
                title = "Electro Odyssey",
                artist = "SoundHelix",
                data = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
                duration = 372000L, // 6:12
                artworkUri = "https://picsum.photos/id/101/600/600"
            ),
            Song(
                id = -2L,
                title = "Neon Horizon",
                artist = "SoundHelix",
                data = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
                duration = 423000L, // 7:03
                artworkUri = "https://picsum.photos/id/102/600/600"
            ),
            Song(
                id = -3L,
                title = "Cyber Pulse",
                artist = "SoundHelix",
                data = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
                duration = 302000L, // 5:02
                artworkUri = "https://picsum.photos/id/103/600/600"
            ),
            Song(
                id = -4L,
                title = "Deep Space Chill",
                artist = "SoundHelix",
                data = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
                duration = 318000L, // 5:18
                artworkUri = "https://picsum.photos/id/104/600/600"
            ),
            Song(
                id = -5L,
                title = "Retro Wave",
                artist = "SoundHelix",
                data = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3",
                duration = 384000L, // 6:24
                artworkUri = "https://picsum.photos/id/106/600/600"
            ),
            Song(
                id = -6L,
                title = "Synthpop Beats",
                artist = "SoundHelix",
                data = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-12.mp3",
                duration = 445000L, // 7:25
                artworkUri = "https://picsum.photos/id/107/600/600"
            ),
            Song(
                id = -7L,
                title = "Future Waves",
                artist = "SoundHelix",
                data = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-14.mp3",
                duration = 398000L, // 6:38
                artworkUri = "https://picsum.photos/id/108/600/600"
            )
        )
    }
}
