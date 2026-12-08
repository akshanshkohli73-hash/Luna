package com.auralis.music.library

import org.junit.Assert.assertEquals
import org.junit.Test

class FavoritePolicyTest {
    @Test
    fun toggleAddsAndRemovesWithoutMutatingTheInputSet() {
        val original = setOf(12L)
        val added = FavoritePolicy.toggle(original, 34L)
        val removed = FavoritePolicy.toggle(added, 12L)

        assertEquals(setOf(12L, 34L), added)
        assertEquals(setOf(34L), removed)
        assertEquals(setOf(12L), original)
    }
}
