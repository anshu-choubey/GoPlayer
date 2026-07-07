package com.gogopro.player.goplayerpro.ui.gallery

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.gogopro.player.goplayerpro.core.formatDuration
import com.gogopro.player.goplayerpro.data.model.VideoItem

@Composable
fun GalleryScreen(videos: List<VideoItem>, onOpenVideo: (VideoItem) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(videos, key = { it.id }) { v ->
            Column(Modifier.padding(8.dp).clickable { onOpenVideo(v) }) {
                AsyncImage(
                    model = v.thumbnailUri,
                    contentDescription = v.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.height(4.dp))
                Text(v.name, maxLines = 1)
                Text(formatDuration(v.durationMs), style = MaterialTheme.typography.bodySmall)  // fixed
            }
        }
    }
}