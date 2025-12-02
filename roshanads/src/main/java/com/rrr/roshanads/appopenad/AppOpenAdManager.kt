package com.rrr.roshanads.appopenad

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application
import android.os.Bundle
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.appopen.AppOpenAd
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
        if (showAd) {
            if (!isShowingAd && isAvailable()) {
                val fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        super.onAdDismissedFullScreenContent()
                        appOpenAd = null
                        isShowingAd = false
                        fetchAd()
                    }

                    override fun onAdShowedFullScreenContent() {
                        super.onAdShowedFullScreenContent()
                        isShowingAd = true
                    }
                }
                appOpenAd?.apply {
                    setFullScreenContentCallback(fullScreenContentCallback)
                    currentActivity?.let {
                        show(it)
                    }
                }
            }
        }
    }

    private fun fetchAd() {
        if (isAvailable()) {
            return
        }

        loadCallback = object : AppOpenAd.AppOpenAdLoadCallback() {
            override fun onAdLoaded(ad: AppOpenAd) {
                super.onAdLoaded(ad)
                appOpenAd = ad
                loadTime = Date().time
            }

        }

        val request = getAdRequest()
        AppOpenAd.load(
            app, getAdId(), request, loadCallback as AppOpenAd.AppOpenAdLoadCallback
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
        @SuppressLint("StaticFieldLeak")
        @Volatile
        private var instance: AppOpenAdManager? = null
        private const val TEST_UNIT_ID = "ca-app-pub-3940256099942544/9257395921"
        private var isShowingAd = false
        const val TAG = "AppOpenAdManager"


        fun initialize(
            app: Application,
            adUnitId: String? = null,
            showAd: Boolean = true
        ): AppOpenAdManager {
            this.adUnitId = adUnitId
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