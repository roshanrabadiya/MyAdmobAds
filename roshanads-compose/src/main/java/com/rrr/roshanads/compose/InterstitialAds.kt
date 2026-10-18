package com.rrr.roshanads.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.ads.LoadAdError
import com.rrr.roshanads.AdController
import com.rrr.roshanads.findActivity

/**
 * Preloads an interstitial once per [adUnitId]. Call [AdController.showInterstitialAd]
 * from a click handler when you want to show it. Showing stays imperative because a
 * full-screen ad is not a composable slot.
 */
@Composable
fun LoadInterstitialAd(
    adUnitId: String,
    placement: String? = null,
    onAdLoaded: () -> Unit = {},
    onAdFailedToLoad: (LoadAdError) -> Unit = {}
) {
    val activity = LocalContext.current.findActivity()
    val onLoadedState = rememberUpdatedState(onAdLoaded)
    val onFailedState = rememberUpdatedState(onAdFailedToLoad)
    LaunchedEffect(adUnitId, placement) {
        AdController.getInstance().loadInterstitialAd(
            activity = activity,
            adUnitId = adUnitId,
            onAdLoaded = { onLoadedState.value.invoke() },
            onAdFailedToLoad = { onFailedState.value.invoke(it) },
            placement = placement
        )
    }
}
