package com.rrr.adlibdemo

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.LoadAdError
import com.rrr.adlibdemo.status.myadmobads.R
import com.rrr.roshanads.AdController
import com.rrr.roshanads.bannerad.BannerAdManager

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        BannerAdManager.showBannerAd(
            activity = this@MainActivity,
            adContainer = findViewById(R.id.banner_container),
            adUnitId = "ca-app-pub-3940256099942544/9214589741",
            adListener = object : AdListener() {
                override fun onAdFailedToLoad(p0: LoadAdError) {
                    super.onAdFailedToLoad(p0)
                    Log.i("TAG", "onAdFailedToLoad")
                }

                override fun onAdImpression() {
                    super.onAdImpression()
                }

                override fun onAdLoaded() {
                    Log.i("TAG", "onAdLoaded")
                }
            }
        )
    }
}