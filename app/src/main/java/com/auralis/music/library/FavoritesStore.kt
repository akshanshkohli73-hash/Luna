package com.auralis.music.library

import android.content.Context

/** Device-local liked-track state. The returned set is copied to avoid mutating SharedPreferences data. */
class FavoritesStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun readIds(): Set<Long> = preferences.getStringSet(KEY, emptySet())
        .orEmpty()
        .mapNotNull { value -> value.toLongOrNull() }
        .toSet()

    fun writeIds(ids: Set<Long>) {
        preferences.edit().putStringSet(KEY, ids.map(Long::toString).toSet()).apply()
    }

    private companion object {
        const val FILE_NAME = "auralis_library"
        const val KEY = "liked_track_ids"
    }
}

object FavoritePolicy {
    fun toggle(current: Set<Long>, id: Long): Set<Long> =
        if (id in current) current - id else current + id
}
