package com.pico.demo.pineapple.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.pico.demo.pineapple.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
