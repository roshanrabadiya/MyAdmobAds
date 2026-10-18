package com.rrr.roshanads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper

fun Context.findActivity(): Activity {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    error("Ads must be hosted by an Activity. Compose this inside a ComponentActivity.")
}
