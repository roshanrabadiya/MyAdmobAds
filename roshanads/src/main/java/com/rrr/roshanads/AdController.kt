package com.rrr.roshanads

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import androidx.viewbinding.ViewBinding
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.rewarded.RewardItem
import com.rrr.roshanads.appopenad.AppOpenAdManager
import com.rrr.roshanads.bannerad.BannerAdManager
import com.rrr.roshanads.interstitialad.InterstitialAdManager
import com.rrr.roshanads.nativeads.AdLayoutType
import com.rrr.roshanads.nativeads.NativeAdManager
import com.rrr.roshanads.rewardedad.RewardedAdManager

class AdController {

    companion object {
        val testingDeviceId: ArrayList<String> = arrayListOf()

        @Volatile
        private var instance: AdController? = null

        @Volatile
        private var isInitialized = false

        fun getInstance(): AdController {
            return instance ?: synchronized(this) {
                instance ?: AdController().also { instance = it }
            }
        }

        fun addTestDeviceId(deviceId: String) {
            testingDeviceId.add(deviceId)
        }
    }


    /**
     * initialize Ads
     * @param context
     * @param onComplete
     * */
    fun initialize(context: Context, onComplete: () -> Unit = {}) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            Handler(Looper.getMainLooper()).post { initialize(context, onComplete) }
            return
        }
        if (isInitialized) {
            onComplete()
            return
        }

        if (testingDeviceId.isNotEmpty()) {
            MobileAds.setRequestConfiguration(
                RequestConfiguration.Builder().setTestDeviceIds(testingDeviceId).build()
            )
        }

        MobileAds.initialize(context.applicationContext) {
            isInitialized = true
            if (Looper.myLooper() == Looper.getMainLooper()) {
                onComplete()
            } else {
                Handler(Looper.getMainLooper()).post(onComplete)
            }
        }
    }

    /**
     * Show Banner Ads
     * @param activity
     * @param adContainer
     * @param adUnitId
     * @param adListener
     * */
    fun showBannerAd(
        activity: Activity,
        adContainer: ViewGroup,
        adUnitId: String? = null,
        adListener: AdListener,
        placement: String? = null
    ) {
        BannerAdManager.showBannerAd(
            activity = activity,
            adContainer = adContainer,
            adUnitId = adUnitId,
            adListener = adListener,
            placement = placement
        )
    }

    fun loadInterstitialAd(
        activity: Activity,
        adUnitId: String,
        onAdLoaded: () -> Unit = {},
        onAdFailedToLoad: (error: LoadAdError) -> Unit = {},
        placement: String? = null
    ) {
        InterstitialAdManager.loadInterstitialAd(
            activity = activity,
            adUnitId = adUnitId,
            onAdLoaded = onAdLoaded,
            onAdFailedToLoad = onAdFailedToLoad,
            placement = placement
        )
    }

    fun loadInterstitialBackAd(
        activity: Activity,
        adUnitId: String,
        onAdLoaded: () -> Unit = {},
        onAdFailedToLoad: (error: LoadAdError) -> Unit = {},
        placement: String? = null
    ) {
        InterstitialAdManager.loadInterstitialBackAd(
            activity = activity,
            adUnitId = adUnitId,
            onAdLoaded = onAdLoaded,
            onAdFailedToLoad = onAdFailedToLoad,
            placement = placement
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
    ) {
        InterstitialAdManager.showInterstitialAd(
            activity = activity,
            onAdClick = onAdClick,
            onAdImpression = onAdImpression,
            onAdShowed = onAdShowed,
            onAdDismissed = onAdDismissed,
            onAdFailedToShow = onAdFailedToShow,
            noAdLoaded = noAdLoaded,
            placement = placement
        )
    }

    fun showCappingInterstitialAd(
        activity: Activity,
        adUnitId: String,
        onAdDismissed: () -> Unit,
        onAdFailedToShow: (error: AdError) -> Unit,
        placement: String? = null
    ) {
        InterstitialAdManager.showCappingInterstitialAd(
            activity = activity,
            adUnitId = adUnitId,
            onAdDismissed = onAdDismissed,
            onAdFailedToShow = onAdFailedToShow,
            placement = placement
        )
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
        InterstitialAdManager.showInterstitialBackAd(
            activity = activity,
            onAdClick = onAdClick,
            onAdImpression = onAdImpression,
            onAdShowedFullScreenContent = onAdShowedFullScreenContent,
            onAdDismissed = onAdDismissed,
            onAdFailedToShow = onAdFailedToShow,
            noAdLoaded = noAdLoaded,
            placement = placement
        )
    }

    fun loadRewardedAd(
        activity: Activity,
        adUnitId: String,
        onAdLoaded: () -> Unit = {},
        onAdFailedToLoad: (error: LoadAdError) -> Unit = {},
        placement: String? = null
    ) {
        RewardedAdManager.loadRewardedAd(
            activity = activity,
            adUnitId = adUnitId,
            onAdLoaded = onAdLoaded,
            onAdFailedToLoad = onAdFailedToLoad,
            placement = placement
        )
    }

    /**
     * Shows a preloaded rewarded video. Grant the reward only inside
     * [onUserEarnedReward]. [onAdDismissed] also runs when the user closes
     * the video without earning a reward.
     */
    fun showRewardedAd(
        activity: Activity,
        onUserEarnedReward: (reward: RewardItem) -> Unit,
        onAdClick: () -> Unit = {},
        onAdImpression: () -> Unit = {},
        onAdShowed: () -> Unit = {},
        onAdDismissed: () -> Unit = {},
        onAdFailedToShow: (error: AdError) -> Unit = {},
        noAdLoaded: () -> Unit = {},
        placement: String? = null
    ) {
        RewardedAdManager.showRewardedAd(
            activity = activity,
            onUserEarnedReward = onUserEarnedReward,
            onAdClick = onAdClick,
            onAdImpression = onAdImpression,
            onAdShowed = onAdShowed,
            onAdDismissed = onAdDismissed,
            onAdFailedToShow = onAdFailedToShow,
            noAdLoaded = noAdLoaded,
            placement = placement
        )
    }

    fun initializeAppOpenAd(
        app: Application,
        adUnitId: String? = null,
        showAd: Boolean = true,
        placement: String? = null
    ) {
        AppOpenAdManager.initialize(app, adUnitId, showAd, placement)
    }

    fun <VB : ViewBinding> showNativeAd(
        activity: Activity,
        adContainer: ViewGroup,
        layoutType: AdLayoutType<VB>,
        adUnitId: String,
        usePreload: Boolean = false,
        onAdLoaded: () -> Unit = {},
        onFailed: (LoadAdError) -> Unit = {},
        placement: String? = null
    ) {
        NativeAdManager.showNativeAd(
            activity = activity,
            adContainer = adContainer,
            layoutType = layoutType,
            adUnitId = adUnitId,
            usePreload = usePreload,
            onAdLoaded = onAdLoaded,
            onFailed = onFailed,
            placement = placement
        )
    }

    fun loadNativeAd(
        activity: Activity,
        adUnitId: String,
        usePreload: Boolean,
        onLoaded: (NativeAd) -> Unit,
        onFailed: (LoadAdError) -> Unit,
        placement: String? = null
    ) {
        NativeAdManager.loadNative(
            activity = activity,
            adUnitId = adUnitId,
            usePreload = usePreload,
            onLoaded = onLoaded,
            onFailed = onFailed,
            placement = placement
        )
    }

}