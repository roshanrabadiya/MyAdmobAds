package com.rrr.roshanads.interstitialad

import android.app.Activity
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.rrr.roshanads.Preference
import java.util.concurrent.TimeUnit

object InterstitialAdManager {
    const val TAG = "InterstitialAds"
    private const val TEST_AD_INTERSTITIAL =
        "ca-app-pub-3940256099942544/1033173712"

    private var preLoadInterstitialAd: InterstitialAd? = null
    private var mInterstitialAd: InterstitialAd? = null

    private val adRequest = AdRequest.Builder().build()

    fun loadInterstitialAd(
        activity: Activity,
        adUnitId: String,
        onAdLoaded: () -> Unit = {},
        onAdFailedToLoad: (error: LoadAdError) -> Unit = {}
    ) {
        InterstitialAd.load(
            activity,
            adUnitId,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    super.onAdFailedToLoad(error)
                    onAdFailedToLoad(error)
                }

                override fun onAdLoaded(interstitialAd: InterstitialAd) {
                    super.onAdLoaded(interstitialAd)
                    preLoadInterstitialAd = interstitialAd
                    onAdLoaded()
                }
            }
        )
    }

    fun loadInterstitialBackAd(
        activity: Activity,
        adUnitId: String,
        onAdLoaded: () -> Unit = {},
        onAdFailedToLoad: (error: LoadAdError) -> Unit = {}
    ) {
        InterstitialAd.load(
            activity,
            adUnitId,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    super.onAdFailedToLoad(error)
                    onAdFailedToLoad(error)
                    Log.i(TAG,
                        "${activity::class.java.simpleName}_InterstitialAdFailedToLoad : ${error.message}"
                    )
                }

                override fun onAdLoaded(interstitialAd: InterstitialAd) {
                    super.onAdLoaded(interstitialAd)
                    onAdLoaded()
                    Log.i(TAG, "${activity::class.java.simpleName}_InterstitialAdLoaded back")
                    mInterstitialAd = interstitialAd
                }
            })
    }

    fun showInterstitialAd(
        activity: Activity,
        onAdClick: () -> Unit = {},
        onAdImpression: () -> Unit = {},
        onAdShowed: () -> Unit = {},
        onAdDismissed: () -> Unit = {},
        onAdFailedToShow: (error: AdError) -> Unit = {},
        noAdLoaded: () -> Unit = {}
    ) {
        if (preLoadInterstitialAd != null) {
            preLoadInterstitialAd?.fullScreenContentCallback =
                object : FullScreenContentCallback() {
                    override fun onAdClicked() {
                        super.onAdClicked()
                        onAdClick()
                    }

                    override fun onAdDismissedFullScreenContent() {
                        super.onAdDismissedFullScreenContent()
                        onAdDismissed()
                    }

                    override fun onAdImpression() {
                        super.onAdImpression()
                        onAdImpression()
                    }

                    override fun onAdShowedFullScreenContent() {
                        super.onAdShowedFullScreenContent()
                        preLoadInterstitialAd = null
                        onAdShowed()
                    }

                    override fun onAdFailedToShowFullScreenContent(error: AdError) {
                        super.onAdFailedToShowFullScreenContent(error)
                        onAdFailedToShow(error)
                    }
                }
            preLoadInterstitialAd?.show(activity)
        } else {
            noAdLoaded()
        }
    }

    fun showCappingInterstitialAd(
        activity: Activity,
        adUnitId: String,
        onAdDismissed: () -> Unit,
        onAdFailedToShow: (error: AdError) -> Unit
    ) {
        val adManager = AdManager(activity)
        if (adManager.canShowAd() && preLoadInterstitialAd != null) {
            showInterstitialAd(
                activity = activity,
                onAdDismissed = onAdDismissed,
                onAdFailedToShow = onAdFailedToShow
            )
            adManager.recordAdShown()
            loadInterstitialAd(activity = activity, adUnitId = adUnitId)
        } else {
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
        noAdLoaded: () -> Unit
    ) {
        if (mInterstitialAd != null) {
            mInterstitialAd?.fullScreenContentCallback =
                object : FullScreenContentCallback() {
                    override fun onAdClicked() {
                        super.onAdClicked()
                        onAdClick()
                    }

                    override fun onAdDismissedFullScreenContent() {
                        super.onAdDismissedFullScreenContent()
                        onAdDismissed()
                        mInterstitialAd = null
                    }

                    override fun onAdImpression() {
                        super.onAdImpression()
                        onAdImpression()
                    }

                    override fun onAdShowedFullScreenContent() {
                        super.onAdShowedFullScreenContent()
                        onAdShowedFullScreenContent()
                    }

                    override fun onAdFailedToShowFullScreenContent(error: AdError) {
                        super.onAdFailedToShowFullScreenContent(error)
                        onAdFailedToShow(error)
                    }
                }

            mInterstitialAd?.show(activity)
        } else {
            noAdLoaded()
        }
    }


    class AdManager(activity: Activity) {
        private val prefs = Preference(activity)

        fun canShowAd(): Boolean {
            val currentTime = System.currentTimeMillis()
            val lastAdTime = prefs.lastAdTime
            val timeSinceLastAd = currentTime - lastAdTime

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