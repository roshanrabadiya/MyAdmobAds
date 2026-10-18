package com.rrr.roshanads.rewardedad

import android.app.Activity
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardItem
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.rrr.roshanads.AdEventType
import com.rrr.roshanads.AdFormat
import com.rrr.roshanads.FullScreenAdGate
import com.rrr.roshanads.trackAd

object RewardedAdManager {
    const val TAG = "RewardedAds"
    private const val TEST_AD_REWARDED = "ca-app-pub-3940256099942544/5224354917"

    private var rewardedAd: RewardedAd? = null
    private var loadedUnitId: String = ""

    fun loadRewardedAd(
        activity: Activity,
        adUnitId: String = TEST_AD_REWARDED,
        onAdLoaded: () -> Unit = {},
        onAdFailedToLoad: (error: LoadAdError) -> Unit = {},
        placement: String? = null
    ) {
        val unitId = adUnitId.ifBlank { TEST_AD_REWARDED }
        loadedUnitId = unitId
        trackAd(AdFormat.REWARDED, AdEventType.REQUESTED, unitId, placement)
        RewardedAd.load(
            activity,
            unitId,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    trackAd(
                        format = AdFormat.REWARDED,
                        type = AdEventType.FAILED_TO_LOAD,
                        adUnitId = unitId,
                        placement = placement,
                        errorCode = error.code,
                        errorMessage = error.message
                    )
                    onAdFailedToLoad(error)
                }

                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    loadedUnitId = unitId
                    trackAd(AdFormat.REWARDED, AdEventType.LOADED, unitId, placement)
                    onAdLoaded()
                }
            }
        )
    }

    fun showRewardedAd(
        activity: Activity,
        onUserEarnedReward: (reward: RewardItem) -> Unit,
        onAdClick: () -> Unit = {},
        onAdImpression: () -> Unit = {},
        onAdShowed: () -> Unit = {},
        onAdDismissed: () -> Unit = {},
        onAdFailedToShow: (error: AdError) -> Unit = {},
        noAdLoaded: () -> Unit = {},
        placement: String? = null
    ) {
        val ad = rewardedAd
        val unitId = loadedUnitId.ifBlank { TEST_AD_REWARDED }
        if (ad == null) {
            trackAd(AdFormat.REWARDED, AdEventType.NO_AD_READY, unitId, placement)
            noAdLoaded()
            return
        }
        if (!FullScreenAdGate.tryAcquire(ad)) return
        rewardedAd = null

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdClicked() {
                trackAd(AdFormat.REWARDED, AdEventType.CLICKED, unitId, placement)
                onAdClick()
            }

            override fun onAdImpression() {
                trackAd(AdFormat.REWARDED, AdEventType.IMPRESSION, unitId, placement)
                onAdImpression()
            }

            override fun onAdShowedFullScreenContent() {
                trackAd(AdFormat.REWARDED, AdEventType.SHOWN, unitId, placement)
                onAdShowed()
            }

            override fun onAdDismissedFullScreenContent() {
                FullScreenAdGate.release(ad)
                trackAd(AdFormat.REWARDED, AdEventType.DISMISSED, unitId, placement)
                onAdDismissed()
                if (!activity.isFinishing && !activity.isDestroyed) {
                    loadRewardedAd(activity = activity, adUnitId = unitId, placement = placement)
                }
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                FullScreenAdGate.release(ad)
                trackAd(
                    format = AdFormat.REWARDED,
                    type = AdEventType.FAILED_TO_SHOW,
                    adUnitId = unitId,
                    placement = placement,
                    errorCode = error.code,
                    errorMessage = error.message
                )
                onAdFailedToShow(error)
                if (!activity.isFinishing && !activity.isDestroyed) {
                    loadRewardedAd(activity = activity, adUnitId = unitId, placement = placement)
                }
            }
        }

        try {
            ad.show(activity) { reward ->
                trackAd(
                    format = AdFormat.REWARDED,
                    type = AdEventType.EARNED_REWARD,
                    adUnitId = unitId,
                    placement = placement,
                    rewardType = reward.type,
                    rewardAmount = reward.amount
                )
                onUserEarnedReward(reward)
            }
        } catch (error: RuntimeException) {
            FullScreenAdGate.release(ad)
            throw error
        }
    }
}
