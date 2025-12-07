package com.rrr.roshanads

import android.app.Activity
import android.app.Application
import android.content.Context
import android.view.ViewGroup
import androidx.viewbinding.ViewBinding
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.nativead.NativeAd
import com.rrr.roshanads.appopenad.AppOpenAdManager
import com.rrr.roshanads.bannerad.BannerAdManager
import com.rrr.roshanads.interstitialad.InterstitialAdManager
import com.rrr.roshanads.nativeads.AdLayoutType
import com.rrr.roshanads.nativeads.NativeAdManger

class AdController {

    companion object {
        val testingDeviceId: ArrayList<String> = arrayListOf()

        @Volatile
        private var instance: AdController? = null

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
        if (isInitialized) {
            onComplete()
            return
        }

        if (testingDeviceId.isNotEmpty()) {
            MobileAds.setRequestConfiguration(
                RequestConfiguration.Builder().setTestDeviceIds(testingDeviceId).build()
            )
        }

        MobileAds
            .initialize(context) { status ->
                isInitialized = true
                onComplete()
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
        adListener: AdListener
    ) {
        BannerAdManager.showBannerAd(
            activity = activity,
            adContainer = adContainer,
            adUnitId = adUnitId,
            adListener = adListener
        )
    }

    fun loadInterstitialAd(
        activity: Activity,
        adUnitId: String,
        onAdLoaded: () -> Unit = {},
        onAdFailedToLoad: (error: LoadAdError) -> Unit = {}
    ) {
        InterstitialAdManager.loadInterstitialAd(
            activity = activity,
            adUnitId = adUnitId,
            onAdLoaded = onAdLoaded,
            onAdFailedToLoad = onAdFailedToLoad
        )
    }

    fun loadInterstitialBackAd(
        activity: Activity,
        adUnitId: String,
        onAdLoaded: () -> Unit = {},
        onAdFailedToLoad: (error: LoadAdError) -> Unit = {}
    ) {
        InterstitialAdManager.loadInterstitialBackAd(
            activity = activity,
            adUnitId = adUnitId,
            onAdLoaded = onAdLoaded,
            onAdFailedToLoad = onAdFailedToLoad
        )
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
        InterstitialAdManager.showInterstitialAd(
            activity = activity,
            onAdClick = onAdClick,
            onAdImpression = onAdImpression,
            onAdShowed = onAdShowed,
            onAdDismissed = onAdDismissed,
            onAdFailedToShow = onAdFailedToShow,
            noAdLoaded = noAdLoaded
        )
    }

    fun showCappingInterstitialAd(
        activity: Activity,
        adUnitId: String,
        onAdDismissed: () -> Unit,
        onAdFailedToShow: (error: AdError) -> Unit
    ) {
        InterstitialAdManager.showCappingInterstitialAd(
            activity = activity,
            adUnitId = adUnitId,
            onAdDismissed = onAdDismissed,
            onAdFailedToShow = onAdFailedToShow
        )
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
        InterstitialAdManager.showInterstitialBackAd(
            activity = activity,
            onAdClick = onAdClick,
            onAdImpression = onAdImpression,
            onAdShowedFullScreenContent = onAdShowedFullScreenContent,
            onAdDismissed = onAdDismissed,
            onAdFailedToShow = onAdFailedToShow,
            noAdLoaded = noAdLoaded
        )
    }

    fun initializeAppOpenAd(
        app: Application,
        adUnitId: String? = null,
        showAd: Boolean = true
    ) {
        AppOpenAdManager.initialize(app, adUnitId, showAd)
    }

    fun <VB : ViewBinding> showNativeAd(
        activity: Activity,
        adContainer: ViewGroup,
        layoutType: AdLayoutType<VB>,
        adUnitId: String,
        usePreload: Boolean = false,
        onAdLoaded: () -> Unit = {},
        onFailed: (LoadAdError) -> Unit = {}
    ) {
        NativeAdManger.showNativeAd(
            activity = activity,
            adContainer = adContainer,
            layoutType = layoutType,
            adUnitId = adUnitId,
            usePreload = usePreload,
            onAdLoaded = onAdLoaded,
            onFailed = onFailed
        )
    }

    fun loadNativeAd(
        activity: Activity,
        adUnitId: String,
        usePreload: Boolean,
        onLoaded: (NativeAd) -> Unit,
        onFailed: (LoadAdError) -> Unit
    ) {
        NativeAdManger.loadNative(
            activity = activity,
            adUnitId = adUnitId,
            usePreload = usePreload,
            onLoaded = onLoaded,
            onFailed = onFailed
        )
    }

}