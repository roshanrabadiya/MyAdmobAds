package com.rrr.adlibdemo

import com.google.android.gms.ads.nativead.NativeAd
import com.rrr.adlibdemo.status.myadmobads.databinding.NativeAdLayoutMediumBinding
import com.rrr.adlibdemo.status.myadmobads.databinding.NativeAdLayoutSmallBinding
import com.rrr.roshanads.nativeads.NativeAdBindingWrapper

class MediumAdWrapper(
    private val binding: NativeAdLayoutMediumBinding
) : NativeAdBindingWrapper {

    override val root = binding.nativeAdView
    override val shimmer = binding.shimmerCtn
    override val adContainer = binding.adContainer

    override fun bind(ad: NativeAd) {
        root.iconView = binding.adIcon
        root.headlineView = binding.adHeadline
        root.bodyView = binding.adBody
        root.callToActionView = binding.adCallToAction
        root.mediaView = binding.adMedia

        binding.blurMedia.setBlurRadius(2f)
        binding.blurMedia.setScaleFactor(0.1f)
        binding.blurMedia.setCornerRadius(20f)
        binding.blurMedia.setNativeAd(ad)

        binding.adHeadline.text = ad.headline
        binding.adBody.text = ad.body
        binding.adCallToAction.text = ad.callToAction
        binding.adIcon.setImageDrawable(ad.icon?.drawable)
        binding.adMedia.mediaContent = ad.mediaContent
    }
}