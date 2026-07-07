package com.gogopro.player.goplayerpro

import android.app.Application
import com.gogopro.player.goplayerpro.domain.ads.AdsManager

class GoPlayerApp : Application() {
    lateinit var adsManager: AdsManager
        private set

    override fun onCreate() {
        super.onCreate()
        adsManager = AdsManager(this)
        adsManager.initialize()   // MobileAds initialized exactly once, app-wide
    }
}