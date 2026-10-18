package com.rrr.adlibdemo

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rrr.adlibdemo.status.myadmobads.R
import com.rrr.adlibdemo.status.myadmobads.databinding.NativeAdLayoutSmallBinding
import com.rrr.roshanads.AdController
import com.rrr.roshanads.compose.BannerAd
import com.rrr.roshanads.compose.LoadInterstitialAd
import com.rrr.roshanads.compose.LoadRewardedAd
import com.rrr.roshanads.compose.NativeAd
import com.rrr.roshanads.findActivity
import com.rrr.roshanads.nativeads.AdLayoutType
import androidx.compose.ui.res.stringResource

class ComposeAdsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ComposeAdsScreen()
            }
        }
    }
}

@Composable
private fun ComposeAdsScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val interstitialId = stringResource(R.string.app_interstitial_id)
    val rewardedId = stringResource(R.string.app_rewarded_id)
    val smallLayout = remember {
        AdLayoutType(
            inflate = { inflater, parent ->
                NativeAdLayoutSmallBinding.inflate(inflater, parent, false)
            },
            wrap = { binding -> SmallAdWrapper(binding) }
        )
    }

    LoadInterstitialAd(
        adUnitId = interstitialId,
        placement = "compose_interstitial"
    )
    LoadRewardedAd(
        adUnitId = rewardedId,
        placement = "compose_rewarded"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Compose ads", style = MaterialTheme.typography.headlineSmall)
        Button(onClick = {
            AdController.getInstance().showRewardedAd(
                activity = context.findActivity(),
                placement = "compose_rewarded",
                onUserEarnedReward = { reward ->
                    Toast.makeText(
                        context,
                        "Reward earned: ${reward.amount} ${reward.type}",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                noAdLoaded = {
                    Toast.makeText(context, "Rewarded ad not ready", Toast.LENGTH_SHORT).show()
                }
            )
        }) {
            Text("Show rewarded video")
        }
        Button(onClick = {
            AdController.getInstance().showInterstitialAd(
                activity = context.findActivity(),
                placement = "compose_interstitial",
                noAdLoaded = {
                    Toast.makeText(context, "Interstitial not ready", Toast.LENGTH_SHORT).show()
                }
            )
        }) {
            Text("Show interstitial")
        }
        NativeAd(
            adUnitId = "ca-app-pub-3940256099942544/2247696110",
            layoutType = smallLayout,
            placement = "compose_native"
        )
        BannerAd(
            adUnitId = "ca-app-pub-3940256099942544/9214589741",
            placement = "compose_banner"
        )
    }
}
