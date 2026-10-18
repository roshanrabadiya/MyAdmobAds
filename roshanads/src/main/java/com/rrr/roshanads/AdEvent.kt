package com.rrr.roshanads

import android.util.Log
import java.util.concurrent.CopyOnWriteArrayList

enum class AdFormat {
    BANNER,
    INTERSTITIAL,
    INTERSTITIAL_BACK,
    NATIVE,
    APP_OPEN,
    REWARDED
}

/**
 * Lifecycle of one ad. A healthy ad walks
 * [REQUESTED] -> [LOADED] -> [SHOWN] -> [IMPRESSION].
 * [FAILED_TO_LOAD] replaces [LOADED]. [FAILED_TO_SHOW] replaces [SHOWN].
 */
enum class AdEventType {
    REQUESTED,
    LOADED,
    FAILED_TO_LOAD,
    SHOWN,
    FAILED_TO_SHOW,
    IMPRESSION,
    CLICKED,
    DISMISSED,
    NO_AD_READY,
    EARNED_REWARD
}

data class AdEvent(
    val format: AdFormat,
    val type: AdEventType,
    val adUnitId: String,
    val placement: String? = null,
    val errorCode: Int? = null,
    val errorMessage: String? = null,
    val rewardType: String? = null,
    val rewardAmount: Int? = null,
    val timestampMillis: Long = System.currentTimeMillis()
)

fun interface AdEventListener {
    fun onAdEvent(event: AdEvent)
}

/**
 * Process-wide stream of ad requests, load results, and shows.
 * Register once from [android.app.Application.onCreate] and forward events
 * to analytics. Existing per-call callbacks still run.
 */
object AdTracker {
    private const val TAG = "RoshanAds"
    private val listeners = CopyOnWriteArrayList<AdEventListener>()

    fun addListener(listener: AdEventListener) {
        listeners.addIfAbsent(listener)
    }

    fun removeListener(listener: AdEventListener) {
        listeners.remove(listener)
    }

    fun clearListeners() {
        listeners.clear()
    }

    internal fun track(event: AdEvent) {
        Log.d(
            TAG,
            "${event.format} ${event.type} unit=${event.adUnitId} " +
                "placement=${event.placement} error=${event.errorCode} ${event.errorMessage.orEmpty()} " +
                "reward=${event.rewardAmount ?: ""} ${event.rewardType.orEmpty()}"
        )
        listeners.forEach { listener ->
            runCatching { listener.onAdEvent(event) }
                .onFailure { Log.w(TAG, "Ad listener threw", it) }
        }
    }
}

internal fun trackAd(
    format: AdFormat,
    type: AdEventType,
    adUnitId: String,
    placement: String? = null,
    errorCode: Int? = null,
    errorMessage: String? = null,
    rewardType: String? = null,
    rewardAmount: Int? = null
) {
    AdTracker.track(
        AdEvent(
            format = format,
            type = type,
            adUnitId = adUnitId,
            placement = placement,
            errorCode = errorCode,
            errorMessage = errorMessage,
            rewardType = rewardType,
            rewardAmount = rewardAmount
        )
    )
}
