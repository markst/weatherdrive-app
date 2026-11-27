package com.weatherdrive.showdetail

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ComposeUIViewController
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.weatherdrive.model.Show
import com.weatherdrive.ui.ShowDetailScreen
import com.weatherdrive.ui.theme.WeatherDriveTheme
import com.weatherdrive.viewmodel.ShowDetailViewModel
import platform.UIKit.UIViewController

/**
 * Hosts the shared show detail screen in a UIViewController for a native iOS app.
 * Downloads, playback and their state stay native: the host implements [actions] and pushes
 * state through [state]. The native navigation bar is used (no Compose top bar).
 */
fun ShowDetailViewController(
    show: Show,
    actions: ShowDetailActions,
    state: ShowDetailHostState
): UIViewController = ComposeUIViewController {
    val owner = remember {
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
    }
    DisposableEffect(owner) { onDispose { owner.viewModelStore.clear() } }

    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
        val viewModel = viewModel {
            ShowDetailViewModel(
                loadShow = { show },
                downloads = state.downloads,
                playback = state.playback,
                actions = actions,
                favourites = null
            )
        }
        WeatherDriveTheme {
            // The native tab bar and mini player float over this view, so leave extra scroll clearance.
            ShowDetailScreen(viewModel = viewModel, showTopBar = false, bottomPadding = 96.dp)
        }
    }
}
