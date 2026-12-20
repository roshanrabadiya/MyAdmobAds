# Using Roshan Ads in another Android project

This guide shows how to add **Roshan Ads** **1.1.1** to a separate app. Views (XML) and Jetpack Compose use the same ad units, the same `AdController`, and the same consent flow. Compose is an extra module on top of the XML library.

The steps below follow Google’s AdMob Android guides:

- [Set up Google Mobile Ads](https://developers.google.com/admob/android/quick-start)
- [Enable test ads](https://developers.google.com/admob/android/test-ads)
- [Privacy and UMP consent](https://developers.google.com/admob/android/privacy)
- [Banner](https://developers.google.com/admob/android/banner), [interstitial](https://developers.google.com/admob/android/interstitial), [rewarded](https://developers.google.com/admob/android/rewarded), [native](https://developers.google.com/admob/android/native), [app open](https://developers.google.com/admob/android/app-open)
- [Ad placement policies](https://support.google.com/admob/answer/6128543) and [disallowed implementations](https://support.google.com/admob/answer/6128877)

Library requirements: **minSdk 23**, Java/Kotlin **11**, Google Mobile Ads **25.4.0**.

---

## 1. Create the ad units in AdMob

Do this before you ship real unit IDs.

1. In [AdMob](https://apps.admob.com/), add your Android app and copy the **App ID**. It looks like `ca-app-pub-xxxxxxxxxxxxxxxx~yyyyyyyyyy`.
2. Create one ad unit per format you use: Banner, Interstitial, Rewarded, Native advanced, App open. Each unit ID looks like `ca-app-pub-xxxxxxxxxxxxxxxx/zzzzzzzzzz`.
3. Under **Privacy & messaging**, create a GDPR message (and a US state privacy message if you serve ads in those states). UMP only shows a form when a message exists for the app.
4. Add a privacy-policy URL in AdMob and in Play Console. AdMob requires a privacy policy that says the app uses advertising identifiers and third-party ad partners.

While you develop, use Google’s **test** App ID and **test** ad unit IDs from [Test ads](https://developers.google.com/admob/android/test-ads). Replace them with your own IDs only for a release build. Publishing an app that requests Google’s sample units violates AdMob policy and can get the account limited.

| Format | Google test ad unit ID |
| --- | --- |
| App ID (manifest only) | `ca-app-pub-3940256099942544~3347511713` |
| Adaptive banner | `ca-app-pub-3940256099942544/9214589741` |
| Interstitial | `ca-app-pub-3940256099942544/1033173712` |
| Rewarded | `ca-app-pub-3940256099942544/5224354917` |
| Native advanced | `ca-app-pub-3940256099942544/2247696110` |
| App open | `ca-app-pub-3940256099942544/9257395921` |

Keep these IDs in `strings.xml` (or a build-type resource) so debug and release can differ:

```xml
<!-- app/src/debug/res/values/ads.xml -->
<resources>
    <string name="admob_app_id" translatable="false">ca-app-pub-3940256099942544~3347511713</string>
    <string name="ad_banner" translatable="false">ca-app-pub-3940256099942544/9214589741</string>
    <string name="ad_interstitial" translatable="false">ca-app-pub-3940256099942544/1033173712</string>
    <string name="ad_rewarded" translatable="false">ca-app-pub-3940256099942544/5224354917</string>
    <string name="ad_native" translatable="false">ca-app-pub-3940256099942544/2247696110</string>
    <string name="ad_app_open" translatable="false">ca-app-pub-3940256099942544/9257395921</string>
</resources>
```

Put your real IDs in `app/src/release/res/values/ads.xml`. Never click your own live ads, including on a device that is only “sometimes” a test device.

---

## 2. Add the Maven repository

Use **one** of the two repositories below. Do not mix the JitPack coordinates with the GitHub Packages coordinates.

### 2.1 JitPack (no token)

This is the setup that works in any other project. JitPack builds GitHub release tag `1.1.1`.

In the app’s `settings.gradle.kts`:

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

Dependencies:

```kotlin
implementation("com.github.roshanrabadiya.MyAdmobAds:roshanads:1.1.1")
// Compose apps only. This already brings in roshanads.
implementation("com.github.roshanrabadiya.MyAdmobAds:roshanads-compose:1.1.1")
```

The first request after a new tag can take a few minutes while JitPack builds the release. After that, Gradle resolves it like any other Maven artifact.

### 2.2 GitHub Packages

The same release is published here:

`https://maven.pkg.github.com/roshanrabadiya/MyAdmobAds`

Coordinates: `com.rrr:roshanads:1.1.1` and `com.rrr:roshanads-compose:1.1.1`.

GitHub Packages requires a GitHub user and a personal access token with `read:packages`. Put them in the **app** project’s `gradle.properties` (do not commit the token):

```properties
gpr.user=YOUR_GITHUB_USERNAME
gpr.token=YOUR_GITHUB_TOKEN
```

In the app’s `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://maven.pkg.github.com/roshanrabadiya/MyAdmobAds")
            credentials {
                username = providers.gradleProperty("gpr.user").orNull
                    ?: System.getenv("GPR_USER")
                password = providers.gradleProperty("gpr.token").orNull
                    ?: System.getenv("GPR_TOKEN")
            }
        }
    }
}
```

If this library is checked out next to the app and included in the same Gradle build, skip GitHub Packages and use the project dependency in step 3.

---

## 3. Add the dependency

Declare the Google Mobile Ads SDK yourself. App code uses its types (`AdListener`, `LoadAdError`, `RewardItem`), and AdMob’s guide asks the app to depend on the SDK directly.

The `com.rrr` coordinates below are for GitHub Packages. JitPack uses `com.github.roshanrabadiya.MyAdmobAds` from section 2.1. Everything else in the app is the same.

### 3.1 XML / Views only

`app/build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.rrr:roshanads:1.1.1")
    implementation("com.google.android.gms:play-services-ads:25.4.0")
    implementation("com.google.android.ump:user-messaging-platform:4.0.0")
}
```

Enable View Binding if you will show native ads. The native template is an XML layout with View Binding.

```kotlin
android {
    buildFeatures {
        viewBinding = true
    }
}
```

### 3.2 Jetpack Compose

`roshanads-compose` already depends on `roshanads`. You still add the ads SDK and UMP as above, plus Compose.

```kotlin
plugins {
    kotlin("android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    buildFeatures {
        compose = true
        viewBinding = true   // required for native ad templates
    }
}

dependencies {
    implementation("com.rrr:roshanads-compose:1.1.1")
    implementation("com.google.android.gms:play-services-ads:25.4.0")
    implementation("com.google.android.ump:user-messaging-platform:4.0.0")

    implementation(platform("androidx.compose:compose-bom:2025.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.13.0")
}
```

Do not add `com.rrr:roshanads` again unless you want the version written out. `roshanads-compose` brings it in.

### 3.3 Same Gradle build (no Maven)

```kotlin
dependencies {
    implementation(project(":roshanads"))
    // Compose apps only:
    implementation(project(":roshanads-compose"))
    implementation("com.google.android.gms:play-services-ads:25.4.0")
    implementation("com.google.android.ump:user-messaging-platform:4.0.0")
}
```

---

## 4. Manifest: App ID and permissions

The library manifest already merges these permissions:

- `android.permission.INTERNET`
- `com.google.android.gms.permission.AD_ID`

Add network-state access in the **app** manifest. The Mobile Ads SDK uses it to check connectivity before a request.

```xml
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

The App ID meta-data is required. The SDK crashes on startup if it is missing. The value must be your AdMob **App ID**, not an ad unit ID.

```xml
<application
    android:name=".MyApp"
    ... >

    <meta-data
        android:name="com.google.android.gms.ads.APPLICATION_ID"
        android:value="@string/admob_app_id" />
</application>
```

In Play Console, answer the advertising-ID declaration as **Yes** unless you remove `AD_ID`. To opt out (for example a child-directed app that must not use the advertising ID), add this to the app manifest and follow the [Families ads](https://support.google.com/admob/answer/6223431) program instead of the normal flow in this guide:

```xml
<uses-permission
    android:name="com.google.android.gms.permission.AD_ID"
    tools:node="remove" />
```

---

## 5. Initialize once, then ask for consent, then load ads

AdMob’s order is:

1. Start the Google Mobile Ads SDK as early as possible.
2. On every launch, update consent with UMP.
3. Request an ad only when `canRequestAds()` is true.

`AdController.initialize` calls `MobileAds.initialize`. Call it from `Application.onCreate`. Register test devices only in debug. A release build must not list test devices, or those users will keep receiving test ads.

```kotlin
class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            AdController.addTestDeviceId("YOUR_TEST_DEVICE_HASHED_ID")
        }
        AdController.getInstance().initialize(this)
    }
}
```

The hashed device ID is printed in Logcat the first time an ad request runs on that device. Search for `setTestDeviceIds`.

### 5.1 Consent on the first Activity

Call this at the start of the first screen, before any `load` or `show`. `ConsentManager` uses Google’s User Messaging Platform. It shows the form only when the user’s region and your AdMob message require it.

Pass `debugGeography` and `testDeviceHashedIds` **only** on debuggable builds. A release build must leave both unset. Forcing EEA geography on every user is not allowed.

```kotlin
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val isDebuggable =
            (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

        ConsentManager.requestConsent(
            activity = this,
            testDeviceHashedIds = if (isDebuggable) {
                listOf("YOUR_UMP_TEST_DEVICE_HASHED_ID")
            } else {
                emptyList()
            },
            debugGeography = if (isDebuggable) {
                ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA
            } else {
                null
            },
            onReady = { loadAdsIfAllowed() }
        )
    }

    private fun loadAdsIfAllowed() {
        val consentInfo = UserMessagingPlatform.getConsentInformation(this)
        if (!consentInfo.canRequestAds()) return

        // Load banners, interstitials, rewarded, native, and app open from here.
    }
}
```

`onReady` means “the form was shown, was not required, or the update failed.” It does **not** by itself mean ads may be requested. `canRequestAds()` is the check Google documents. If the user has not consented and consent is required, do not load ads.

To let the user change their choice later, add a privacy-options entry point and call:

```kotlin
UserMessagingPlatform.showPrivacyOptionsForm(activity) { }
```

Show that entry point when `UserMessagingPlatform.getPrivacyOptionsRequirementStatus()` is `REQUIRED`.

### 5.2 App open ads (optional)

Google’s app-open format is for the moment the user brings the app to the foreground. This library loads one app open ad and shows it from `ProcessLifecycleOwner` when the app reaches started, if `showAd` is true. A loaded app open ad is dropped after **4 hours**, which matches Google’s expiry guidance.

Call this only after `canRequestAds()` is true:

```kotlin
AdController.getInstance().initializeAppOpenAd(
    app = application,
    adUnitId = getString(R.string.ad_app_open),
    showAd = true,
    placement = "app_open"
)
```

Follow Google’s app-open rules:

- Show it when the user returns to the app, not in the middle of a level, a form, or a checkout.
- Do not show it on top of another full-screen ad. The library keeps a single full-screen gate, so an interstitial or rewarded ad that is already up blocks the app open ad.
- Keep any splash screen short. The ad must not be the only thing stopping the user from reaching the app.
- Set `showAd = false` if this session should not show an app open ad.

---

## 6. XML integration

Use one `AdController` from any `Activity`. Full-screen ads are not views. Preload them after consent, then show them at a natural break.

```kotlin
private val ads = AdController.getInstance()
```

### 6.1 Banner

Layout:

```xml
<FrameLayout
    android:id="@+id/banner_container"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_gravity="bottom" />
```

Load after consent:

```kotlin
ads.showBannerAd(
    activity = this,
    adContainer = findViewById(R.id.banner_container),
    adUnitId = getString(R.string.ad_banner),
    placement = "home_banner",
    adListener = object : AdListener() {
        override fun onAdLoaded() {}
        override fun onAdFailedToLoad(error: LoadAdError) {}
    }
)
```

The library requests an **anchored adaptive** banner at the current window width, which is the size AdMob recommends. If `adUnitId` is null, the Google test banner unit is used. Do that only in debug.

AdMob requires the banner `AdView` to pause, resume, and be destroyed with the Activity:

```kotlin
override fun onPause() {
    BannerAdManager.pauseBanner(findViewById(R.id.banner_container))
    super.onPause()
}

override fun onResume() {
    super.onResume()
    BannerAdManager.resumeBanner(findViewById(R.id.banner_container))
}

override fun onDestroy() {
    BannerAdManager.destroyBanner(findViewById(R.id.banner_container))
    super.onDestroy()
}
```

Placement rules for banners:

- Put the banner in a fixed slot (top or bottom). Do not lay it next to buttons or other controls the user taps.
- Do not ask the user to click or “support the app” by tapping the ad.
- Do not call `showBannerAd` on a timer. Banner refresh is configured in the AdMob ad unit. Google’s minimum refresh is 30 seconds; the console default is 60. Refreshing faster is an invalid-traffic violation.
- Leave the AdMob overlay and close controls alone.

### 6.2 Interstitial

Preload after consent. Show at a transition the user already chose (finishing a level, opening the next article, completing a save). Continue the navigation when the ad closes, fails, or is not ready, so the user is never stuck.

```kotlin
ads.loadInterstitialAd(
    activity = this,
    adUnitId = getString(R.string.ad_interstitial),
    placement = "level_end",
    onAdLoaded = { },
    onAdFailedToLoad = { error -> }
)
```

```kotlin
fun openNextScreen() {
    val goNext = { startActivity(Intent(this, NextActivity::class.java)) }
    ads.showInterstitialAd(
        activity = this,
        placement = "level_end",
        onAdDismissed = goNext,
        onAdFailedToShow = { goNext() },
        noAdLoaded = goNext
    )
}
```

There is one preloaded interstitial. `showInterstitialAd` consumes it. Load another after it is dismissed if you need a later one.

`loadInterstitialBackAd` / `showInterstitialBackAd` are a second slot, useful for a separate placement such as leaving a screen. Still run the back navigation in `onAdDismissed`, `onAdFailedToShow`, and `noAdLoaded`. Do not use an interstitial to block the system back button with no way forward. AdMob does not allow interstitials on app load or app exit, or ads that surprise the user outside a natural pause.

### 6.3 Capped interstitial

`showCappingInterstitialAd` shows the preloaded interstitial only if at least **2 minutes** have passed since the last capped show. If the cap blocks it, or nothing is loaded, it calls `onAdDismissed` immediately. Use that callback to continue the user’s action. After a show or a show failure it preloads the next interstitial.

```kotlin
ads.showCappingInterstitialAd(
    activity = this,
    adUnitId = getString(R.string.ad_interstitial),
    placement = "article_next",
    onAdDismissed = { openNextArticle() },
    onAdFailedToShow = { openNextArticle() }
)
```

Two minutes is the library cap. It does not replace AdMob’s rule against disruptive frequency. If a placement feels punishing, show less often.

### 6.4 Rewarded

Rewarded ads are opt-in. The button must describe the reward before the video starts (“Watch a video for 1 extra life”). Grant the item only inside `onUserEarnedReward`. Closing the video early calls `onAdDismissed` and does not grant the reward. The library preloads the next video when the current one closes or fails to show.

```kotlin
ads.loadRewardedAd(
    activity = this,
    adUnitId = getString(R.string.ad_rewarded),
    placement = "extra_life"
)

rewardButton.setOnClickListener {
    ads.showRewardedAd(
        activity = this,
        placement = "extra_life",
        onUserEarnedReward = { reward ->
            grantExtraLife(reward.amount)
        },
        onAdDismissed = { },
        onAdFailedToShow = { },
        noAdLoaded = { }
    )
}
```

Do not grant a reward for a banner click, a native click, or an interstitial view. Those formats are not rewarded ads. Do not show a rewarded ad unless the user tapped the reward button.

### 6.5 Native

Google requires a `NativeAdView`. Compose cannot replace that view. Build the template in XML, bind the asset views, and let the library call `setNativeAd`.

Minimum policy requirements for the layout:

- Root element is `com.google.android.gms.ads.nativead.NativeAdView`.
- A visible **Ad** attribution badge. Use the text `Ad` (or the localized equivalent). Keep it at least 15px, with enough contrast. Do not restyle it so the ad looks like your own content.
- Do not add your own click listeners to ad assets. `NativeAdView` handles clicks.
- Do not cover or move the AdChoices overlay. `setNativeAd` places it.
- Map every view you show to the matching `NativeAdView` asset (`headlineView`, `bodyView`, `iconView`, `callToActionView`, `mediaView`, and so on) **before** the library calls `setNativeAd`.
- If you show a video or a large image, include a `MediaView` and assign `root.mediaView`.

`NativeAdBindingWrapper` is the contract the loader uses. `shimmer` is shown while the ad loads. `adContainer` is the real ad content and starts as `gone`.

```kotlin
class SmallAdWrapper(
    private val binding: NativeAdLayoutSmallBinding
) : NativeAdBindingWrapper {
    override val root = binding.nativeAdView
    override val shimmer = binding.shimmerCtn
    override val adContainer = binding.adContainer

    override fun bind(ad: NativeAd) {
        root.iconView = binding.adIcon
        root.headlineView = binding.adHeadline
        root.bodyView = binding.adBody
        root.callToActionView = binding.adCallToAction

        binding.adHeadline.text = ad.headline
        binding.adBody.text = ad.body
        binding.adCallToAction.text = ad.callToAction
        binding.adIcon.setImageDrawable(ad.icon?.drawable)
    }
}
```

Show it in a container in your screen layout:

```kotlin
val layout = AdLayoutType(
    inflate = { inflater, parent ->
        NativeAdLayoutSmallBinding.inflate(inflater, parent, false)
    },
    wrap = { binding -> SmallAdWrapper(binding) }
)

ads.showNativeAd(
    activity = this,
    adContainer = findViewById(R.id.native_container),
    layoutType = layout,
    adUnitId = getString(R.string.ad_native),
    usePreload = false,
    placement = "home_native"
)
```

To preload one native ad before the screen that shows it:

```kotlin
ads.loadNativeAd(
    activity = this,
    adUnitId = getString(R.string.ad_native),
    usePreload = true,
    placement = "home_native",
    onLoaded = { },
    onFailed = { }
)
```

Then call `showNativeAd` with `usePreload = true`. The preloaded ad must be the same unit you intend to show. Destroy the ad when the screen goes away, or the native ad leaks:

```kotlin
override fun onDestroy() {
    NativeAdManager.destroy(findViewById(R.id.native_container))
    super.onDestroy()
}
```

Native ads belong inside content (a list row, the end of an article), clearly separated from your own buttons. Do not place them where a mis-tap is likely.

---

## 7. Jetpack Compose integration

Compose screens must be hosted by a `ComponentActivity` (or another `Activity`). `BannerAd` and `NativeAd` look up that Activity from `LocalContext`.

Call `ConsentManager.requestConsent` in the Activity **before** `setContent`, and only compose the ad slots from `onReady` when `canRequestAds()` is true. Composing `BannerAd` or `LoadInterstitialAd` is an ad request.

```kotlin
class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ConsentManager.requestConsent(activity = this, onReady = {
            val allowed = UserMessagingPlatform
                .getConsentInformation(this)
                .canRequestAds()
            setContent {
                if (allowed) HomeScreen() else HomeScreenWithoutAds()
            }
        })
    }
}
```

`BannerAd` pauses, resumes, and destroys the `AdView` with the lifecycle. You do not call `BannerAdManager` yourself.

`NativeAd` still inflates your XML `NativeAdView` template. That is what AdMob requires. `LoadInterstitialAd` and `LoadRewardedAd` only preload. Showing a full-screen ad stays a button click, because a full-screen ad is not a place in the layout.

```kotlin
@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val nativeLayout = remember {
        AdLayoutType(
            inflate = { inflater, parent ->
                NativeAdLayoutSmallBinding.inflate(inflater, parent, false)
            },
            wrap = { binding -> SmallAdWrapper(binding) }
        )
    }

    LoadInterstitialAd(
        adUnitId = stringResource(R.string.ad_interstitial),
        placement = "home_interstitial"
    )
    LoadRewardedAd(
        adUnitId = stringResource(R.string.ad_rewarded),
        placement = "home_rewarded"
    )

    Column(Modifier.fillMaxSize()) {
        Button(onClick = {
            AdController.getInstance().showInterstitialAd(
                activity = context.findActivity(),
                placement = "home_interstitial",
                onAdDismissed = { },
                noAdLoaded = { }
            )
        }) {
            Text("Continue")
        }

        Button(onClick = {
            AdController.getInstance().showRewardedAd(
                activity = context.findActivity(),
                placement = "home_rewarded",
                onUserEarnedReward = { reward ->
                    // Grant only here.
                }
            )
        }) {
            Text("Watch a video for 1 extra life")
        }

        NativeAd(
            adUnitId = stringResource(R.string.ad_native),
            layoutType = nativeLayout,
            placement = "home_native"
        )
        BannerAd(
            adUnitId = stringResource(R.string.ad_banner),
            placement = "home_banner"
        )
    }
}
```

Imports:

```kotlin
import com.rrr.roshanads.AdController
import com.rrr.roshanads.findActivity
import com.rrr.roshanads.compose.BannerAd
import com.rrr.roshanads.compose.LoadInterstitialAd
import com.rrr.roshanads.compose.LoadRewardedAd
import com.rrr.roshanads.compose.NativeAd
import com.rrr.roshanads.nativeads.AdLayoutType
```

The same placement rules as section 6 apply. In particular:

- Put `BannerAd` in a slot that does not sit against tappable content. A `Spacer` or the bottom of a `Scaffold` is safer than inline with a `Button`.
- Do not launch `showInterstitialAd` from `LaunchedEffect` on first composition. That is an ad on screen load, which AdMob disallows for interstitials.
- The rewarded button text must state the reward before the click.

---

## 8. One event stream for both UIs

`AdTracker` receives request, load, fail, show, impression, click, dismiss, and reward events from XML helpers and from the Compose wrappers. Register it once in `Application.onCreate`.

```kotlin
AdTracker.addListener { event ->
    // Forward to your analytics. Fill rate = LOADED / REQUESTED.
    // Show rate = SHOWN / LOADED.
}
```

`IMPRESSION` is separate from `SHOWN`. Banners emit both when AdMob records the impression. Interstitials emit `SHOWN` when the full-screen content opens. Logcat tag: `RoshanAds`.

`placement` is an optional string you pass to every load and show so one ad unit can be split by screen. Use the same placement on the load and the matching show.

---

## 9. Checklist before you ship

Use this against [AdMob policies](https://support.google.com/admob/answer/6128543) and the format guides linked at the top.

- [ ] Manifest App ID is your real App ID in release, and the Google sample App ID only in debug.
- [ ] Every release ad unit belongs to that same AdMob app.
- [ ] Test ads (sample unit IDs or test devices) are used for all development. Nobody on the team clicks live ads.
- [ ] `ConsentManager.requestConsent` runs on launch, and no format loads until `canRequestAds()` is true.
- [ ] Debug geography and UMP test devices are not set in release.
- [ ] Privacy policy is linked in the app, Play Console, and AdMob. Privacy options are available where UMP requires them.
- [ ] Banners are anchored adaptive, paused and destroyed with the screen, and not refreshed by your own timer.
- [ ] Interstitials and app open ads sit at a natural pause. They are not shown on top of each other, on app exit, or as a surprise on first paint.
- [ ] The rewarded reward is granted only in `onUserEarnedReward`, and the button explains the reward first.
- [ ] Native layouts use `NativeAdView`, a visible Ad badge, and `setNativeAd` (the library calls it). Asset views are registered. AdChoices is untouched.
- [ ] Ads are not beside controls, under the system navigation gesture, or labeled in a way that asks for clicks.
- [ ] If the app is directed at children, stop and follow the Families policy. Do not use the normal advertising-ID flow above.

---

## 10. Troubleshooting

| What you see | What to check |
| --- | --- |
| Crash: “The Google Mobile Ads SDK was initialized incorrectly” | `com.google.android.gms.ads.APPLICATION_ID` is missing, or the value is an ad unit ID (`/`) instead of an App ID (`~`). |
| `Ads must be hosted by an Activity` | The Compose slot is outside a `ComponentActivity`, or the context is an application context. |
| Consent form never appears | Create the GDPR message in AdMob for this App ID. In debug, pass `DEBUG_GEOGRAPHY_EEA` and the UMP test device hash. |
| Ads load in debug and not in release | `canRequestAds()` is false, the release unit ID does not match the App ID, or the app is not approved yet. New apps often get limited fill until AdMob reviews them. |
| `ERROR_CODE_NO_FILL` (code 3) | The request was valid and AdMob had nothing to send. This is normal during development if you use a new live unit. Use test units to confirm the integration. |
| Banner or native stays blank | The container has height `0`, or a parent clips it. Banner height must be `wrap_content`. |
| Interstitial `noAdLoaded` | `loadInterstitialAd` was not called, failed, or the ad was already shown. One preload feeds one show. |
| Rewarded closed with no item | Expected. Grant only in `onUserEarnedReward`. |
| Two full-screen ads | The second show returns without displaying while the first is up. Wait for dismiss, then show. |
