package com.gogopro.player.goplayerpro.ui.folders

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gogopro.player.goplayerpro.data.MediaRepository
import com.gogopro.player.goplayerpro.data.model.VideoFolder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface FoldersUiState {
    data object Loading : FoldersUiState
    data class Ready(val folders: List<VideoFolder>) : FoldersUiState
    data object Empty : FoldersUiState
}

class FoldersViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = MediaRepository(app)
    private val _ui = MutableStateFlow<FoldersUiState>(FoldersUiState.Loading)
    val ui: StateFlow<FoldersUiState> = _ui

    fun load() = viewModelScope.launch {
        _ui.value = FoldersUiState.Loading
        val folders = repo.loadFolders()
        _ui.value = if (folders.isEmpty()) FoldersUiState.Empty else FoldersUiState.Ready(folders)
    }
}