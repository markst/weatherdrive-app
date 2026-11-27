package com.weatherdrive.showdetail

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** State the native iOS host pushes into the shared show detail screen. */
class ShowDetailHostState {
    private val _downloads = MutableStateFlow<Map<String, StreamDownload>>(emptyMap())
    val downloads: StateFlow<Map<String, StreamDownload>> = _downloads.asStateFlow()

    private val _playback = MutableStateFlow(StreamPlayback())
    val playback: StateFlow<StreamPlayback> = _playback.asStateFlow()

    fun setDownload(streamId: String, download: StreamDownload) {
        _downloads.update { it + (streamId to download) }
    }

    fun setPlayback(playback: StreamPlayback) {
        _playback.value = playback
    }
}
