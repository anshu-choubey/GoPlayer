package com.gogopro.player.goplayerpro.ui.player

import android.app.PictureInPictureParams
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.gogopro.player.goplayerpro.GoPlayerApp
import com.gogopro.player.goplayerpro.core.IntentKeys
import com.gogopro.player.goplayerpro.data.model.PlaybackRequest
import com.gogopro.player.goplayerpro.data.model.VideoSource
import com.gogopro.player.goplayerpro.ui.theme.GoPlayerTheme

class PlayerActivity : ComponentActivity() {

    private val vm: PlayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val request = parseIntent()
        if (request == null) {
            // Invalid/missing data: fail safe instead of crashing (standalone-safe).
            finish(); return
        }

        val ads = (application as GoPlayerApp).adsManager
        // Pre-video interstitial, then start playback. Never blocks if no ad is ready.
        ads.showInterstitialThen(this) {
            setContent { GoPlayerTheme { PlayerScreen(request = request, vm = vm) } }
        }
    }

    /** Validates the GO Anime intent contract. Returns null on invalid/missing data. */
    private fun parseIntent(): PlaybackRequest? {
        val url = intent.getStringExtra(IntentKeys.EXTRA_URL)
            ?: intent.data?.toString()
            ?: return null
        if (url.isBlank()) return null

        return PlaybackRequest(
            url = url,
            title = intent.getStringExtra(IntentKeys.EXTRA_TITLE),
            source = VideoSource.DIRECT_LINK,
            startPositionMs = intent.getLongExtra(IntentKeys.EXTRA_START_POSITION, 0L)
        )
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && vm.exoPlayer?.isPlaying == true) {
            enterPictureInPictureMode(
                PictureInPictureParams.Builder().setAspectRatio(Rational(16, 9)).build()
            )
        }
    }

    override fun onPause() {
        super.onPause()
        vm.persistPosition()   // survive config change / process death
    }
}