package com.gogopro.player.goplayerpro.ui.player

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import com.gogopro.player.goplayerpro.core.IntentKeys
import com.gogopro.player.goplayerpro.core.PlaybackState
import com.gogopro.player.goplayerpro.data.model.PlaybackRequest
import com.gogopro.player.goplayerpro.domain.player.PlayerManager
import kotlinx.coroutines.flow.StateFlow

class PlayerViewModel(
    app: Application,
    private val savedState: SavedStateHandle
) : AndroidViewModel(app) {

    val playerManager = PlayerManager(app)
    val state: StateFlow<PlaybackState> = playerManager.state
    val exoPlayer get() = playerManager.exoPlayer

    private var started = false

    /** Called once from the screen with the validated launch request. */
    fun start(request: PlaybackRequest) {
        if (started) return
        started = true
        val restored = savedState.get<Long>(KEY_POSITION) ?: request.startPositionMs
        playerManager.play(request.copy(startPositionMs = restored))
    }

    fun retry() = playerManager.retry()
    fun playPause() = playerManager.playPause()
    fun seekBy(ms: Long) = playerManager.seekBy(ms)

    fun persistPosition() {
        playerManager.snapshot()?.let { (pos, _) -> savedState[KEY_POSITION] = pos }
    }

    override fun onCleared() {
        playerManager.release()
        super.onCleared()
    }

    companion object { private const val KEY_POSITION = "player_position" }
}