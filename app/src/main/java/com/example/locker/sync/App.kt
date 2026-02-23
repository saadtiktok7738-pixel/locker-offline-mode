package com.example.locker.sync

import android.app.Application
import android.util.Log

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        FaceSdk.start(this) { ok, message -> Log.i("locker-offline-mode", "engine ready=$ok ($message)") }
    }
}
