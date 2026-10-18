package com.rrr.roshanads.interstitialad

import android.app.Activity
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.rrr.roshanads.AdEventType
import com.rrr.roshanads.AdFormat
import com.rrr.roshanads.FullScreenAdGate
import com.rrr.roshanads.Preference
import com.rrr.roshanads.trackAd
import java.util.concurrent.TimeUnit

object InterstitialAdManager {
    const val TAG = "InterstitialAds"

    private var preLoadInterstitialAd: InterstitialAd? = null
    private var preLoadUnitId: String = ""
    private var backInterstitialAd: InterstitialAd? = null
    private var backUnitId: String = ""

    fun loadInterstitialAd(
        activity: Activity,
        adUnitId: String,
        onAdLoaded: () -> Unit = {},
        onAdFailedToLoad: (error: LoadAdError) -> Unit = {},
        placement: String? = null
    ) {
        request(
            activity = activity,
            adUnitId = adUnitId,
            format = AdFormat.INTERSTITIAL,
            placement = placement,
            onAdLoaded = { ad ->
                preLoadInterstitialAd = ad
                preLoadUnitId = adUnitId
                onAdLoaded()
            },
            onAdFailedToLoad = onAdFailedToLoad
        )
    }

    fun loadInterstitialBackAd(
        activity: Activity,
        adUnitId: String,
        onAdLoaded: () -> Unit = {},
        onAdFailedToLoad: (error: LoadAdError) -> Unit = {},
        placement: String? = null
    ) {
        request(
            activity = activity,
            adUnitId = adUnitId,
            format = AdFormat.INTERSTITIAL_BACK,
            placement = placement,
            onAdLoaded = { ad ->
                backInterstitialAd = ad
                backUnitId = adUnitId
                Log.i(TAG, "${activity::class.java.simpleName}_InterstitialAdLoaded back")
                onAdLoaded()
            },
            onAdFailedToLoad = { error ->
                Log.i(
                    TAG,
                    "${activity::class.java.simpleName}_InterstitialAdFailedToLoad : ${error.message}"
                )
                onAdFailedToLoad(error)
            }
        )
    }

    fun showInterstitialAd(
        activity: Activity,
        onAdClick: () -> Unit = {},
        onAdImpression: () -> Unit = {},
        onAdShowed: () -> Unit = {},
        onAdDismissed: () -> Unit = {},
        onAdFailedToShow: (error: AdError) -> Unit = {},
        noAdLoaded: () -> Unit = {},
        placement: String? = null
    ): Boolean {
        val ad = preLoadInterstitialAd
        if (ad == null) {
            trackAd(
                format = AdFormat.INTERSTITIAL,
                type = AdEventType.NO_AD_READY,
                adUnitId = preLoadUnitId,
                placement = placement
            )
            noAdLoaded()
            return false
        }
        if (!FullScreenAdGate.tryAcquire(ad)) return false
        preLoadInterstitialAd = null
        present(
            activity = activity,
            ad = ad,
            format = AdFormat.INTERSTITIAL,
            adUnitId = preLoadUnitId,
            placement = placement,
            onAdClick = onAdClick,
            onAdImpression = onAdImpression,
            onAdShowed = onAdShowed,
            onAdDismissed = onAdDismissed,
            onAdFailedToShow = onAdFailedToShow
        )
        return true
    }

    fun showCappingInterstitialAd(
        activity: Activity,
        adUnitId: String,
        onAdDismissed: () -> Unit,
        onAdFailedToShow: (error: AdError) -> Unit,
        placement: String? = null
    ) {
        val adManager = AdManager(activity)
        if (adManager.canShowAd() && preLoadInterstitialAd != null) {
            showInterstitialAd(
                activity = activity,
                onAdShowed = { adManager.recordAdShown() },
                onAdDismissed = {
                    onAdDismissed()
                    loadInterstitialAd(activity = activity, adUnitId = adUnitId, placement = placement)
                },
                onAdFailedToShow = { error ->
                    onAdFailedToShow(error)
                    loadInterstitialAd(activity = activity, adUnitId = adUnitId, placement = placement)
                },
                placement = placement
            )
        } else {
            if (preLoadInterstitialAd == null) {
                trackAd(
                    format = AdFormat.INTERSTITIAL,
                    type = AdEventType.NO_AD_READY,
                    adUnitId = adUnitId,
                    placement = placement
                )
            }
            onAdDismissed()
        }
    }

    fun showInterstitialBackAd(
        activity: Activity,
        onAdClick: () -> Unit = {},
        onAdImpression: () -> Unit = {},
        onAdShowedFullScreenContent: () -> Unit = {},
        onAdDismissed: () -> Unit = {},
        onAdFailedToShow: (error: AdError) -> Unit = {},
        noAdLoaded: () -> Unit,
        placement: String? = null
    ) {
        val ad = backInterstitialAd
        if (ad == null) {
            trackAd(
                format = AdFormat.INTERSTITIAL_BACK,
                type = AdEventType.NO_AD_READY,
                adUnitId = backUnitId,
                placement = placement
            )
            noAdLoaded()
            return
        }
        if (!FullScreenAdGate.tryAcquire(ad)) return
        backInterstitialAd = null
        present(
            activity = activity,
            ad = ad,
            format = AdFormat.INTERSTITIAL_BACK,
            adUnitId = backUnitId,
            placement = placement,
            onAdClick = onAdClick,
            onAdImpression = onAdImpression,
            onAdShowed = onAdShowedFullScreenContent,
            onAdDismissed = onAdDismissed,
            onAdFailedToShow = onAdFailedToShow
        )
    }

    private fun request(
        activity: Activity,
        adUnitId: String,
        format: AdFormat,
        placement: String?,
        onAdLoaded: (InterstitialAd) -> Unit,
        onAdFailedToLoad: (LoadAdError) -> Unit
    ) {
        trackAd(
            format = format,
            type = AdEventType.REQUESTED,
            adUnitId = adUnitId,
            placement = placement
        )
        InterstitialAd.load(
            activity,
            adUnitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    trackAd(
                        format = format,
                        type = AdEventType.FAILED_TO_LOAD,
                        adUnitId = adUnitId,
                        placement = placement,
                        errorCode = error.code,
                        errorMessage = error.message
                    )
                    onAdFailedToLoad(error)
                }

                override fun onAdLoaded(interstitialAd: InterstitialAd) {
                    trackAd(
                        format = format,
                        type = AdEventType.LOADED,
                        adUnitId = adUnitId,
                        placement = placement
                    )
                    onAdLoaded(interstitialAd)
                }
            }
        )
    }

    private fun present(
        activity: Activity,
        ad: InterstitialAd,
        format: AdFormat,
        adUnitId: String,
        placement: String?,
        onAdClick: () -> Unit,
        onAdImpression: () -> Unit,
        onAdShowed: () -> Unit,
        onAdDismissed: () -> Unit,
        onAdFailedToShow: (AdError) -> Unit
    ) {
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdClicked() {
                trackAd(format, AdEventType.CLICKED, adUnitId, placement)
                onAdClick()
            }

            override fun onAdDismissedFullScreenContent() {
                FullScreenAdGate.release(ad)
                trackAd(format, AdEventType.DISMISSED, adUnitId, placement)
                onAdDismissed()
            }

            override fun onAdImpression() {
                trackAd(format, AdEventType.IMPRESSION, adUnitId, placement)
                onAdImpression()
            }

            override fun onAdShowedFullScreenContent() {
                trackAd(format, AdEventType.SHOWN, adUnitId, placement)
                onAdShowed()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                FullScreenAdGate.release(ad)
                trackAd(
                    format = format,
                    type = AdEventType.FAILED_TO_SHOW,
                    adUnitId = adUnitId,
                    placement = placement,
                    errorCode = error.code,
                    errorMessage = error.message
                )
                onAdFailedToShow(error)
            }
        }
        try {
            ad.show(activity)
        } catch (error: RuntimeException) {
            FullScreenAdGate.release(ad)
            throw error
        }
    }

    class AdManager(activity: Activity) {
        private val prefs = Preference(activity)

        fun canShowAd(): Boolean {
            val timeSinceLastAd = System.currentTimeMillis() - prefs.lastAdTime
            return timeSinceLastAd >= TimeUnit.MINUTES.toMillis(AD_INTERVAL_MINUTES.toLong())
        }

        fun recordAdShown() {
            prefs.lastAdTime = System.currentTimeMillis()
        }

        companion object {
            private const val AD_INTERVAL_MINUTES = 2
        }
    }
}
