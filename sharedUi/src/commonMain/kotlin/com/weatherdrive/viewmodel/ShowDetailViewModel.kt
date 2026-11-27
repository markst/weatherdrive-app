package com.weatherdrive.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatherdrive.model.FileItem
import com.weatherdrive.model.Show
import com.weatherdrive.model.ShowItem
import com.weatherdrive.showdetail.FavouriteStore
import com.weatherdrive.showdetail.ShowDetailActions
import com.weatherdrive.showdetail.StreamDownload
import com.weatherdrive.showdetail.StreamPlayback
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for the ShowDetailScreen. Downloads, playback and favourites are supplied by the host
 * (Android/Compose app or native iOS) through [ShowDetailActions], flows and [FavouriteStore].
 */
class ShowDetailViewModel(
    private val loadShow: suspend () -> Show?,
    downloads: Flow<Map<String, StreamDownload>>,
    playback: Flow<StreamPlayback>,
    private val actions: ShowDetailActions,
    private val favourites: FavouriteStore? = null
) : ViewModel() {
    private val _show = MutableStateFlow<ShowItem?>(null)
    val show: StateFlow<ShowItem?> = _show.asStateFlow()

    val downloads: StateFlow<Map<String, StreamDownload>> =
        downloads.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val playback: StateFlow<StreamPlayback> =
        playback.stateIn(viewModelScope, SharingStarted.Eagerly, StreamPlayback())

    private val _isFavourite = MutableStateFlow(false)
    val isFavourite: StateFlow<Boolean> = _isFavourite.asStateFlow()

    val canFavourite: Boolean get() = favourites != null

    /** Cached lookup of FileItem by googleDriveId for O(1) stream operations. */
    private var fileItemIndex: Map<String, FileItem> = emptyMap()

    /** Raw Show domain model, retained for persisting the full relationship on download. */
    private var rawShow: Show? = null

    init {
        viewModelScope.launch {
            try {
                val show = loadShow()
                rawShow = show
                fileItemIndex = show?.filelist?.associateBy { it.googleDriveId } ?: emptyMap()
                _show.value = show?.let { ShowItem.from(it) }
                _isFavourite.value = try {
                    show?.let { favourites?.isFavourite(it.id) } ?: false
                } catch (_: Exception) {
                    false
                }
            } catch (e: Exception) {
                println("ShowDetailViewModel: Failed to load show: ${e.message}")
            }
        }
    }

    fun toggleFavourite() {
        val store = favourites ?: return
        val currentShow = _show.value ?: return
        val showId = rawShow?.id ?: return
        viewModelScope.launch {
            try {
                if (_isFavourite.value) {
                    store.delete(showId)
                    _isFavourite.value = false
                } else {
                    store.insert(showId, currentShow.title)
                    _isFavourite.value = true
                }
            } catch (e: Exception) {
                println("ShowDetailViewModel: Failed to toggle favourite: ${e.message}")
            }
        }
    }

    /** Play the stream identified by [streamId]. The host decides whether it is playable. */
    fun playStream(streamId: String) {
        val fileItem = fileItemIndex[streamId] ?: return
        val show = rawShow ?: return
        actions.play(show, fileItem)
    }

    fun togglePlayPause() {
        actions.togglePlayPause()
    }

    fun startDownload(streamId: String) {
        val fileItem = fileItemIndex[streamId] ?: return
        val show = rawShow ?: return
        actions.startDownload(show, fileItem)
    }

    fun cancelDownload(streamId: String) {
        val fileItem = fileItemIndex[streamId] ?: return
        actions.cancelDownload(fileItem)
    }
}
