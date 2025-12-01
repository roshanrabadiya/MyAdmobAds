package com.rrr.adlibdemo

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.rrr.adlibdemo.status.myadmobads.R
import com.rrr.adlibdemo.status.myadmobads.databinding.NativeAdLayoutMediumBinding
import com.rrr.adlibdemo.status.myadmobads.databinding.NativeAdLayoutSmallBinding
import com.rrr.roshanads.nativeads.AdLayoutType

class ThirdActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_third)

        val smallAdLayout = AdLayoutType(
            inflate = { inflater, parent ->
                NativeAdLayoutSmallBinding.inflate(inflater, parent, false)
            },
            wrap = { binding ->
                SmallAdWrapper(binding)
            }
        )

        Utils.adController.showNativeAd(
            activity = this@ThirdActivity,
            adContainer = findViewById(R.id.adContainer),
            layoutType = smallAdLayout,
            adUnitId = "ca-app-pub-3940256099942544/2247696110",
            usePreload = false,
            onAdLoaded = {
                Log.i("TAG", "NativeAd onAdLoaded")
            },
            onFailed = {
                Log.i("TAG", "NativeAd onFailed")
            },
        )

        val mediumAdLayout = AdLayoutType(
            inflate = { inflater, parent ->
                NativeAdLayoutMediumBinding.inflate(inflater, parent, false)
            },
            wrap = { binding ->
                MediumAdWrapper(binding)
            }
        )

        Utils.adController.showNativeAd(
            activity = this@ThirdActivity,
            adContainer = findViewById(R.id.adMediumContainer),
            layoutType = mediumAdLayout,
            adUnitId = "ca-app-pub-3940256099942544/2247696110",
            usePreload = false,
            onAdLoaded = {
                Log.i("TAG", "NativeAd onAdLoaded")
            },
            onFailed = {
                Log.i("TAG", "NativeAd onFailed")
            },
        )
    }
}