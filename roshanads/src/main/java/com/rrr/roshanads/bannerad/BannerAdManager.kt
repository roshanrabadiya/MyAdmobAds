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

object BannerAdManager {

    const val TAG = "BannerAds"
    private var testAdIdBanner = "ca-app-pub-3940256099942544/9214589741"

    fun showBannerAd(
        activity: Activity,
        adContainer: ViewGroup,
        adUnitId: String? = null,
        adListener: AdListener
    ) {
        val adView = AdView(activity)
        adView.setAdSize(getAdSize(activity))
        adContainer.removeAllViews()

        val wrappedListener = object: AdListener() {
            override fun onAdFailedToLoad(p0: LoadAdError) {
                super.onAdFailedToLoad(p0)
                adListener.onAdFailedToLoad(p0)
            }

            override fun onAdClosed() {
                super.onAdClosed()
                adListener.onAdClosed()
            }

            override fun onAdOpened() {
                super.onAdOpened()
                adListener.onAdOpened()
            }

            override fun onAdClicked() {
                super.onAdClicked()
                adListener.onAdClicked()
            }

            override fun onAdImpression() {
                super.onAdImpression()
                adListener.onAdImpression()
            }

            override fun onAdLoaded() {
                adListener.onAdLoaded()
            }
        }

        adView.also {
            it.adUnitId = adUnitId ?: testAdIdBanner
            it.adListener = wrappedListener
            adContainer.addView(adView)
            it.loadAd(AdRequest.Builder().build())
        }
    }

    fun destroyBanner(activity: Activity) {
        val adView = AdView(activity)
        val parentView = adView.parent
        if (parentView is ViewGroup) {
            parentView.removeView(adView)
        }
        adView.destroy()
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
            activity, (adWidthPixels / density).toInt()
        )
    }
}