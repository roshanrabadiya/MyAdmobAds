package com.rrr.adlibdemo

import com.google.android.gms.ads.nativead.NativeAd
import com.rrr.adlibdemo.status.myadmobads.databinding.NativeAdLayoutSmallBinding
import com.rrr.roshanads.nativeads.NativeAdBindingWrapper

class SmallAdWrapper(
    private val binding: NativeAdLayoutSmallBinding
) : NativeAdBindingWrapper {

    override val root = binding.nativeAdView
    override val shimmer = binding.shimmerCtn
    override val adContainer = binding.adContainer

    override fun bind(ad: NativeAd) {

        root.iconView = binding.adIcon
        root.headlineView = binding.adHeadline
        root.bodyView = binding.adBody
        root.callToActionView = binding.adCallToAction

        binding.adHeadline.text = ad.headline
        binding.adBody.text = ad.body
        binding.adCallToAction.text = ad.callToAction
        binding.adIcon.setImageDrawable(ad.icon?.drawable)
    }
}