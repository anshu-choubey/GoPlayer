package com.gogopro.player.goplayerpro.core

/** Intent contract shared with GO Anime. DO NOT rename without cross-app approval. */
object IntentKeys {
    const val ACTION_LAUNCH = "goplayer.launch.me"
    const val EXTRA_URL = "url"
    const val EXTRA_IS_FROM_APP = "isfromapp"   // true => embedded (GO Anime) mode
    const val EXTRA_TITLE = "title"
    const val EXTRA_START_POSITION = "start_position"
}