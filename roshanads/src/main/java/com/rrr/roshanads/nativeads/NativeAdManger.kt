package com.rrr.roshanads.nativeads

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.viewbinding.ViewBinding
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.rrr.roshanads.AdEventType
import com.rrr.roshanads.AdFormat
import com.rrr.roshanads.R
import com.rrr.roshanads.trackAd

object NativeAdManager {
    private val nativeAdTag = R.id.roshanads_native_ad
    private var preloadedAd: NativeAd? = null
    private var preloadedUnitId: String = ""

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
        val inflater = LayoutInflater.from(activity)
        val wrapper = Factory.create(inflater, adContainer, layoutType)

        showShimmer(wrapper, adContainer)

        val cachedUnitId = preloadedUnitId.ifEmpty { adUnitId }
        val cached = if (usePreload) pollPreloaded() else null
        if (cached != null) {
            bindAd(wrapper, cached, adContainer)
            trackAd(AdFormat.NATIVE, AdEventType.SHOWN, cachedUnitId, placement)
            onAdLoaded()
            return
        }

        loadNative(
            activity = activity,
            adUnitId = adUnitId,
            usePreload = false,
            placement = placement,
            onLoaded = { ad ->
                bindAd(wrapper, ad, adContainer)
                trackAd(AdFormat.NATIVE, AdEventType.SHOWN, adUnitId, placement)
                onAdLoaded()
            },
            onFailed = { error ->
                hideShimmer(wrapper)
                onFailed(error)
            }
        )
    }

    fun loadNative(
        activity: Activity,
        adUnitId: String,
        usePreload: Boolean,
        onLoaded: (NativeAd) -> Unit,
        onFailed: (LoadAdError) -> Unit,
        placement: String? = null
    ) {
        trackAd(AdFormat.NATIVE, AdEventType.REQUESTED, adUnitId, placement)
        AdLoader.Builder(activity, adUnitId)
            .forNativeAd { ad ->
                if (usePreload) {
                    if (preloadedAd !== ad) {
                        preloadedAd?.destroy()
                    }
                    preloadedAd = ad
                    preloadedUnitId = adUnitId
                }
                trackAd(AdFormat.NATIVE, AdEventType.LOADED, adUnitId, placement)
                onLoaded(ad)
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    trackAd(
                        format = AdFormat.NATIVE,
                        type = AdEventType.FAILED_TO_LOAD,
                        adUnitId = adUnitId,
                        placement = placement,
                        errorCode = error.code,
                        errorMessage = error.message
                    )
                    onFailed(error)
                }

                override fun onAdImpression() {
                    trackAd(AdFormat.NATIVE, AdEventType.IMPRESSION, adUnitId, placement)
                }

                override fun onAdClicked() {
                    trackAd(AdFormat.NATIVE, AdEventType.CLICKED, adUnitId, placement)
                }
            })
            .build()
            .loadAd(AdRequest.Builder().build())
    }

    fun destroy(container: ViewGroup) {
        (container.getTag(nativeAdTag) as? NativeAd)?.destroy()
        container.setTag(nativeAdTag, null)
        container.removeAllViews()
    }

    private fun pollPreloaded(): NativeAd? {
        val ad = preloadedAd
        preloadedAd = null
        return ad
    }

    private fun bindAd(
        wrapper: NativeAdBindingWrapper,
        ad: NativeAd,
        container: ViewGroup
    ) {
        (container.getTag(nativeAdTag) as? NativeAd)?.let { previous ->
            if (previous !== ad) previous.destroy()
        }
        wrapper.bind(ad)
        wrapper.root.setNativeAd(ad)
        hideShimmer(wrapper)
        container.removeAllViews()
        container.addView(wrapper.root)
        container.setTag(nativeAdTag, ad)
    }

    private fun showShimmer(wrapper: NativeAdBindingWrapper, container: ViewGroup) {
        wrapper.shimmer.visibility = View.VISIBLE
        wrapper.adContainer.visibility = View.GONE
        container.removeAllViews()
        container.addView(wrapper.root)
    }

    private fun hideShimmer(wrapper: NativeAdBindingWrapper) {
        wrapper.shimmer.visibility = View.GONE
        wrapper.adContainer.visibility = View.VISIBLE
    }
}

/** Old name kept so existing imports keep compiling. */
typealias NativeAdManger = NativeAdManager
