package com.gogopro.player.goplayerpro.data.model

enum class VideoSource { DIRECT_LINK, GOOGLE_PHOTOS }

data class PlaybackRequest(
    val url: String,
    val title: String? = null,
    val source: VideoSource = VideoSource.DIRECT_LINK,
    val startPositionMs: Long = 0L
) {
    val isValid: Boolean get() = url.isNotBlank() &&
            (url.startsWith("http://") || url.startsWith("https://") || url.startsWith("content://") || url.startsWith("file://"))
}

data class VideoFolder(val name: String, val path: String, val items: List<VideoItem>)

data class VideoItem(
    val id: Long,
    val name: String,
    val path: String,
    val sizeBytes: Long,
    val dateModified: Long,
    val durationMs: Long,          // real duration now, not size
    val thumbnailUri: String
)