package com.example.fieldlog

import android.app.Application
import com.example.fieldlog.di.AppContainer

class VisitSyncApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
