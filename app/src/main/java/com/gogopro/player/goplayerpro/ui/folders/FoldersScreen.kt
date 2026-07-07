package com.gogopro.player.goplayerpro.ui.folders

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.ui.unit.dp
import com.gogopro.player.goplayerpro.data.model.VideoFolder

@Composable
fun FoldersScreen(vm: FoldersViewModel, onOpenFolder: (VideoFolder) -> Unit) {
    val ui by vm.ui.collectAsState()
    LaunchedEffect(Unit) { vm.load() }

    when (val s = ui) {
        FoldersUiState.Loading -> Center { CircularProgressIndicator() }
        FoldersUiState.Empty -> Center { Text("No videos found") }
        is FoldersUiState.Ready -> LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(s.folders, key = { it.path }) { folder ->
                FolderCell(folder) { onOpenFolder(folder) }
            }
        }
    }
}

@Composable
private fun FolderCell(folder: VideoFolder, onClick: () -> Unit) {
    Column(
        Modifier.padding(8.dp).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(72.dp))
        Text(folder.name, maxLines = 1)
        Text("${folder.items.size} videos", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun Center(content: @Composable () -> Unit) =
    Box(Modifier.fillMaxSize(), Alignment.Center) { content() }