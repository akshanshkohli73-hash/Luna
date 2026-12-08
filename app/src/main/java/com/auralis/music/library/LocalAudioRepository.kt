package com.auralis.music.library

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore

/** Reads only audio rows Android has exposed to this app; no files are copied or uploaded. */
class LocalAudioRepository(private val context: Context) {
    fun readTracks(): List<LocalTrack> {
        val collection = if (android.os.Build.VERSION.SDK_INT >= 29) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
        val result = mutableListOf<LocalTrack>()
        context.contentResolver.query(collection, projection, selection, null, sortOrder)?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val title = cursor.getString(titleColumn)?.takeIf(String::isNotBlank) ?: "Untitled audio"
                val artist = cursor.getString(artistColumn)?.takeIf(String::isNotBlank) ?: "Unknown artist"
                val album = cursor.getString(albumColumn)?.takeIf(String::isNotBlank) ?: "Unknown album"
                val duration = cursor.getLong(durationColumn).coerceAtLeast(0L)
                result += LocalTrack(
                    id = id,
                    title = title,
                    artist = artist,
                    album = album,
                    durationMs = duration,
                    uri = ContentUris.withAppendedId(collection, id),
                )
            }
        }
        return result
    }
}
