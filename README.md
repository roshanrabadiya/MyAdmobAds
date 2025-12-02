# Google Ads Library

A lightweight and optimized Android library for integrating Google Mobile Ads (AdMob) with easy configuration, preload ads, adaptive layouts, and GDPR/UMP consent handling.

---

## 🚀 Features

- Banner, Interstitial, App Open, and Native Ads support
- Preload ads for faster loading
- GDPR (UMP) Consent support
- Customizable layouts
- Easy integration
- Kotlin-first clean architecture

---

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

---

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

---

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

---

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

---

## 🎬 Interstitial Ad

```kotlin
loadInterstitialAd(
    activity = this,
    adUnitId = "ca-app-pub-xxx/yyy",
    onAdLoaded = {},
    onAdFailedToLoad = {}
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
    onAdFailedToShow = {},
    noAdToShow = {}
)
```

---

## 🎨 Native Ad

```kotlin
showNativeAd(
    activity = this,
    adContainer = adContainerView,
    layoutType = yourCustomNativeAdLayout,
    adUnitId = "ca-app-pub-xxx/yyy",
    usePreload = false,
    onAdLoaded = {},
    onFailed = {},
)
```

---

## 🧪 Testing Ads

Use Google test ad unit IDs:
https://developers.google.com/admob/android/test-ads

---

## 🏷 Release Tags Format Template

Use the following format for releasing new versions.

### 🔖 Tag Name

```
v1.0.0
```

### 📝 Release Title

```
Ads Library v1.0.0
```

### 📄 Release Notes Template

```
## 🚀 New Features
- Added Banner Ads
- Added Interstitial Ads
- Added Native Ads support
- Add App open Ads support

## 🔧 Improvements
- Faster ad loading
- Optimized preload performance

## 🐞 Bug Fixes


## 📝 Notes
- Recommended to update to latest version
```

---

## 📄 Changelog Template

```
## [1.0.0] - 2025-01-01
### Added
- Initial release with full AdMob support
```

---

## 📜 License

MIT License

---
