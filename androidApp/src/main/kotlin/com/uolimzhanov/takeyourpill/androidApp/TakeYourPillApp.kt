package com.uolimzhanov.takeyourpill.androidApp

import android.app.Application
import com.uolimzhanov.takeyourpill.di.initKoin
import com.uolimzhanov.takeyourpill.di.initKSafe

class TakeYourPillApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initKSafe(this)   // initializes KSafe secure storage
        initKoin(this)    // initializes Koin DI
    }
}
