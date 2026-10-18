package com.rrr.roshanads

/**
 * One full-screen ad at a time. Rewarded, interstitial, and app-open ads are
 * one-shot objects, so a second [tryAcquire] must fail until [release].
 */
internal object FullScreenAdGate {
    private var owner: Any? = null

    fun tryAcquire(owner: Any): Boolean = synchronized(this) {
        if (this.owner != null) return false
        this.owner = owner
        true
    }

    fun release(owner: Any) = synchronized(this) {
        if (this.owner === owner) this.owner = null
    }
}
