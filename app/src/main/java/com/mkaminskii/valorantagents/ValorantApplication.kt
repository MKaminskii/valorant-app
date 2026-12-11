package com.mkaminskii.valorantagents

import android.app.Application

class ValorantApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
