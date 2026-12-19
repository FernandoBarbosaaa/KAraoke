package com.karaokepro.app

import android.app.Application
import com.karaokepro.app.di.AppContainer

class KaraokeApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
