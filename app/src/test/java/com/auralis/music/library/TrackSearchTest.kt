package com.auralis.music.library

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackSearchTest {
    @Test
    fun emptyQueryMatchesAllLibraryEntries() {
        assertTrue(TrackSearch.matches("Blue Hour", "Ari", "Night Drive", "  "))
    }

    @Test
    fun queryMatchesAcrossTitleArtistAndAlbumCaseInsensitively() {
        assertTrue(TrackSearch.matches("Blue Hour", "Ari Lane", "Night Drive", "ARI night"))
    }

    @Test
    fun everyQueryTermMustMatch() {
        assertFalse(TrackSearch.matches("Blue Hour", "Ari Lane", "Night Drive", "blue ocean"))
    }
}
