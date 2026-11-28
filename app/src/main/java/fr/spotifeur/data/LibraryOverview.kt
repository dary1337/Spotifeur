package fr.spotifeur.data

/** Spotify's "All" view of the library: pins first in their own order, then the rest, most recently added first. */
internal fun libraryOverview(
    pins: List<Music>,
    items: List<Music>,
    addedAtMs: Map<String, Long>,
    order: (List<Music>) -> List<Music> = { it },
): List<Music> {
    val pinned = pins.mapTo(HashSet(), Music::id)
    val rest = items.asSequence().filterNot { it.id in pinned }.distinctBy(Music::id).toList()
        .sortedByDescending { addedAtMs[it.id] ?: 0L }
    return pins.distinctBy(Music::id) + order(rest)
}
