package com.rrr.roshanads.appopenad

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application
import android.os.Bundle
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.rrr.roshanads.AdEventType
import com.rrr.roshanads.AdFormat
import com.rrr.roshanads.FullScreenAdGate
import com.rrr.roshanads.trackAd
import java.util.Date

class AppOpenAdManager(
    private val app: Application,
    val showAd: Boolean
) : DefaultLifecycleObserver, Application.ActivityLifecycleCallbacks {

    private var appOpenAd: AppOpenAd? = null
    private var loadCallback: AppOpenAd.AppOpenAdLoadCallback? = null
    private var currentActivity: Activity? = null
    private var loadTime: Long = 0L

    init {
        app.registerActivityLifecycleCallbacks(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    private fun showAdIfAvailable() {
        if (!showAd || isShowingAd || !isAvailable()) return
        val ad = appOpenAd ?: return
        val activity = currentActivity ?: return
        if (activity.isFinishing || activity.isDestroyed) return
        if (!FullScreenAdGate.tryAcquire(ad)) return

        isShowingAd = true
        val unitId = getAdId()
        ad.setFullScreenContentCallback(object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                trackAd(AdFormat.APP_OPEN, AdEventType.DISMISSED, unitId, placement)
                finishShowing(ad)
                fetchAd()
            }

            override fun onAdShowedFullScreenContent() {
                trackAd(AdFormat.APP_OPEN, AdEventType.SHOWN, unitId, placement)
            }

            override fun onAdImpression() {
                trackAd(AdFormat.APP_OPEN, AdEventType.IMPRESSION, unitId, placement)
            }

            override fun onAdClicked() {
                trackAd(AdFormat.APP_OPEN, AdEventType.CLICKED, unitId, placement)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                trackAd(
                    format = AdFormat.APP_OPEN,
                    type = AdEventType.FAILED_TO_SHOW,
                    adUnitId = unitId,
                    placement = placement,
                    errorCode = adError.code,
                    errorMessage = adError.message
                )
                finishShowing(ad)
                fetchAd()
            }
        })
        try {
            ad.show(activity)
        } catch (_: RuntimeException) {
            finishShowing(ad)
            fetchAd()
        }
    }

    private fun finishShowing(ad: AppOpenAd) {
        if (appOpenAd === ad) appOpenAd = null
        isShowingAd = false
        FullScreenAdGate.release(ad)
    }

    private fun fetchAd() {
        if (isAvailable()) return

        val unitId = getAdId()
        loadCallback = object : AppOpenAd.AppOpenAdLoadCallback() {
            override fun onAdLoaded(ad: AppOpenAd) {
                appOpenAd = ad
                loadTime = Date().time
                trackAd(AdFormat.APP_OPEN, AdEventType.LOADED, unitId, placement)
            }

            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                appOpenAd = null
                trackAd(
                    format = AdFormat.APP_OPEN,
                    type = AdEventType.FAILED_TO_LOAD,
                    adUnitId = unitId,
                    placement = placement,
                    errorCode = loadAdError.code,
                    errorMessage = loadAdError.message
                )
            }
        }

        trackAd(AdFormat.APP_OPEN, AdEventType.REQUESTED, unitId, placement)
        AppOpenAd.load(
            app,
            unitId,
            getAdRequest(),
            loadCallback as AppOpenAd.AppOpenAdLoadCallback
        )
    }


    private fun getAdRequest(): AdRequest {
        return AdRequest.Builder().build()
    }

    private fun isAvailable(): Boolean {
        return appOpenAd != null && wasLoadTimeLessThanNHoursAgo()
    }

    private fun wasLoadTimeLessThanNHoursAgo(): Boolean {
        val dateDifference = Date().time - loadTime
        val numMilliSecondsPerHour: Long = 3600000
        return dateDifference < (numMilliSecondsPerHour * 4)
    }

    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        showAdIfAvailable()
    }

    override fun onActivityCreated(activity: Activity, p1: Bundle?) {
        currentActivity = activity
    }

    override fun onActivityDestroyed(activity: Activity) {
        if (currentActivity === activity) {
            currentActivity = null
        }
    }

    override fun onActivityPaused(p0: Activity) {
    }

    override fun onActivityResumed(activity: Activity) {
        currentActivity = activity
    }

    override fun onActivitySaveInstanceState(p0: Activity, p1: Bundle) {
    }

    override fun onActivityStarted(activity: Activity) {
        currentActivity = activity
    }

    override fun onActivityStopped(activity: Activity) {
        if (currentActivity === activity) {
            currentActivity = null
        }
    }

    companion object {
        private var adUnitId: String? = null
        private var placement: String? = null
        @SuppressLint("StaticFieldLeak")
        @Volatile
        private var instance: AppOpenAdManager? = null
        private const val TEST_UNIT_ID = "ca-app-pub-3940256099942544/9257395921"
        private var isShowingAd = false
        const val TAG = "AppOpenAdManager"


        fun initialize(
            app: Application,
            adUnitId: String? = null,
            showAd: Boolean = true,
            placement: String? = null
        ): AppOpenAdManager {
            this.adUnitId = adUnitId
            this.placement = placement
            if (instance == null) {
                instance = AppOpenAdManager(app, showAd)
            }
            instance?.fetchAd()
            return instance!!
        }

        fun getAdId(): String {
            return adUnitId ?: TEST_UNIT_ID
        }
    }
}