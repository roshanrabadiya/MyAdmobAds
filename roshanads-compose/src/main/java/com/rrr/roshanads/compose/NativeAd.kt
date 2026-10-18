package com.rrr.roshanads.compose

import android.widget.FrameLayout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.viewbinding.ViewBinding
import com.google.android.gms.ads.LoadAdError
import com.rrr.roshanads.AdController
import com.rrr.roshanads.findActivity
import com.rrr.roshanads.nativeads.AdLayoutType
import com.rrr.roshanads.nativeads.NativeAdManager

/**
 * Shows a native ad inside Compose using the same XML [AdLayoutType] templates
 * as [AdController.showNativeAd]. Google requires a [com.google.android.gms.ads.nativead.NativeAdView],
 * so the template stays a ViewBinding layout and Compose only hosts it.
 */
@Composable
fun <VB : ViewBinding> NativeAd(
    adUnitId: String,
    layoutType: AdLayoutType<VB>,
    modifier: Modifier = Modifier,
    usePreload: Boolean = false,
    placement: String? = null,
    onAdLoaded: () -> Unit = {},
    onFailed: (LoadAdError) -> Unit = {}
) {
    val activity = LocalContext.current.findActivity()
    val onLoadedState = rememberUpdatedState(onAdLoaded)
    val onFailedState = rememberUpdatedState(onFailed)

    key(adUnitId, usePreload, placement) {
        AndroidView(
            modifier = modifier.fillMaxWidth(),
            factory = { context ->
                FrameLayout(context).also { container ->
                    AdController.getInstance().showNativeAd(
                        activity = activity,
                        adContainer = container,
                        layoutType = layoutType,
                        adUnitId = adUnitId,
                        usePreload = usePreload,
                        onAdLoaded = { onLoadedState.value.invoke() },
                        onFailed = { onFailedState.value.invoke(it) },
                        placement = placement
                    )
                }
            },
            onRelease = NativeAdManager::destroy
        )
    }
}
