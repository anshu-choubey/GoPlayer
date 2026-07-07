package com.gogopro.player.goplayerpro.ui.player

import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import com.gogopro.player.goplayerpro.core.PlaybackState
import com.gogopro.player.goplayerpro.data.model.PlaybackRequest

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    request: PlaybackRequest,
    vm: PlayerViewModel
) {
    val state by vm.state.collectAsStateWithLifecycle()

    LaunchedEffect(request) { vm.start(request) }

    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = true
                    setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS)
                    player = vm.exoPlayer
                }
            },
            update = { it.player = vm.exoPlayer }
        )

        when (val s = state) {
            PlaybackState.Preparing,
            PlaybackState.ExtractingLink,
            PlaybackState.Loading,
            PlaybackState.Buffering -> LoadingOverlay(s)
            is PlaybackState.Error -> ErrorOverlay(message = s.message, onRetry = vm::retry)
            else -> {}
        }
    }
}

@Composable
private fun LoadingOverlay(state: PlaybackState) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator(color = Color.White)
        Spacer(Modifier.height(12.dp))
        Text(
            text = when (state) {
                PlaybackState.ExtractingLink -> "Extracting link…"
                PlaybackState.Buffering -> "Buffering…"
                else -> "Loading…"
            },
            color = Color.White
        )
    }
}

@Composable
private fun ErrorOverlay(message: String, onRetry: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(message, color = Color.White)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onRetry) { Text("Retry") }
    }
}