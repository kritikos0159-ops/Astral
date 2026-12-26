package com.music.spotui.data.import

import com.music.spotui.data.api.Response
import com.music.spotui.di.Graph
import kotlinx.coroutines.flow.first

/**
 * Pulls the signed-in account's playlists into the app. Shared by every look:
 * it talks to the API, not to a theme.
 */
object LibraryImport {
    suspend fun playlistNames(): List<String> {
        val page = runCatching { Graph.api.getLibrary().first { it !is Response.Loading } }.getOrNull()
        return (page as? Response.Success)?.data.orEmpty().map { it.name }
    }
}
