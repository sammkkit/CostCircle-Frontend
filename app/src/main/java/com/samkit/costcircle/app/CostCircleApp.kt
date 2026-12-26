package com.samkit.costcircle.app

import android.app.Application
import com.google.android.gms.ads.MobileAds
import com.samkit.costcircle.BuildConfig
import com.samkit.costcircle.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class CostCircleApp : Application() {

    override fun onCreate() {
        super.onCreate()
        MobileAds.initialize(this)
        startKoin {
            androidContext(this@CostCircleApp)
            properties(mapOf("RAZORPAY_KEY_ID" to BuildConfig.RAZORPAY_KEY_ID))
            modules(appModules)
        }
    }
}
