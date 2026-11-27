package com.weatherdrive.showdetail

import com.weatherdrive.model.FileItem
import com.weatherdrive.model.Show

enum class StreamDownloadStatus { IDLE, PENDING, DOWNLOADING, PAUSED, COMPLETED, FAILED }

data class StreamDownload(
    val status: StreamDownloadStatus = StreamDownloadStatus.IDLE,
    val progress: Float = 0f,
    val bytesPerSecond: Long = 0,
    val downloadedBytes: Long = 0,
    val totalBytes: Long = 0,
    val error: String? = null
)

enum class StreamPlaybackStatus { PLAYING, PAUSED, STOPPED, BUFFERING, ERROR }

data class StreamPlayback(
    val currentFileId: String? = null,
    val status: StreamPlaybackStatus = StreamPlaybackStatus.STOPPED,
    val elapsedSeconds: Double = 0.0,
    val durationSeconds: Double = 0.0
)

/** Host-provided download and playback commands. Streams are keyed by FileItem.googleDriveId. */
interface ShowDetailActions {
    fun startDownload(show: Show, fileItem: FileItem)
    fun cancelDownload(fileItem: FileItem)
    fun play(show: Show, fileItem: FileItem)
    fun togglePlayPause()
}

interface FavouriteStore {
    fun isFavourite(showId: Long): Boolean
    fun insert(showId: Long, title: String)
    fun delete(showId: Long)
}
