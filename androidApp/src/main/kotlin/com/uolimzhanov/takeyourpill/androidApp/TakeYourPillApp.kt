package com.uolimzhanov.takeyourpill.androidApp

import android.app.Application
import com.uolimzhanov.takeyourpill.core.AppContext
import com.uolimzhanov.takeyourpill.di.initKoin

class TakeYourPillApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContext.set(this)  // initializes KSafe secure storage
        initKoin(this)    // initializes Koin DI
    }
}
