package com.gogopro.player.goplayerpro.domain.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.*
import androidx.media3.common.AudioAttributes
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import com.gogopro.player.goplayerpro.core.Constants
import com.gogopro.player.goplayerpro.core.PlaybackError
import com.gogopro.player.goplayerpro.core.PlaybackState
import com.gogopro.player.goplayerpro.data.model.PlaybackRequest
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.Duration.Companion.milliseconds

/**
 * Single owner of the ExoPlayer instance. Handles creation, lifecycle,
 * timeout, smart retry, audio focus, and state emission. No UI, no ads.
 */
class PlayerManager(private val appContext: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow<PlaybackState>(PlaybackState.Preparing)
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private var player: ExoPlayer? = null
    private var currentRequest: PlaybackRequest? = null
    private var retryCount = 0
    private var timeoutJob: Job? = null

    val exoPlayer: ExoPlayer? get() = player

    fun getOrCreatePlayer(): ExoPlayer {
        return player ?: buildPlayer().also { player = it }
    }

    @OptIn(UnstableApi::class)
    private fun buildPlayer(): ExoPlayer {
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                Constants.MIN_BUFFER_MS,
                Constants.MAX_BUFFER_MS,
                Constants.BUFFER_FOR_PLAYBACK_MS,
                Constants.BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS
            ).build()

        return ExoPlayer.Builder(appContext)
            .setLoadControl(loadControl)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                /* handleAudioFocus = */ true          // audio focus handled by ExoPlayer
            )
            .setHandleAudioBecomingNoisy(true)          // pause when headphones unplug
            .build()
            .apply { addListener(playerListener) }
    }

    fun play(request: PlaybackRequest) {
        if (!request.isValid) {
            _state.value = PlaybackState.Error(PlaybackError.INVALID_URL, "Invalid or missing video URL")
            return
        }
        currentRequest = request
        retryCount = 0
        prepareInternal(request)
    }

    private fun prepareInternal(request: PlaybackRequest) {
        val p = getOrCreatePlayer()
        _state.value = PlaybackState.Loading
        startTimeout()

        val item = MediaItem.Builder()
            .setUri(request.url)
            .setMediaMetadata(MediaMetadata.Builder().setTitle(request.title).build())
            .build()

        p.setMediaItem(item, request.startPositionMs)
        p.prepare()
        p.playWhenReady = true
    }

    private fun startTimeout() {
        timeoutJob?.cancel()
        timeoutJob = scope.launch {
            delay(Constants.PLAYBACK_TIMEOUT_MS.milliseconds)
            val s = player?.playbackState
            if (s != Player.STATE_READY) {
                _state.value = PlaybackState.Error(PlaybackError.TIMEOUT, "Playback timed out")
            }
        }
    }

    fun retry() {
        val req = currentRequest ?: return
        if (retryCount >= Constants.MAX_PLAYBACK_RETRIES) return
        retryCount++
        prepareInternal(req)
    }

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_BUFFERING -> _state.value = PlaybackState.Buffering
                Player.STATE_READY -> {
                    timeoutJob?.cancel()
                    retryCount = 0
                    _state.value = if (player?.playWhenReady == true) PlaybackState.Playing else PlaybackState.Paused
                }
                else -> {}
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            timeoutJob?.cancel()
            val type = when (error.errorCode) {
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
                    PlaybackError.NETWORK
                PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS,
                PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND ->
                    PlaybackError.INVALID_URL
                else -> PlaybackError.UNKNOWN
            }
            // Auto-retry once on transient network errors, else surface it.
            if (type == PlaybackError.NETWORK && retryCount < Constants.MAX_PLAYBACK_RETRIES) {
                retry()
            } else {
                _state.value = PlaybackState.Error(type, error.localizedMessage ?: "Playback error")
            }
        }
    }

    fun seekBy(deltaMs: Long) {
        player?.let { it.seekTo((it.currentPosition + deltaMs).coerceAtLeast(0)) }
    }

    fun playPause() {
        player?.let { it.playWhenReady = !it.playWhenReady }
    }

    /** Snapshot for saving across config changes / process death. */
    fun snapshot(): Pair<Long, Boolean>? =
        player?.let { it.currentPosition to it.playWhenReady }

    fun release() {
        timeoutJob?.cancel()
        player?.release()
        player = null
        scope.cancel()
    }
}

