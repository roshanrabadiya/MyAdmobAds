package com.rrr.roshanads.interstitialad

import android.app.Activity
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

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

    fun showInterstitialAd(
        activity: Activity,
        onAdClick: () -> Unit = {},
        onAdImpression: () -> Unit = {},
        onAdShowed: () -> Unit = {},
        onAdDismissed: () -> Unit = {},
        onAdFailedToShow: (error: AdError) -> Unit = {},
        noAdToShow: () -> Unit = {}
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
                        Log.i("TAG", "showInterstitialAd: onAdImpression")
                        onAdImpression()
                    }

                    override fun onAdShowedFullScreenContent() {
                        super.onAdShowedFullScreenContent()
                        Log.i("TAG", "showInterstitialAd: onAdShowedFullScreenContent")
                        preLoadInterstitialAd = null
                        onAdShowed()
                    }

                    override fun onAdFailedToShowFullScreenContent(error: AdError) {
                        super.onAdFailedToShowFullScreenContent(error)
                        Log.i("TAG", "showInterstitialAd: onAdFailedToShowFullScreenContent")
                        onAdFailedToShow(error)
                    }
                }
            preLoadInterstitialAd?.show(activity)
        } else {
            noAdToShow()
        }
    }

    fun showCappingInterstitialAd(
        activity: Activity,
        onAdDismissed: () -> Unit,
        canShowAd: Boolean,
        adUnitId: String,
        adShownTime: (Long) -> Unit,
        onAdFailedToShow: (error: AdError) -> Unit
    ) {
        if (canShowAd && preLoadInterstitialAd != null) {
            showInterstitialAd(
                activity = activity,
                onAdDismissed = onAdDismissed,
                onAdFailedToShow = onAdFailedToShow
            )
            adShownTime(System.currentTimeMillis())
            loadInterstitialAd(activity = activity, adUnitId = adUnitId)
        } else {
            onAdDismissed()
        }
    }


    /*class AdManager(activity: Activity) {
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
    }*/
}