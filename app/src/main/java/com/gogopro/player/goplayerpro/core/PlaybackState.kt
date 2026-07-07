package com.gogopro.player.goplayerpro.core

sealed interface PlaybackState {
    data object Preparing : PlaybackState
    data object ExtractingLink : PlaybackState
    data object Loading : PlaybackState
    data object Buffering : PlaybackState
    data object Playing : PlaybackState
    data object Paused : PlaybackState
    data class Error(val type: PlaybackError, val message: String) : PlaybackState
}

enum class PlaybackError { NETWORK, INVALID_URL, EXTRACTION_FAILED, TIMEOUT, UNSUPPORTED_SOURCE, UNKNOWN }