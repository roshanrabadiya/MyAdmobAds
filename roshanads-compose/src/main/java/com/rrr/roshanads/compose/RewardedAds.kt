package com.rrr.roshanads.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.ads.LoadAdError
import com.rrr.roshanads.AdController
import com.rrr.roshanads.findActivity

/**
 * Preloads a rewarded video once per [adUnitId]. Show it from a click with
 * [AdController.showRewardedAd]. Grant the reward only in `onUserEarnedReward`.
 */
@Composable
fun LoadRewardedAd(
    adUnitId: String,
    placement: String? = null,
    onAdLoaded: () -> Unit = {},
    onAdFailedToLoad: (LoadAdError) -> Unit = {}
) {
    val activity = LocalContext.current.findActivity()
    val onLoadedState = rememberUpdatedState(onAdLoaded)
    val onFailedState = rememberUpdatedState(onAdFailedToLoad)
    LaunchedEffect(adUnitId, placement) {
        AdController.getInstance().loadRewardedAd(
            activity = activity,
            adUnitId = adUnitId,
            onAdLoaded = { onLoadedState.value.invoke() },
            onAdFailedToLoad = { onFailedState.value.invoke(it) },
            placement = placement
        )
    }
}
