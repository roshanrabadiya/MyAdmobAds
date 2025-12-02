package com.rrr.roshanads

import android.app.Activity
import com.google.android.ump.ConsentDebugSettings
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

object ConsentManager {
    fun checkAndRequestConsent(
        activity: Activity,
        onReady: () -> Unit
    ) {
        val debugSettings = getDebugSettings(activity)
        val params = ConsentRequestParameters.Builder().setConsentDebugSettings(debugSettings).build()
        val consentInfo = UserMessagingPlatform.getConsentInformation(activity)

        // Step 1: Request latest consent status
        consentInfo.requestConsentInfoUpdate(
            activity,
            params,
            {

                when (consentInfo.consentStatus) {

                    ConsentInformation.ConsentStatus.REQUIRED -> {
                        // Must show form
                        loadAndShowForm(activity, onReady)
                    }

                    ConsentInformation.ConsentStatus.OBTAINED -> {
                        // User already gave consent → load ads directly
                        onReady()
                    }

                    ConsentInformation.ConsentStatus.NOT_REQUIRED -> {
                        // Not an EEA region → load ads directly
                        onReady()
                    }

                    else -> {
                        // UNKNOWN → still try to show form if available
                        if (consentInfo.isConsentFormAvailable) {
                            loadAndShowForm(activity, onReady)
                        } else {
                            onReady()
                        }
                    }
                }
            },
            {
                // Failed to fetch consent → still allow ads
                onReady()
            }
        )
    }

    private fun loadAndShowForm(
        activity: Activity,
        onComplete: () -> Unit
    ) {
        UserMessagingPlatform.loadConsentForm(
            activity,
            { form ->
                form.show(activity) { _ ->
                    onComplete()
                }
            },
            {
                onComplete()
            }
        )
    }

    private fun getDebugSettings(activity: Activity): ConsentDebugSettings {
        return ConsentDebugSettings.Builder(activity)
            .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA) // Force EU region
            .addTestDeviceHashedId("7E167F7823D5C2F0157D2709D3B9E321")
            .build()
    }
}