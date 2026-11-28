package fr.spotifeur.data

import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryOverviewTest {
    private fun item(id: String, kind: MusicKind = MusicKind.Playlist) = Music(id, id, "", kind)

    @Test
    fun pinsLeadInTheirOwnOrderAndAreNotRepeated() {
        val pins = listOf(item("b"), item("a"))
        val items = listOf(item("a"), item("c"), item("b"))
        val result = libraryOverview(pins, items, mapOf("a" to 3L, "b" to 2L, "c" to 1L))
        assertEquals(listOf("b", "a", "c"), result.map(Music::id))
    }

    @Test
    fun theRestIsNewestFirstAcrossKindsWithUndatedItemsLastInTheirOrder() {
        val items = listOf(
            item("old", MusicKind.Album), item("undated1"), item("new", MusicKind.Artist),
            item("undated2"), item("mid"),
        )
        val dates = mapOf("old" to 10L, "new" to 30L, "mid" to 20L)
        val result = libraryOverview(emptyList(), items, dates)
        assertEquals(listOf("new", "mid", "old", "undated1", "undated2"), result.map(Music::id))
    }

    @Test
    fun aCustomOrderOnlyAppliesBelowThePins() {
        val result = libraryOverview(listOf(item("z")), listOf(item("y"), item("x")), emptyMap()) { rest -> rest.sortedBy(Music::title) }
        assertEquals(listOf("z", "x", "y"), result.map(Music::id))
    }

    @Test
    fun duplicatesFromSeveralSourcesAppearOnce() {
        val result = libraryOverview(emptyList(), listOf(item("a"), item("a"), item("b")), mapOf("b" to 1L))
        assertEquals(listOf("b", "a"), result.map(Music::id))
    }
}
