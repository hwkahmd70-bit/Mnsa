package com.example

import android.app.Application
import com.example.data.FirebaseBootstrap

class SyrianExamsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseBootstrap.ensureInitialized(this)
    }
}
