# Google Ads Library

A lightweight and optimized Android library for integrating Google Mobile Ads (AdMob) with easy
configuration, preload ads, adaptive layouts, and GDPR/UMP consent handling.

## 🚀 Features

- Banner, Interstitial, Rewarded video, App Open, and Native Ads support
- Preload ads for faster loading
- GDPR (UMP) Consent support
- Customizable layouts
- Easy integration
- Kotlin-first clean architecture
- Jetpack Compose banners and native ads, with the existing XML API left intact
- One ad-event stream for request, load, fail, and show

## 📦 Installation

Other apps should use **JitPack**. It builds release tag `1.1.1` from this GitHub repo and does not need a token. The same artifacts are also on GitHub Packages as `com.rrr`.

### JitPack (use this in other projects)

`settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

`app/build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.github.roshanrabadiya.MyAdmobAds:roshanads:1.1.1")
    implementation("com.google.android.gms:play-services-ads:25.4.0")

    // Only in a Compose app. This pulls in roshanads as well.
    implementation("com.github.roshanrabadiya.MyAdmobAds:roshanads-compose:1.1.1")
    implementation(platform("androidx.compose:compose-bom:2025.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.activity:activity-compose:1.13.0")
}
```

### GitHub Packages

`https://maven.pkg.github.com/roshanrabadiya/MyAdmobAds`

Put a GitHub username and a personal access token with `read:packages` in the app project's `gradle.properties` (do not commit the token):

```properties
gpr.user=YOUR_GITHUB_USERNAME
gpr.token=YOUR_GITHUB_TOKEN
```

```kotlin
maven {
    url = uri("https://maven.pkg.github.com/roshanrabadiya/MyAdmobAds")
    credentials {
        username = providers.gradleProperty("gpr.user").orNull
        password = providers.gradleProperty("gpr.token").orNull
    }
}
```

```kotlin
dependencies {
    implementation("com.rrr:roshanads:1.1.1")
    // Compose:
    implementation("com.rrr:roshanads-compose:1.1.1")
}
```

Use one repository, not both, for these artifacts. A full copy-paste setup is in [docs/INTEGRATION.md](docs/INTEGRATION.md).

## 🧩 Initialization

Add this inside `Application` class:

```kotlin
class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.IO).launch {
            MobileAds.initialize(this)
        }
    }
}
```

## 🛡 GDPR UMP Consent

### Load Consent Form

```kotlin
ConsentManager.requestConsent(
    activity = activity,
    onReady = {
        // Consent collected, or not required. Load ads here.
    }
)
```

Pass `debugGeography` and `testDeviceHashedIds` only from debuggable builds. Release builds should leave both unset so users are not forced through the EEA debug form.

## 📊 Track request, load, fail, and show

Register one listener. Every banner, interstitial, native, and app-open call reports through it, including the old XML helpers. Pass `placement` when you load or show so the same unit can be told apart by screen.

```kotlin
AdTracker.addListener { event ->
    val name = when (event.type) {
        AdEventType.REQUESTED -> "ad_request"
        AdEventType.LOADED -> "ad_loaded"
        AdEventType.FAILED_TO_LOAD -> "ad_load_failed"
        AdEventType.SHOWN -> "ad_shown"
        AdEventType.FAILED_TO_SHOW -> "ad_show_failed"
        AdEventType.IMPRESSION -> "ad_impression"
        AdEventType.CLICKED -> "ad_click"
        AdEventType.DISMISSED -> "ad_dismiss"
        AdEventType.NO_AD_READY -> "ad_not_ready"
        AdEventType.EARNED_REWARD -> "ad_reward_earned"
    }
    firebaseAnalytics.logEvent(name, bundleOf(
        "ad_format" to event.format.name,
        "ad_unit" to event.adUnitId,
        "placement" to event.placement,
        "error_code" to event.errorCode,
        "error_message" to event.errorMessage
    ))
}
```

Count fill rate as `LOADED / REQUESTED` and show rate as `SHOWN / LOADED`. Keep `IMPRESSION` separate from `SHOWN`: banners emit both when AdMob records the impression, and interstitials emit `SHOWN` when the full-screen content opens.

Logcat tag is `RoshanAds`. Per-call listeners such as `AdListener` and `onAdFailedToLoad` still run.

## 🎛 Jetpack Compose

XML `ViewGroup` calls are unchanged. Add `roshanads-compose` and host the same native XML template inside Compose:

```kotlin
val smallLayout = remember {
    AdLayoutType(
        inflate = { inflater, parent -> NativeAdLayoutSmallBinding.inflate(inflater, parent, false) },
        wrap = { binding -> SmallAdWrapper(binding) }
    )
}

Column {
    LoadInterstitialAd(adUnitId = interstitialId, placement = "home_interstitial")
    Button(onClick = {
        AdController.getInstance().showInterstitialAd(
            activity = context.findActivity(),
            placement = "home_interstitial"
        )
    }) { Text("Show interstitial") }
    NativeAd(
        adUnitId = nativeId,
        layoutType = smallLayout,
        placement = "home_native"
    )
    BannerAd(adUnitId = bannerId, placement = "home_banner")
}
```

`BannerAd` pauses, resumes, and destroys the underlying `AdView` with the Compose lifecycle. Native ads still render through `NativeAdView`, which is what AdMob requires.

## 📱 Banner Ad

```kotlin
AdLoader.loadBanner(
    activity = this,
    adContainer = adContainerView,
    adUnitId = "ca-app-pub-xxx/yyy",
    adListener = object : AdListener() {
        override fun onAdFailedToLoad(p0: LoadAdError) {
            super.onAdFailedToLoad(p0)
        }

        override fun onAdImpression() {
            super.onAdImpression()
        }

        override fun onAdLoaded() {
            super.onAdLoaded()
        }
    }
)
```

## 🎁 Rewarded video

Load after consent, then show from a button. Grant the item only in `onUserEarnedReward`. Closing the video without finishing it calls `onAdDismissed` and does not grant a reward. The next video starts loading when the current one closes.

Google test unit: `ca-app-pub-3940256099942544/5224354917`

### XML

```kotlin
adController.loadRewardedAd(
    activity = this,
    adUnitId = "ca-app-pub-3940256099942544/5224354917",
    placement = "main_rewarded",
    onAdLoaded = { },
    onAdFailedToLoad = { error -> }
)

adController.showRewardedAd(
    activity = this,
    placement = "main_rewarded",
    onUserEarnedReward = { reward ->
        // reward.amount, reward.type
    },
    onAdDismissed = { },
    onAdFailedToShow = { error -> },
    noAdLoaded = { }
)
```

### Compose

```kotlin
LoadRewardedAd(
    adUnitId = rewardedId,
    placement = "compose_rewarded"
)

Button(onClick = {
    AdController.getInstance().showRewardedAd(
        activity = context.findActivity(),
        placement = "compose_rewarded",
        onUserEarnedReward = { reward -> }
    )
}) { Text("Show rewarded video") }
```

`EARNED_REWARD` on `AdTracker` includes `rewardType` and `rewardAmount`.

## 🎬 Interstitial Ad

To load Interstitial Ad

```kotlin
loadInterstitialAd(
    activity = this,
    adUnitId = "ca-app-pub-xxx/yyy",
    onAdLoaded = {},
    onAdFailedToLoad = { e -> }
)
```

To show Interstitial Ad

```kotlin
showInterstitialAd(
    activity = this,
    onAdClick = {},
    onAdImpression = {},
    onAdShowed = {},
    onAdDismissed = {},
    onAdFailedToShow = { e -> },
    noAdLoaded = {}
)
```

To show Interstitial Capping Ad

```kotlin
showCappingInterstitialAd(
    activity = this,
    adUnitId = "ca-app-pub-xxx/yyy",
    onAdDismissed = { },
    onAdFailedToShow = { e -> }
)
```

## 🎨 Native Ad

To load preload Native Ad

```kotlin
loadNativeAd(
    activity = this,
    adUnitId = "ca-app-pub-xxx/yyy",
    usePreload = true,
    onLoaded = { },
    onFailed = { e -> }
)
```

To show Native Ad

```kotlin
showNativeAd(
    activity = this,
    adContainer = adContainerView,
    layoutType = yourCustomNativeAdLayout,
    adUnitId = "ca-app-pub-xxx/yyy",
    usePreload = false, // if you want show preloaded then pass "true"
    onAdLoaded = {},
    onFailed = { e -> },
)
```

## 🧪 Testing Ads

Use Google test ad unit IDs:
https://developers.google.com/admob/android/test-ads

## 📝 Release Notes

Version 1.0.0 - December 2, 2025

```
1.0.0
```

## 🚀 New Features

```
- Added Banner Ads
- Added Interstitial Ads
- Added Native Ads support
- Add App open Ads support
```

Version 1.0.1 - December 7, 2025

```
1.0.1
```
## 🚀 New Features

```
- Add Interstitial Capping Ad
- Add Preload Interstitial Ad
- Pre load Native Ad
```

Version 1.1.1 (Latest) - December 20, 2026

```
1.1.1
```

## 🚀 Release

```
- Published roshanads and roshanads-compose for other Android projects
- JitPack coordinate com.github.roshanrabadiya.MyAdmobAds (no token)
- GitHub Packages coordinate com.rrr:roshanads:1.1.1 and com.rrr:roshanads-compose:1.1.1
- AdMob and UMP are API dependencies, so public ad types resolve in the app
```

Version 1.1.0 - October 17, 2026

```
1.1.0
```

## 🚀 Upgrade Library
```
- Upgrade playServicesAds library version 24.7.0 -> 25.4.0
- Upgrade androidx-activity library version 1.11.0 -> 1.13.0
```

## 🚀 New Features
```
- Jetpack Compose module (BannerAd, NativeAd, LoadInterstitialAd)
- AdTracker events for request, loaded, failed to load, shown, and impression
- Optional placement on every load and show call
- UMP debug geography is no longer forced for every user
- Rewarded video ads for XML and Compose
```

## 📜 License

MIT License

