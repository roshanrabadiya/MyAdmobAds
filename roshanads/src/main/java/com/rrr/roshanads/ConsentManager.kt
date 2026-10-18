package com.rrr.roshanads

import android.app.Activity
import android.util.Log
import com.google.android.ump.ConsentDebugSettings
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

object ConsentManager {

    private const val TAG = "ConsentManager"

    /**
     * Requests the latest UMP consent status and shows the form when required.
     *
     * [debugGeography] and [testDeviceHashedIds] are for debug builds only.
     * Leave them unset in release so real users are not forced into the EEA flow.
     */
    fun checkAndRequestConsent(
        activity: Activity,
        onReady: () -> Unit,
        testDeviceHashedIds: List<String> = emptyList(),
        debugGeography: Int? = null
    ) {
        val paramsBuilder = ConsentRequestParameters.Builder()
        if (debugGeography != null || testDeviceHashedIds.isNotEmpty()) {
            val debugSettings = ConsentDebugSettings.Builder(activity).apply {
                debugGeography?.let(::setDebugGeography)
                testDeviceHashedIds.forEach(::addTestDeviceHashedId)
            }.build()
            paramsBuilder.setConsentDebugSettings(debugSettings)
        }

        val consentInfo = UserMessagingPlatform.getConsentInformation(activity)
        Log.i(TAG, "Requesting consent info")
        consentInfo.requestConsentInfoUpdate(
            activity,
            paramsBuilder.build(),
            {
                when (consentInfo.consentStatus) {
                    ConsentInformation.ConsentStatus.REQUIRED -> {
                        loadAndShowForm(activity, onReady)
                    }

                    ConsentInformation.ConsentStatus.OBTAINED,
                    ConsentInformation.ConsentStatus.NOT_REQUIRED -> onReady()

                    else -> {
                        if (consentInfo.isConsentFormAvailable) {
                            loadAndShowForm(activity, onReady)
                        } else {
                            onReady()
                        }
                    }
                }
            },
            { error ->
                Log.w(TAG, "Consent info update failed: ${error.message}")
                onReady()
            }
        )
    }

    fun requestConsent(
        activity: Activity,
        onReady: () -> Unit,
        testDeviceHashedIds: List<String> = emptyList(),
        debugGeography: Int? = null
    ) = checkAndRequestConsent(activity, onReady, testDeviceHashedIds, debugGeography)

    private fun loadAndShowForm(
        activity: Activity,
        onComplete: () -> Unit
    ) {
        UserMessagingPlatform.loadConsentForm(
            activity,
            { form ->
                form.show(activity) {
                    onComplete()
                }
            },
            { error ->
                Log.w(TAG, "Consent form failed: ${error.message}")
                onComplete()
            }
        )
    }
}
