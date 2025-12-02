package com.rrr.roshanads.nativeads

import android.view.View
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView

interface NativeAdBindingWrapper {
    val root: NativeAdView
    val shimmer: View
    val adContainer: View
    fun bind(ad: NativeAd)
}