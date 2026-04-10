package com.example.notious

import android.app.Application
import com.cloudinary.android.MediaManager
import com.example.notious.di.AppContainer

class Notious : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()

        // Init Cloudinary
        val config = mapOf(
            "cloud_name" to "dnwwbh6pm",
            "api_key"    to "677195962669418"
        )
        MediaManager.init(this, config)

        container = AppContainer(this)
    }
}