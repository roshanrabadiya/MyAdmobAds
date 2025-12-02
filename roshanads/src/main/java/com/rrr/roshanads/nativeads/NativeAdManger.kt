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

object NativeAdManger {
    private var preloadedAd: NativeAd? = null

    fun <VB : ViewBinding> showNativeAd(
        activity: Activity,
        adContainer: ViewGroup,
        layoutType: AdLayoutType<VB>,
        adUnitId: String,
        usePreload: Boolean = false,
        onAdLoaded: () -> Unit = {},
        onFailed: (LoadAdError) -> Unit = {}
    ) {
        val inflater = LayoutInflater.from(activity)

        // Build wrapper from layout type
        val wrapper = Factory.create(inflater, adContainer, layoutType)
        val adView = wrapper.root

        showShimmer(wrapper, adContainer)

        // Use preloaded ad if available
        if (usePreload && preloadedAd != null) {
            bindAd(wrapper, preloadedAd!!, adContainer)
            onAdLoaded()
            return
        }

        // Normal load
        loadNative(
            activity = activity,
            adUnitId = adUnitId,
            usePreload = usePreload,
            onLoaded = { ad ->
                bindAd(wrapper, ad, adContainer)
                onAdLoaded()
            },
            onFailed = {
                hideShimmer(wrapper)
                onFailed(it)
            }
        )
    }

    private fun loadNative(
        activity: Activity,
        adUnitId: String,
        usePreload: Boolean,
        onLoaded: (NativeAd) -> Unit,
        onFailed: (LoadAdError) -> Unit
    ) {
        AdLoader.Builder(activity, adUnitId)
            .forNativeAd { ad ->
                if (usePreload && preloadedAd == null) preloadedAd = ad
                else onLoaded(ad)
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    onFailed(error)
                }
            })
            .build()
            .loadAd(AdRequest.Builder().build())
    }

    private fun bindAd(
        wrapper: NativeAdBindingWrapper,
        ad: NativeAd,
        container: ViewGroup
    ) {
        wrapper.bind(ad)
        wrapper.root.setNativeAd(ad)

        hideShimmer(wrapper)

        container.removeAllViews()
        container.addView(wrapper.root)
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