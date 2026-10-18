package com.rrr.roshanads.bannerad

import android.app.Activity
import android.os.Build
import android.view.ViewGroup
import android.view.WindowMetrics
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.rrr.roshanads.AdEventType
import com.rrr.roshanads.AdFormat
import com.rrr.roshanads.trackAd
import java.util.Collections
import java.util.WeakHashMap

object BannerAdManager {

    const val TAG = "BannerAds"
    private const val TEST_AD_ID_BANNER = "ca-app-pub-3940256099942544/9214589741"

    private val liveAds = Collections.synchronizedMap(WeakHashMap<ViewGroup, AdView>())

    fun showBannerAd(
        activity: Activity,
        adContainer: ViewGroup,
        adUnitId: String? = null,
        adListener: AdListener,
        placement: String? = null
    ) {
        destroyBanner(adContainer)

        val unitId = adUnitId ?: TEST_AD_ID_BANNER
        val adView = AdView(activity).apply {
            setAdSize(getAdSize(activity))
            this.adUnitId = unitId
        }
        adView.adListener = object : AdListener() {
            override fun onAdFailedToLoad(error: LoadAdError) {
                trackAd(
                    format = AdFormat.BANNER,
                    type = AdEventType.FAILED_TO_LOAD,
                    adUnitId = unitId,
                    placement = placement,
                    errorCode = error.code,
                    errorMessage = error.message
                )
                adListener.onAdFailedToLoad(error)
            }

            override fun onAdLoaded() {
                trackAd(
                    format = AdFormat.BANNER,
                    type = AdEventType.LOADED,
                    adUnitId = unitId,
                    placement = placement
                )
                adListener.onAdLoaded()
            }

            override fun onAdImpression() {
                trackAd(
                    format = AdFormat.BANNER,
                    type = AdEventType.SHOWN,
                    adUnitId = unitId,
                    placement = placement
                )
                trackAd(
                    format = AdFormat.BANNER,
                    type = AdEventType.IMPRESSION,
                    adUnitId = unitId,
                    placement = placement
                )
                adListener.onAdImpression()
            }

            override fun onAdClicked() {
                trackAd(
                    format = AdFormat.BANNER,
                    type = AdEventType.CLICKED,
                    adUnitId = unitId,
                    placement = placement
                )
                adListener.onAdClicked()
            }

            override fun onAdOpened() {
                adListener.onAdOpened()
            }

            override fun onAdClosed() {
                trackAd(
                    format = AdFormat.BANNER,
                    type = AdEventType.DISMISSED,
                    adUnitId = unitId,
                    placement = placement
                )
                adListener.onAdClosed()
            }
        }

        adContainer.removeAllViews()
        adContainer.addView(adView)
        liveAds[adContainer] = adView
        trackAd(
            format = AdFormat.BANNER,
            type = AdEventType.REQUESTED,
            adUnitId = unitId,
            placement = placement
        )
        adView.loadAd(AdRequest.Builder().build())
    }

    fun pauseBanner(adContainer: ViewGroup) {
        liveAds[adContainer]?.pause()
    }

    fun resumeBanner(adContainer: ViewGroup) {
        liveAds[adContainer]?.resume()
    }

    fun destroyBanner(adContainer: ViewGroup) {
        val adView = liveAds.remove(adContainer) ?: return
        (adView.parent as? ViewGroup)?.removeView(adView)
        adView.destroy()
    }

    fun destroyBanner(activity: Activity) {
        val containers = synchronized(liveAds) {
            liveAds.keys.filter { container ->
                container.context == activity || liveAds[container]?.context == activity
            }.toList()
        }
        containers.forEach(::destroyBanner)
    }

    private fun getAdSize(activity: Activity): AdSize {
        val displayMetrics = activity.resources.displayMetrics
        val adWidthPixels = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val windowMetrics: WindowMetrics = activity.windowManager.currentWindowMetrics
            windowMetrics.bounds.width()
        } else {
            displayMetrics.widthPixels
        }
        val density = displayMetrics.density
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
            activity,
            (adWidthPixels / density).toInt()
        )
    }
}
