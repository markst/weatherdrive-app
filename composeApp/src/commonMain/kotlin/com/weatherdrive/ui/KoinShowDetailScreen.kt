package com.weatherdrive.ui

import androidx.compose.runtime.Composable
import com.weatherdrive.viewmodel.ShowDetailViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Koin-backed entry to the shared [ShowDetailScreen] for the Compose app. */
@Composable
fun KoinShowDetailScreen(
    showId: Long,
    slug: String,
    onBack: () -> Unit = {},
    showTopBar: Boolean = true
) {
    val viewModel: ShowDetailViewModel = koinViewModel(
        key = "show_$showId"
    ) { parametersOf(showId, slug) }
    ShowDetailScreen(viewModel = viewModel, onBack = onBack, showTopBar = showTopBar)
}
