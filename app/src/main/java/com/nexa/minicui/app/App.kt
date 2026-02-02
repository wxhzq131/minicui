package com.nexa.minicui.app

import android.app.Application

class App: Application() {
    companion object {
        private lateinit var sApplication: Application
        fun getAppContext(): Application {
            return sApplication
        }
    }

    override fun onCreate() {
        super.onCreate()
        sApplication = this
    }
}