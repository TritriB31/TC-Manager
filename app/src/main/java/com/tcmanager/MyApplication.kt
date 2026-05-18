package com.tcmanager

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ProcessLifecycleOwner

class MyApplication : Application(), LifecycleObserver {

    private var isPinFingerprintActivityLaunched = false
    private var hasBeenInBackground = false

    override fun onCreate() {
        super.onCreate()
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_START)
    fun onEnterForeground() {
        val sharedPreferences = getSharedPreferences("MyAppPreferences", Context.MODE_PRIVATE)
        val skipPinLaunch = sharedPreferences.getBoolean("skipPinLaunch", false)

        if (hasBeenInBackground && !isPinFingerprintActivityLaunched && !skipPinLaunch) {
            launchPinFingerprintActivity()
            isPinFingerprintActivityLaunched = true
        }

        sharedPreferences.edit().putBoolean("skipPinLaunch", false).apply()
    }


    @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
    fun onEnterBackground() {
        hasBeenInBackground = true
        isPinFingerprintActivityLaunched = false
    }

    private fun launchPinFingerprintActivity() {
        val intent = Intent(this, PinFingerprintActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        intent.putExtra("action", "unlock")
        startActivity(intent)
    }
}
