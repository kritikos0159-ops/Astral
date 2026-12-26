package com.music.spotui.data.relink

import com.music.spotui.data.api.Response
import com.music.spotui.data.entity.SongsModel
import com.music.spotui.di.Graph
import kotlinx.coroutines.flow.first

/**
 * When a track is not playable here, finds another recording of the same song.
 * Same idea as SpotMusic's relink: linked_from and a title+artist search, never
 * a guess from the title alone.
 */
object Relink {
    private val cache = java.util.Collections.synchronizedMap(
        object : java.util.LinkedHashMap<String, String>(64, 0.75f, true) {
            override fun removeEldestEntry(e: MutableMap.MutableEntry<String, String>?) = size > 200
        },
    )

    /** A playable track id for [original], or null when nothing else will do. */
    suspend fun alternative(original: SongsModel): SongsModel? {
        if (original.spotifyTrackId.isBlank()) return null
        cache[original.spotifyTrackId]?.let { id ->
            return original.copy(spotifyTrackId = id, url = "spotify:track:$id")
        }
        val query = "${original.title} ${original.singer}".trim()
        if (query.isBlank()) return null
        val found = runCatching {
            Graph.api.searchTracks(query).first { it !is Response.Loading }
        }.getOrNull()
        val list = (found as? Response.Success)?.data.orEmpty()
        val match = list.firstOrNull { candidate ->
            candidate.spotifyTrackId.isNotBlank() &&
                candidate.spotifyTrackId != original.spotifyTrackId &&
                candidate.playable &&
                sameSong(original, candidate)
        } ?: return null
        cache[original.spotifyTrackId] = match.spotifyTrackId
        return match
    }

    private fun sameSong(a: SongsModel, b: SongsModel): Boolean {
        val at = a.title.lowercase().substringBefore(" - ").substringBefore(" (").trim()
        val bt = b.title.lowercase().substringBefore(" - ").substringBefore(" (").trim()
        if (at != bt) return false
        val as_ = a.singer.lowercase().substringBefore(",").trim()
        val bs = b.singer.lowercase().substringBefore(",").trim()
        return as_.isBlank() || bs.isBlank() || as_ == bs || as_ in bs || bs in as_
    }
}
