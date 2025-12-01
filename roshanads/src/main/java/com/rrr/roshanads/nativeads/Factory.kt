package com.rrr.roshanads.nativeads

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.viewbinding.ViewBinding

object Factory {
    fun <VB : ViewBinding> create(
        inflater: LayoutInflater,
        parent: ViewGroup,
        type: AdLayoutType<VB>
    ): NativeAdBindingWrapper {

        val binding = type.inflate(inflater, parent)
        return type.wrap(binding)
    }
}