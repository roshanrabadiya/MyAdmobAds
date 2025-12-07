package com.rrr.adlibdemo

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.LoadAdError
import com.rrr.adlibdemo.status.myadmobads.R
import com.rrr.roshanads.ConsentManager

class MainActivity : AppCompatActivity() {

    private var preLoadNative = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        ConsentManager.checkAndRequestConsent(
            activity = this,
            onReady = {
                Utils.adController.showBannerAd(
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
                            Log.i("TAG", "onAdImpression")
                        }

                        override fun onAdLoaded() {
                            super.onAdLoaded()
                            Log.i("TAG", "onAdLoaded")
                        }
                    }
                )
            }
        )

        findViewById<Button>(R.id.btnNext).setOnClickListener {
            startActivity(
                Intent(this@MainActivity, SecondActivity::class.java)
            )
        }

        findViewById<Button>(R.id.btnNativeAd).setOnClickListener {
            startActivity(
                Intent(this@MainActivity, ThirdActivity::class.java).apply {
                    putExtra("preloadNative", preLoadNative)
                }
            )
        }

        findViewById<Button>(R.id.btnPreLoadNative).setOnClickListener {
            Utils.adController.loadNativeAd(
                activity = this@MainActivity,
                adUnitId = "ca-app-pub-3940256099942544/2247696110",
                usePreload = true,
                onLoaded = {
                    Log.i("TAG", "NativeAd onAdLoaded")
                    preLoadNative = true
                    Toast.makeText(this@MainActivity, "Native Ad Loaded", Toast.LENGTH_SHORT).show()
                },
                onFailed = {
                    Log.i("TAG", "NativeAd onFailed")
                    preLoadNative = false
                    Toast.makeText(this@MainActivity, "Native Ad Fail Loaded", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        ConsentManager.checkAndRequestConsent(
            activity = this,
            onReady = {
                Utils.adController.loadInterstitialAd(
                    activity = this@MainActivity,
                    adUnitId = getString(R.string.app_interstitial_id),
                    onAdLoaded = {
                        Log.i("TAG", "loadInterstitialAd: onAdLoaded")
                    },
                    onAdFailedToLoad = {
                        Log.i("TAG", "loadInterstitialAd: onAdFailedToLoad")
                    }
                )
            })
    }
}