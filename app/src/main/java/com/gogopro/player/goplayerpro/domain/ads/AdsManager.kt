package com.gogopro.player.goplayerpro.domain.ads

import android.app.Activity
import android.content.Context
import com.gogopro.player.goplayerpro.config.AdConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Single owner of AdMob. Initializes MobileAds once, preloads interstitials,
 * manages lifecycle. Mediation adapters (Meta/Unity/AppLovin/Pangle) resolve
 * automatically through AdMob; no workflow change here.
 */
class AdsManager(private val appContext: Context) {

    private val initialized = AtomicBoolean(false)
    private var interstitial: InterstitialAd? = null
    private var isLoadingInterstitial = false

    fun initialize(onReady: () -> Unit = {}) {
        if (initialized.getAndSet(true)) { onReady(); return }
        MobileAds.initialize(appContext) {
            preloadInterstitial()
            onReady()
        }
    }

    fun preloadInterstitial() {
        if (isLoadingInterstitial || interstitial != null) return
        isLoadingInterstitial = true
        InterstitialAd.load(
            appContext, AdConfig.INTERSTITIAL, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitial = ad
                    isLoadingInterstitial = false
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitial = null
                    isLoadingInterstitial = false
                }
            }
        )
    }

    /** Shows a preloaded interstitial if ready; otherwise proceeds immediately. Never blocks playback. */
    fun showInterstitialThen(activity: Activity, onDone: () -> Unit) {
        val ad = interstitial
        if (ad == null) { onDone(); preloadInterstitial(); return }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitial = null
                preloadInterstitial()   // reload for next time
                onDone()
            }
            override fun onAdFailedToShowFullScreenContent(e: AdError) {
                interstitial = null
                preloadInterstitial()
                onDone()
            }
        }
        ad.show(activity)
    }

    fun destroy() {
        interstitial?.fullScreenContentCallback = null
        interstitial = null
    }
}