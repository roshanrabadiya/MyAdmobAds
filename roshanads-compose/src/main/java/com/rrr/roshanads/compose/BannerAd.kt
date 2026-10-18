package com.rrr.roshanads.compose

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.ads.AdListener
import com.rrr.roshanads.AdController
import com.rrr.roshanads.bannerad.BannerAdManager
import com.rrr.roshanads.findActivity

/**
 * Adaptive banner hosted in Compose. The same [AdController.showBannerAd] path
 * used by XML layouts loads the ad, so load and show events still reach [com.rrr.roshanads.AdTracker].
 *
 * Put this inside a [androidx.activity.ComponentActivity]. The composable pauses,
 * resumes, and destroys the [com.google.android.gms.ads.AdView] with the lifecycle.
 */
@Composable
fun BannerAd(
    adUnitId: String?,
    modifier: Modifier = Modifier,
    placement: String? = null,
    adListener: AdListener = object : AdListener() {}
) {
    val activity = LocalContext.current.findActivity()
    val lifecycleOwner = LocalLifecycleOwner.current

    key(adUnitId, placement) {
        val holder = remember { BannerHolder() }
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                val container = holder.view ?: return@LifecycleEventObserver
                when (event) {
                    Lifecycle.Event.ON_PAUSE -> BannerAdManager.pauseBanner(container)
                    Lifecycle.Event.ON_RESUME -> BannerAdManager.resumeBanner(container)
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
        AndroidView(
            modifier = modifier,
            factory = { context ->
                FrameLayout(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    holder.view = this
                    AdController.getInstance().showBannerAd(
                        activity = activity,
                        adContainer = this,
                        adUnitId = adUnitId,
                        adListener = adListener,
                        placement = placement
                    )
                }
            },
            onRelease = { frame -> BannerAdManager.destroyBanner(frame) }
        )
    }
}

private class BannerHolder {
    var view: FrameLayout? = null
}
