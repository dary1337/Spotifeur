package fr.spotifeur.playback

import fr.spotifeur.data.Music
import fr.spotifeur.data.MusicKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PlaybackMemoryTest {
    private val savedAt = 1_800_000_000_000
    private val tracks = listOf(
        Music("spotify:track:0000000000000000000001", "One", "Artist", MusicKind.Track, imageUrl = "https://i.scdn.co/image/a"),
        Music("ytm:track:abc", "Two", "Other", MusicKind.Track, durationMs = 180_000),
    )

    @Test
    fun theContextTrackAndPositionSurviveTheRoundTrip() {
        val saved = SavedPlayback(tracks, 1, 42_500, "Liked songs", savedAt)
        val restored = decodeSavedPlayback(encodeSavedPlayback(saved), savedAt + 1_000)!!
        assertEquals(saved.tracks.map(Music::id), restored.tracks.map(Music::id))
        assertEquals(1, restored.index)
        assertEquals(42_500, restored.positionMs)
        assertEquals("Liked songs", restored.contextName)
        assertEquals(180_000, restored.tracks[1].durationMs)
    }

    @Test
    fun theSavedPlayerLastsOneHour() {
        val encoded = encodeSavedPlayback(SavedPlayback(tracks, 0, 0, "", savedAt))
        assertNotNull(decodeSavedPlayback(encoded, savedAt + SAVED_PLAYBACK_LIFETIME_MS))
        assertNull(decodeSavedPlayback(encoded, savedAt + SAVED_PLAYBACK_LIFETIME_MS + 1))
        assertNull(decodeSavedPlayback(encoded, savedAt - 1))
    }

    @Test
    fun anIndexOutsideTheContextOrABrokenFileRestoresNothing() {
        assertNull(decodeSavedPlayback(encodeSavedPlayback(SavedPlayback(tracks, 5, 0, "", savedAt)), savedAt))
        assertNull(decodeSavedPlayback("{ not json", savedAt))
    }
}
