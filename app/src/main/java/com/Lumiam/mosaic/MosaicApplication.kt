package com.Lumiam.mosaic

import android.app.Application
import com.Lumiam.mosaic.di.AppContainer

class MosaicApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
