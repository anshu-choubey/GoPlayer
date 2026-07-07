package com.gogopro.player.goplayerpro.ui.navigation

import android.content.Intent
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import androidx.navigation.compose.rememberNavController
import com.gogopro.player.goplayerpro.core.IntentKeys
import com.gogopro.player.goplayerpro.data.model.VideoFolder
import com.gogopro.player.goplayerpro.ui.addurl.AddUrlDialog
import com.gogopro.player.goplayerpro.ui.folders.FoldersScreen
import com.gogopro.player.goplayerpro.ui.folders.FoldersViewModel
import com.gogopro.player.goplayerpro.ui.gallery.GalleryScreen
import com.gogopro.player.goplayerpro.ui.player.PlayerActivity

object Routes { const val FOLDERS = "folders"; const val GALLERY = "gallery" }

@Composable
fun GoPlayerNav() {
    val nav = rememberNavController()
    val context = LocalContext.current
    var selectedFolder by remember { mutableStateOf<VideoFolder?>(null) }
    var showAddUrl by remember { mutableStateOf(false) }

    fun launchPlayer(url: String) {
        context.startActivity(
            Intent(context, PlayerActivity::class.java).putExtra(IntentKeys.EXTRA_URL, url)
        )
    }

    NavHost(nav, startDestination = Routes.FOLDERS) {
        composable(Routes.FOLDERS) {
            val vm: FoldersViewModel = viewModel()
            FoldersScreen(vm, onOpenFolder = { selectedFolder = it; nav.navigate(Routes.GALLERY) })
        }
        composable(Routes.GALLERY) {
            GalleryScreen(
                videos = selectedFolder?.items.orEmpty(),
                onOpenVideo = { launchPlayer(it.path) }
            )
        }
    }

    if (showAddUrl) {
        AddUrlDialog(onDismiss = { showAddUrl = false }, onOpen = { showAddUrl = false; launchPlayer(it) })
    }
}