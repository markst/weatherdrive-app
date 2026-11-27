package com.weatherdrive.viewmodel

import com.weatherdrive.download.DownloadManager
import com.weatherdrive.download.DownloadProgressState
import com.weatherdrive.model.FileItem
import com.weatherdrive.model.Show
import com.weatherdrive.model.ShowItem
import com.weatherdrive.player.PlayerService
import com.weatherdrive.repository.ShowRepository
import com.weatherdrive.showdetail.ShowDetailActions
import com.weatherdrive.showdetail.StreamDownload
import com.weatherdrive.showdetail.StreamDownloadStatus
import com.weatherdrive.showdetail.StreamPlayback
import com.weatherdrive.showdetail.StreamPlaybackStatus
import dev.markturnip.radioplayer.PlaybackState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Binds the shared show detail screen's commands to this app's Ketch download manager and player. */
internal class AppShowDetailActions(
    private val downloadManager: DownloadManager,
    private val playerService: PlayerService
) : ShowDetailActions {
    override fun startDownload(show: Show, fileItem: FileItem) {
        downloadManager.startDownload(fileItem = fileItem, show = show)
    }

    override fun cancelDownload(fileItem: FileItem) {
        downloadManager.cancelDownload(fileItem)
    }

    override fun play(show: Show, fileItem: FileItem) {
        val path = downloadManager.getLocalFilePath(fileItem) ?: return
        val item = ShowItem.from(show)
        playerService.playItem(
            FileItemMediaPlayer(
                id = fileItem.googleDriveId,
                title = fileItem.title.ifBlank { item.title },
                artist = show.content,
                url = path,
                isLive = false,
                artworkUrl = item.thumbnail
            )
        )
    }

    override fun togglePlayPause() {
        playerService.togglePlayPause()
    }
}

internal fun DownloadManager.streamDownloads(): Flow<Map<String, StreamDownload>> =
    downloads.map { all ->
        all.mapValues { (_, p) ->
            StreamDownload(
                status = p.state.toStreamStatus(),
                progress = p.progress,
                bytesPerSecond = p.bytesPerSecond,
                downloadedBytes = p.downloadedBytes,
                totalBytes = p.totalBytes,
                error = p.error
            )
        }
    }

internal fun PlayerService.streamPlayback(): Flow<StreamPlayback> =
    playbackState.map {
        StreamPlayback(
            currentFileId = it.currentFileId,
            status = it.playbackState.toStreamStatus(),
            elapsedSeconds = it.progress?.elapsed ?: 0.0,
            durationSeconds = it.progress?.duration ?: 0.0
        )
    }

/**
 * Loads the show for the detail screen: from the API when [slug] is set, otherwise (or when the
 * fetch fails, e.g. offline) from the copy stored with a completed download.
 */
internal fun showLoader(
    repository: ShowRepository,
    downloadManager: DownloadManager,
    showId: Long,
    slug: String
): suspend () -> Show? = {
    val fetched = if (slug.isBlank()) {
        null
    } else {
        try {
            repository.getShow(slug)
        } catch (e: Exception) {
            println("ShowDetailViewModel: Failed to fetch show $slug: ${e.message}")
            null
        }
    }
    fetched ?: downloadManager.downloads.value.values
        .firstNotNullOfOrNull { it.show?.takeIf { s -> s.id == showId } }
}

private fun DownloadProgressState.toStreamStatus(): StreamDownloadStatus = when (this) {
    DownloadProgressState.Idle -> StreamDownloadStatus.IDLE
    DownloadProgressState.Pending -> StreamDownloadStatus.PENDING
    DownloadProgressState.Downloading -> StreamDownloadStatus.DOWNLOADING
    DownloadProgressState.Paused -> StreamDownloadStatus.PAUSED
    DownloadProgressState.Completed -> StreamDownloadStatus.COMPLETED
    DownloadProgressState.Failed -> StreamDownloadStatus.FAILED
}

private fun PlaybackState.toStreamStatus(): StreamPlaybackStatus = when (this) {
    PlaybackState.PLAYING -> StreamPlaybackStatus.PLAYING
    PlaybackState.PAUSED -> StreamPlaybackStatus.PAUSED
    PlaybackState.STOPPED -> StreamPlaybackStatus.STOPPED
    PlaybackState.BUFFERING -> StreamPlaybackStatus.BUFFERING
    PlaybackState.ERROR -> StreamPlaybackStatus.ERROR
}
