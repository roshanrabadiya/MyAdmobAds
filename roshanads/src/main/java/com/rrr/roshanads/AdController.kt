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


    fun showInterstitialAd(
        activity: Activity,
        onAdClick: () -> Unit = {},
        onAdImpression: () -> Unit = {},
        onAdShowed: () -> Unit = {},
        onAdDismissed: () -> Unit = {},
        onAdFailedToShow: (error: AdError) -> Unit = {},
        noAdToShow: () -> Unit = {}
    ) {
        InterstitialAdManager.showInterstitialAd(
            activity = activity,
            onAdClick = onAdClick,
            onAdImpression = onAdImpression,
            onAdShowed = onAdShowed,
            onAdDismissed = onAdDismissed,
            onAdFailedToShow = onAdFailedToShow,
            noAdToShow = noAdToShow
        )
    }

    fun showCappingInterstitialAd(
        activity: Activity,
        canShowAd: Boolean,
        adUnitId: String,
        onAdDismissed: () -> Unit,
        adShownTime: (Long) -> Unit,
        onAdFailedToShow: (error: AdError) -> Unit
    ) {
        InterstitialAdManager.showCappingInterstitialAd(
            activity = activity,
            canShowAd = canShowAd,
            adUnitId = adUnitId,
            onAdDismissed = onAdDismissed,
            adShownTime = adShownTime,
            onAdFailedToShow = onAdFailedToShow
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

}