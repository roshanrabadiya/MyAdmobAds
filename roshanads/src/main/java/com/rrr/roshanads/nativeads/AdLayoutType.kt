package com.rrr.roshanads.nativeads

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.viewbinding.ViewBinding

class AdLayoutType<VB : ViewBinding>(
    val inflate: (LayoutInflater, ViewGroup) -> VB,
    val wrap: (VB) -> NativeAdBindingWrapper
)