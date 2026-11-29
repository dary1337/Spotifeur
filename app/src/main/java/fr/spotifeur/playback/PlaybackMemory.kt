package fr.spotifeur.playback

import android.content.Context
import fr.spotifeur.data.Music
import fr.spotifeur.data.decodePins
import fr.spotifeur.data.encodePins
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException

/** What was playing when the process ended: a new process starts from it, paused, for an hour. */
internal data class SavedPlayback(
    val tracks: List<Music>, val index: Int, val positionMs: Long, val contextName: String,
    val savedAtMs: Long = System.currentTimeMillis(),
)

internal const val SAVED_PLAYBACK_LIFETIME_MS = 60 * 60 * 1000L

internal class PlaybackMemory(context: Context) {
    private val file = File(context.applicationContext.noBackupFilesDir, "last_playback.json")

    fun load(): SavedPlayback? = try {
        if (!file.exists()) null else decodeSavedPlayback(file.readText(), System.currentTimeMillis())
    } catch (_: IOException) { null }

    fun save(saved: SavedPlayback?) {
        try {
            if (saved == null || saved.tracks.isEmpty()) { file.delete(); return }
            val temporary = File(file.path + ".tmp")
            temporary.writeText(encodeSavedPlayback(saved))
            if (!temporary.renameTo(file)) temporary.delete()
        } catch (_: IOException) { /* The next change writes it again. */ }
    }
}

internal fun encodeSavedPlayback(saved: SavedPlayback): String = JSONObject()
    .put("tracks", JSONArray(encodePins(saved.tracks)))
    .put("index", saved.index)
    .put("positionMs", saved.positionMs)
    .put("contextName", saved.contextName)
    .put("savedAtMs", saved.savedAtMs)
    .toString()

internal fun decodeSavedPlayback(text: String, nowMs: Long): SavedPlayback? = try {
    val json = JSONObject(text)
    val savedAt = json.getLong("savedAtMs")
    val tracks = decodePins(json.getJSONArray("tracks").toString())
    val index = json.getInt("index")
    if (nowMs - savedAt !in 0..SAVED_PLAYBACK_LIFETIME_MS || index !in tracks.indices) null
    else SavedPlayback(tracks, index, json.optLong("positionMs").coerceAtLeast(0), json.optString("contextName"), savedAt)
} catch (_: org.json.JSONException) { null }
