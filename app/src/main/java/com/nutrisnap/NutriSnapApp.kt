package com.nutrisnap

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NutriSnapApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
