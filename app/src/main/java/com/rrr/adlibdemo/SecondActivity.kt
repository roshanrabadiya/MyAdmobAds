package com.rrr.adlibdemo

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.rrr.adlibdemo.status.myadmobads.R

class SecondActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second)

        Utils.adController.showInterstitialAd(
            activity = this@SecondActivity,
            onAdClick = {
                Log.i("TAG", "showInterstitialAd: onAdClick")
            },
            onAdImpression = {
                Log.i("TAG", "showInterstitialAd: onAdImpression")
            },
            onAdShowed = {
                Log.i("TAG", "showInterstitialAd: onAdShowed")
            },
            onAdDismissed = {
                Log.i("TAG", "showInterstitialAd: onAdDismissed")
            },
            onAdFailedToShow = {
                Log.i("TAG", "showInterstitialAd: onAdFailedToShow")
            },
            noAdLoaded = {
                Log.i("TAG", "showInterstitialAd: noAdToShow")
            }
        )
    }
}