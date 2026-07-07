package com.gogopro.player.goplayerpro.config

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("go_player_config")

/** Lightweight persisted config (resize mode, last quality, etc.). Cached, no network. */
class ConfigurationManager(private val context: Context) {
    private object Keys { val RESIZE_MODE = intPreferencesKey("resize_mode") }

    val resizeMode: Flow<Int> = context.dataStore.data.map { it[Keys.RESIZE_MODE] ?: 0 }

    suspend fun setResizeMode(mode: Int) {
        context.dataStore.edit { it[Keys.RESIZE_MODE] = mode }
    }
}