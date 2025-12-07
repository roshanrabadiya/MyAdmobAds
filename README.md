# Google Ads Library

A lightweight and optimized Android library for integrating Google Mobile Ads (AdMob) with easy
configuration, preload ads, adaptive layouts, and GDPR/UMP consent handling.

## 🚀 Features

- Banner, Interstitial, App Open, and Native Ads support
- Preload ads for faster loading
- GDPR (UMP) Consent support
- Customizable layouts
- Easy integration
- Kotlin-first clean architecture

## 📦 Installation

### Step 1: Add Maven Repository

```gradle
allprojects {
    repositories {
        mavenCentral()
        google()
    }
}
```

### Step 2: Add Dependency

```gradle
dependencies {
    implementation("com.rrr:roshanads:1.0.0")
    implementation("com.google.android.gms:play-services-ads:24.7.0")
}
```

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
        // Consent collected
    }
)
```

To show consent only on first launch, store a flag in SharedPreferences.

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

Version 1.0.1 (Latest) - December 7, 2025

```
1.0.1
```

## 🚀 New Features

```
- Add Interstitial Capping Ad
- Add Preload Interstitial Ad
- Pre load Native Ad
```

## 📜 License

MIT License

