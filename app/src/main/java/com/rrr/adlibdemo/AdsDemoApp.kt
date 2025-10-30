package com.rrr.adlibdemo

import android.app.Application
import com.rrr.roshanads.AdController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AdsDemoApp : Application() {

    private lateinit var adController: AdController

    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.IO).launch {
            adController = AdController.getInstance()
            AdController.addTestDeviceId("7E167F7823D5C2F0157D2709D3B9E321")
            adController.initialize(this@AdsDemoApp) {

            }
        }
    }
}